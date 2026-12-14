package com.drdisagree.teledrive.core.crypto

import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.core.files.AppStoragePaths
import com.drdisagree.teledrive.core.files.FileNameUtils
import java.io.File
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class ShareLinkRecord(
    val id: String,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val createdAtMs: Long,
    val expiresAtMs: Long?,
    val passwordProtected: Boolean,
    val active: Boolean,
    val bundlePath: String,
    val unlockKey: String
) {
    fun isExpired(nowMs: Long = System.currentTimeMillis()): Boolean =
        expiresAtMs != null && nowMs >= expiresAtMs
}

/**
 * Zero-knowledge encrypted share engine: encrypts any file (<= 25 MB) with AES-256-GCM into a
 * self-contained `.telebaksho.html` browser decryptor using WebCrypto (`crypto.subtle`) so no
 * central server ever sees plaintext or keys.
 */
class EncryptedShareEngine(
    private val storagePaths: AppStoragePaths,
    private val credentialCipher: CredentialCipher,
    private val secureFileDeleter: SecureFileDeleter
) {
    private val random = SecureRandom()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val sharesDir: File
        get() = File(storagePaths.filesDir, "shares")

    private val indexFile: File
        get() = File(sharesDir, "index.enc")

    suspend fun listShares(): List<ShareLinkRecord> = withContext(Dispatchers.IO) {
        readIndexInternal().sortedByDescending { it.createdAtMs }
    }

    suspend fun createEncryptedShare(
        sourceFile: File,
        displayName: String,
        mimeType: String,
        expiryHours: Int?,
        customPassphrase: String?
    ): Result<ShareLinkRecord> = withContext(Dispatchers.IO) {
        runCatching {
            require(sourceFile.isFile && sourceFile.canRead()) { "Source file cannot be read" }
            val fileSize = sourceFile.length()
            require(fileSize <= MAX_INLINE_BYTES) {
                "Encrypted HTML share supports files up to 25 MB"
            }

            val plaintext = sourceFile.readBytes()
            val trimmedPassphrase = customPassphrase?.trim()?.takeIf { it.isNotEmpty() }
            val passwordProtected = trimmedPassphrase != null

            val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
            val iv = ByteArray(GCM_IV_BYTES).also { random.nextBytes(it) }
            val rawKey: ByteArray
            val unlockKeyDisplay: String

            if (trimmedPassphrase != null) {
                rawKey = deriveKeyPbkdf2(trimmedPassphrase, salt)
                unlockKeyDisplay = trimmedPassphrase
            } else {
                rawKey = ByteArray(KEY_BYTES).also { random.nextBytes(it) }
                unlockKeyDisplay = Base64.getUrlEncoder().withoutPadding().encodeToString(rawKey)
            }

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(rawKey, "AES"),
                GCMParameterSpec(GCM_TAG_BITS, iv)
            )
            val ciphertext = cipher.doFinal(plaintext)

            // Zero temporary key material
            rawKey.fill(0)

            val nowMs = System.currentTimeMillis()
            val expiresAtMs = expiryHours?.takeIf { it > 0 }?.let { nowMs + it * 3_600_000L }
            val id = UUID.randomUUID().toString().take(12)
            val safeDisplayName = FileNameUtils.sanitize(displayName.ifBlank { sourceFile.name })
            val bundleName = "${FileNameUtils.baseNameOf(safeDisplayName).take(40)}_$id.telebaksho.html"

            sharesDir.mkdirs()
            val bundleFile = File(sharesDir, bundleName)
            val html = buildSelfContainedDecryptorHtml(
                fileName = safeDisplayName,
                mimeType = mimeType.ifBlank { "application/octet-stream" },
                fileSizeBytes = fileSize,
                expiresAtMs = expiresAtMs,
                passwordProtected = passwordProtected,
                saltBase64 = Base64.getEncoder().encodeToString(salt),
                ivBase64 = Base64.getEncoder().encodeToString(iv),
                ciphertextBase64 = Base64.getEncoder().encodeToString(ciphertext)
            )
            bundleFile.writeText(html, Charsets.UTF_8)

            val record = ShareLinkRecord(
                id = id,
                fileName = safeDisplayName,
                mimeType = mimeType.ifBlank { "application/octet-stream" },
                fileSizeBytes = fileSize,
                createdAtMs = nowMs,
                expiresAtMs = expiresAtMs,
                passwordProtected = passwordProtected,
                active = true,
                bundlePath = bundleFile.absolutePath,
                unlockKey = unlockKeyDisplay
            )

            val existing = readIndexInternal().toMutableList()
            existing.add(0, record)
            writeIndexInternal(existing)
            record
        }
    }

    suspend fun revokeShare(id: String): List<ShareLinkRecord> = withContext(Dispatchers.IO) {
        val current = readIndexInternal()
        val updated = current.map { record ->
            if (record.id == id) {
                val bundle = File(record.bundlePath)
                if (bundle.exists()) {
                    secureFileDeleter.delete(bundle)
                }
                record.copy(active = false)
            } else {
                record
            }
        }
        writeIndexInternal(updated)
        updated.sortedByDescending { it.createdAtMs }
    }

    suspend fun deleteShare(id: String): List<ShareLinkRecord> = withContext(Dispatchers.IO) {
        val current = readIndexInternal()
        val target = current.firstOrNull { it.id == id }
        if (target != null) {
            val bundle = File(target.bundlePath)
            if (bundle.exists()) {
                secureFileDeleter.delete(bundle)
            }
        }
        val remaining = current.filterNot { it.id == id }
        writeIndexInternal(remaining)
        remaining.sortedByDescending { it.createdAtMs }
    }

    private fun deriveKeyPbkdf2(passphrase: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BYTES * 8)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun readIndexInternal(): List<ShareLinkRecord> {
        val file = indexFile
        if (!file.isFile) return emptyList()
        return runCatching {
            val plain = credentialCipher.decrypt(file.readBytes())
            json.decodeFromString<List<ShareLinkRecord>>(plain.toString(Charsets.UTF_8))
        }.getOrElse { e ->
            SafeLog.w(TAG, "Failed to read encrypted share index", e)
            emptyList()
        }
    }

    private fun writeIndexInternal(records: List<ShareLinkRecord>) {
        runCatching {
            sharesDir.mkdirs()
            val plain = json.encodeToString(records).toByteArray(Charsets.UTF_8)
            val sealed = credentialCipher.encrypt(plain)
            indexFile.writeBytes(sealed)
        }.onFailure { SafeLog.w(TAG, "Failed to persist encrypted share index", it) }
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun escapeJsString(text: String): String = text
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "")
        .replace("<", "\\u003c")

    private fun buildSelfContainedDecryptorHtml(
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        expiresAtMs: Long?,
        passwordProtected: Boolean,
        saltBase64: String,
        ivBase64: String,
        ciphertextBase64: String
    ): String {
        val safeHtmlName = escapeHtml(fileName)
        val safeJsName = escapeJsString(fileName)
        val safeJsMime = escapeJsString(mimeType)
        val expiryValue = expiresAtMs?.toString() ?: "null"
        val mode = if (passwordProtected) "pbkdf2" else "rawkey"
        val promptLabel = if (passwordProtected) "Enter passphrase" else "Paste unlock key"
        val kbSize = String.format(java.util.Locale.US, "%.1f KB", fileSizeBytes / 1024.0)

        return """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8"/>
<meta name="viewport" content="width=device-width,initial-scale=1"/>
<title>TeleBaksho Encrypted Share — $safeHtmlName</title>
<style>
  *{box-sizing:border-box;font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,sans-serif}
  body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;background:#F5F4F0;color:#111318;padding:20px}
  .card{width:100%;max-width:440px;background:#fff;border-radius:24px;padding:28px;box-shadow:0 16px 40px rgba(0,0,0,.08);border:1px solid rgba(0,0,0,.06)}
  .badge{display:inline-flex;align-items:center;gap:6px;background:#111318;color:#fff;font-size:12px;font-weight:700;padding:6px 12px;border-radius:999px;margin-bottom:16px}
  h1{font-size:20px;margin:0 0 6px;word-break:break-word}
  .meta{color:#64748b;font-size:13px;margin:0 0 20px}
  label{display:block;font-size:13px;font-weight:600;margin-bottom:8px}
  input{width:100%;padding:12px 14px;border-radius:14px;border:1.5px solid #d1d5db;font-size:15px;outline:none}
  input:focus{border-color:#2563eb}
  button{margin-top:14px;width:100%;padding:13px;border-radius:999px;border:0;background:#111318;color:#fff;font-size:15px;font-weight:700;cursor:pointer}
  button:disabled{opacity:.5;cursor:not-allowed}
  .status{margin-top:14px;font-size:13px;min-height:20px}
  .err{color:#dc2626}.ok{color:#059669}
  .foot{margin-top:18px;font-size:11px;color:#94a3b8;text-align:center}
</style>
</head>
<body>
<div class="card">
  <div class="badge">TeleBaksho · Zero-Knowledge AES-256-GCM</div>
  <h1>$safeHtmlName</h1>
  <p class="meta" id="meta">$kbSize · Encrypted offline bundle</p>
  <label for="secret">$promptLabel</label>
  <input id="secret" type="password" autocomplete="off" placeholder="$promptLabel"/>
  <button id="unlockBtn" onclick="decryptFile()">Decrypt &amp; Download</button>
  <div id="status" class="status"></div>
  <div class="foot">Decryption runs 100% locally in your browser using WebCrypto. Nothing is uploaded.</div>
</div>
<script>
const PAYLOAD = {
  name: "$safeJsName",
  mime: "$safeJsMime",
  mode: "$mode",
  iter: $PBKDF2_ITERATIONS,
  expiresAt: $expiryValue,
  salt: "$saltBase64",
  iv: "$ivBase64",
  data: "$ciphertextBase64"
};
function b64ToBytes(str){
  const norm = str.replace(/-/g,'+').replace(/_/g,'/');
  const pad = norm.length % 4 ? norm + '='.repeat(4 - (norm.length % 4)) : norm;
  const bin = atob(pad);
  const out = new Uint8Array(bin.length);
  for(let i=0;i<bin.length;i++) out[i]=bin.charCodeAt(i);
  return out;
}
if(PAYLOAD.expiresAt && Date.now() >= PAYLOAD.expiresAt){
  document.getElementById('unlockBtn').disabled = true;
  document.getElementById('status').className = 'status err';
  document.getElementById('status').textContent = 'This encrypted share link has expired.';
}
async function decryptFile(){
  const status = document.getElementById('status');
  const btn = document.getElementById('unlockBtn');
  const secret = document.getElementById('secret').value.trim();
  if(!secret){ status.className='status err'; status.textContent='Please enter the key or passphrase.'; return; }
  if(PAYLOAD.expiresAt && Date.now() >= PAYLOAD.expiresAt){
    status.className='status err'; status.textContent='This encrypted share link has expired.'; return;
  }
  btn.disabled = true; status.className='status'; status.textContent='Decrypting locally...';
  try{
    let aesKey;
    if(PAYLOAD.mode === 'pbkdf2'){
      const keyMat = await crypto.subtle.importKey('raw', new TextEncoder().encode(secret), 'PBKDF2', false, ['deriveKey']);
      aesKey = await crypto.subtle.deriveKey(
        {name:'PBKDF2', salt: b64ToBytes(PAYLOAD.salt), iterations: PAYLOAD.iter, hash:'SHA-256'},
        keyMat, {name:'AES-GCM', length:256}, false, ['decrypt']
      );
    } else {
      aesKey = await crypto.subtle.importKey('raw', b64ToBytes(secret), {name:'AES-GCM'}, false, ['decrypt']);
    }
    const plain = await crypto.subtle.decrypt(
      {name:'AES-GCM', iv: b64ToBytes(PAYLOAD.iv)}, aesKey, b64ToBytes(PAYLOAD.data)
    );
    const blob = new Blob([plain], {type: PAYLOAD.mime});
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = PAYLOAD.name; document.body.appendChild(a); a.click(); a.remove();
    setTimeout(()=>URL.revokeObjectURL(url), 15000);
    status.className='status ok'; status.textContent='Decrypted! Download started.';
  } catch(e){
    status.className='status err'; status.textContent='Wrong key or corrupted file.';
  } finally {
    btn.disabled = false;
  }
}
</script>
</body>
</html>"""
    }

    companion object {
        private const val TAG = "EncryptedShareEngine"
        private const val KEY_BYTES = 32
        private const val SALT_BYTES = 16
        private const val GCM_IV_BYTES = 12
        private const val GCM_TAG_BITS = 128
        private const val PBKDF2_ITERATIONS = 100_000
        const val MAX_INLINE_BYTES = 25L * 1024 * 1024
    }
}
