package com.drdisagree.teledrive.core.media

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.presentation.platform.PeopleFaceScanner
import com.drdisagree.teledrive.presentation.platform.PersonCluster
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 100% offline on-device face detection & clustering powered by Google ML Kit.
 * No photo, face crop, or descriptor ever leaves the device.
 */
class AndroidPeopleFaceScanner(
    private val context: Context
) : PeopleFaceScanner {

    override val isSupported: Boolean = true

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val peopleDir: File
        get() = File(context.filesDir, "people")

    private val facesDir: File
        get() = File(peopleDir, "faces")

    private val indexFile: File
        get() = File(peopleDir, "clusters.json")

    override suspend fun loadSaved(): List<PersonCluster> = withContext(Dispatchers.IO) {
        readSavedInternal().map { it.toPublic() }
    }

    override suspend fun renamePerson(clusterId: String, newName: String): List<PersonCluster> =
        withContext(Dispatchers.IO) {
            val saved = readSavedInternal()
            val updated = saved.map { cluster ->
                if (cluster.id == clusterId) cluster.copy(name = newName.trim()) else cluster
            }
            writeSavedInternal(updated)
            updated.map { it.toPublic() }
        }

    override suspend fun clearIndex() = withContext(Dispatchers.IO) {
        runCatching { peopleDir.deleteRecursively() }
        Unit
    }

    override suspend fun scan(onProgress: (scanned: Int, total: Int) -> Unit): List<PersonCluster> =
        withContext(Dispatchers.IO) {
            val existingNamesByPhoto = mutableMapOf<String, String>()
            readSavedInternal().forEach { saved ->
                if (saved.name.isNotBlank()) {
                    saved.photoPaths.forEach { p -> existingNamesByPhoto[p] = saved.name }
                }
            }

            val candidates = queryRecentDevicePhotos(MAX_PHOTOS_TO_SCAN)
            val total = candidates.size
            if (total == 0) {
                onProgress(0, 0)
                return@withContext emptyList()
            }

            facesDir.mkdirs()
            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setMinFaceSize(0.12f)
                .build()
            val detector = FaceDetection.getClient(options)

            val clusters = mutableListOf<MutableCluster>()
            val newFaceFiles = mutableSetOf<String>()

            try {
                candidates.forEachIndexed { index, candidate ->
                    onProgress(index + 1, total)
                    val bitmap = decodeDownsampled(candidate) ?: return@forEachIndexed
                    try {
                        val faces = detectFaces(detector, bitmap)
                        for (face in faces) {
                            val bounds = face.boundingBox
                            if (bounds.width() < 28 || bounds.height() < 28) continue
                            val descriptor = extractFaceDescriptor(bitmap, face) ?: continue
                            val best = clusters.maxByOrNull { cosineSimilarity(it.centroid, descriptor) }
                            val bestScore = best?.let { cosineSimilarity(it.centroid, descriptor) } ?: -1f
                            val photoKey = candidate.filePath ?: candidate.contentUri.toString()

                            if (best != null && bestScore >= CLUSTER_SIMILARITY_THRESHOLD) {
                                best.absorb(descriptor, photoKey)
                            } else {
                                val clusterId = UUID.randomUUID().toString().take(12)
                                val thumbFile = File(facesDir, "$clusterId.jpg")
                                val savedThumb = saveFaceCrop(bitmap, bounds, thumbFile)
                                if (savedThumb) {
                                    newFaceFiles += thumbFile.name
                                    clusters += MutableCluster(
                                        id = clusterId,
                                        coverFacePath = thumbFile.absolutePath,
                                        centroid = descriptor.copyOf(),
                                        count = 1,
                                        photoPaths = linkedSetOf(photoKey)
                                    )
                                }
                            }
                        }
                    } catch (e: Throwable) {
                        SafeLog.w(TAG, "Skipping photo during face scan", e)
                    } finally {
                        if (!bitmap.isRecycled) bitmap.recycle()
                    }
                }
            } finally {
                runCatching { detector.close() }
            }

            // Prune stale face thumbnails from earlier scans
            facesDir.listFiles()?.forEach { file ->
                if (file.name !in newFaceFiles) runCatching { file.delete() }
            }

            val persisted = clusters
                .sortedByDescending { it.photoPaths.size }
                .map { cluster ->
                    val preservedName = cluster.photoPaths
                        .mapNotNull { existingNamesByPhoto[it] }
                        .groupingBy { it }
                        .eachCount()
                        .maxByOrNull { it.value }
                        ?.key
                        .orEmpty()
                    PersistedCluster(
                        id = cluster.id,
                        name = preservedName,
                        coverFacePath = cluster.coverFacePath,
                        photoPaths = cluster.photoPaths.toList()
                    )
                }

            writeSavedInternal(persisted)
            persisted.map { it.toPublic() }
        }

    private suspend fun detectFaces(
        detector: com.google.mlkit.vision.face.FaceDetector,
        bitmap: Bitmap
    ): List<Face> = suspendCancellableCoroutine { cont ->
        val input = InputImage.fromBitmap(bitmap, 0)
        detector.process(input)
            .addOnSuccessListener { faces ->
                if (cont.isActive) cont.resume(faces)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(emptyList())
            }
    }

    private fun queryRecentDevicePhotos(limit: Int): List<PhotoCandidate> {
        val result = mutableListOf<PhotoCandidate>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.DATA
        )
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        runCatching {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                while (cursor.moveToNext() && result.size < limit) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    val path = if (dataCol >= 0) cursor.getString(dataCol) else null
                    // Ignore app-internal cached faces/previews
                    if (path != null && (path.contains("/TeleBaksho/") || path.contains("/people/faces/"))) {
                        continue
                    }
                    result += PhotoCandidate(contentUri = uri, filePath = path)
                }
            }
        }
        return result
    }

    private fun decodeDownsampled(candidate: PhotoCandidate): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream1 = openPhotoStream(candidate) ?: return null
        stream1.use { BitmapFactory.decodeStream(it, null, opts) }
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null

        var sample = 1
        val longest = max(opts.outWidth, opts.outHeight)
        while (longest / sample > MAX_DECODE_SIDE) {
            sample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val stream2 = openPhotoStream(candidate) ?: return null
        return stream2.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
    }

    private fun openPhotoStream(candidate: PhotoCandidate) = runCatching {
        val file = candidate.filePath?.let(::File)
        if (file != null && file.isFile && file.canRead()) {
            file.inputStream()
        } else {
            context.contentResolver.openInputStream(candidate.contentUri)
        }
    }.getOrNull()

    private fun extractFaceDescriptor(bitmap: Bitmap, face: Face): FloatArray? {
        val box = clampRect(face.boundingBox, bitmap.width, bitmap.height)
        if (box.width() < 20 || box.height() < 20) return null

        val crop = runCatching {
            Bitmap.createBitmap(bitmap, box.left, box.top, box.width(), box.height())
        }.getOrNull() ?: return null

        val scaled = try {
            Bitmap.createScaledBitmap(crop, PATCH_SIZE, PATCH_SIZE, true)
        } finally {
            if (crop !== bitmap && !crop.isRecycled) crop.recycle()
        }

        // 16x16 grayscale + 4 landmark geometry features = 260 floats
        val vector = FloatArray(PATCH_SIZE * PATCH_SIZE + 4)
        var mean = 0f
        var idx = 0
        try {
            for (y in 0 until PATCH_SIZE) {
                for (x in 0 until PATCH_SIZE) {
                    val px = scaled.getPixel(x, y)
                    val luma = 0.299f * Color.red(px) + 0.587f * Color.green(px) + 0.114f * Color.blue(px)
                    vector[idx++] = luma
                    mean += luma
                }
            }
        } finally {
            if (!scaled.isRecycled) scaled.recycle()
        }

        val patchCount = PATCH_SIZE * PATCH_SIZE
        mean /= patchCount
        var normSq = 0f
        for (i in 0 until patchCount) {
            val centered = vector[i] - mean
            vector[i] = centered
            normSq += centered * centered
        }
        val patchNorm = sqrt(normSq).coerceAtLeast(1e-5f)
        for (i in 0 until patchCount) {
            vector[i] /= patchNorm
        }

        // Append normalized landmark geometry ratios (weighted to support pose stability)
        val w = box.width().toFloat().coerceAtLeast(1f)
        val h = box.height().toFloat().coerceAtLeast(1f)
        val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
        val nose = face.getLandmark(FaceLandmark.NOSE_BASE)?.position
        val mouth = face.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position

        val eyeDist = if (leftEye != null && rightEye != null) {
            hypot(rightEye.x - leftEye.x, rightEye.y - leftEye.y) / w
        } else 0.42f
        val eyeMidY = if (leftEye != null && rightEye != null) (leftEye.y + rightEye.y) / 2f else box.top + h * 0.38f
        val eyeToNose = if (nose != null) ((nose.y - eyeMidY) / h).coerceIn(0f, 1f) else 0.24f
        val eyeToMouth = if (mouth != null) ((mouth.y - eyeMidY) / h).coerceIn(0f, 1f) else 0.45f
        val aspect = (w / h).coerceIn(0.5f, 1.5f)

        val geomWeight = 0.35f
        vector[patchCount] = eyeDist * geomWeight
        vector[patchCount + 1] = eyeToNose * geomWeight
        vector[patchCount + 2] = eyeToMouth * geomWeight
        vector[patchCount + 3] = aspect * geomWeight

        return normalizeL2(vector)
    }

    private fun saveFaceCrop(bitmap: Bitmap, rawBounds: Rect, outFile: File): Boolean {
        val padX = (rawBounds.width() * 0.28f).toInt()
        val padY = (rawBounds.height() * 0.28f).toInt()
        val padded = clampRect(
            Rect(
                rawBounds.left - padX,
                rawBounds.top - padY,
                rawBounds.right + padX,
                rawBounds.bottom + padY
            ),
            bitmap.width,
            bitmap.height
        )
        if (padded.width() < 16 || padded.height() < 16) return false
        return runCatching {
            val crop = Bitmap.createBitmap(bitmap, padded.left, padded.top, padded.width(), padded.height())
            val thumb = Bitmap.createScaledBitmap(crop, THUMB_SIZE, THUMB_SIZE, true)
            if (crop !== thumb && !crop.isRecycled) crop.recycle()
            FileOutputStream(outFile).use { out ->
                thumb.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            if (!thumb.isRecycled) thumb.recycle()
            outFile.isFile && outFile.length() > 0L
        }.getOrDefault(false)
    }

    private fun clampRect(r: Rect, width: Int, height: Int): Rect {
        val l = r.left.coerceIn(0, max(0, width - 1))
        val t = r.top.coerceIn(0, max(0, height - 1))
        val ri = r.right.coerceIn(l, width)
        val b = r.bottom.coerceIn(t, height)
        return Rect(l, t, ri, b)
    }

    private fun hypot(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)

    private fun normalizeL2(v: FloatArray): FloatArray {
        var sum = 0f
        for (x in v) sum += x * x
        val norm = sqrt(sum).coerceAtLeast(1e-5f)
        for (i in v.indices) v[i] /= norm
        return v
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dot = 0f
        val n = min(a.size, b.size)
        for (i in 0 until n) dot += a[i] * b[i]
        return dot
    }

    private fun readSavedInternal(): List<PersistedCluster> {
        val file = indexFile
        if (!file.isFile) return emptyList()
        return runCatching {
            json.decodeFromString<List<PersistedCluster>>(file.readText())
                .filter { it.photoPaths.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    private fun writeSavedInternal(clusters: List<PersistedCluster>) {
        runCatching {
            peopleDir.mkdirs()
            indexFile.writeText(json.encodeToString(clusters))
        }.onFailure { SafeLog.w(TAG, "Failed to persist people index", it) }
    }

    private data class PhotoCandidate(
        val contentUri: Uri,
        val filePath: String?
    )

    private class MutableCluster(
        val id: String,
        val coverFacePath: String,
        val centroid: FloatArray,
        var count: Int,
        val photoPaths: LinkedHashSet<String>
    ) {
        fun absorb(descriptor: FloatArray, photoKey: String) {
            photoPaths += photoKey
            val prevWeight = count.toFloat()
            count++
            var sumSq = 0f
            for (i in centroid.indices) {
                val updated = (centroid[i] * prevWeight + descriptor[i]) / count
                centroid[i] = updated
                sumSq += updated * updated
            }
            val norm = sqrt(sumSq).coerceAtLeast(1e-5f)
            for (i in centroid.indices) centroid[i] /= norm
        }
    }

    @Serializable
    private data class PersistedCluster(
        val id: String,
        val name: String,
        val coverFacePath: String,
        val photoPaths: List<String>
    ) {
        fun toPublic(): PersonCluster = PersonCluster(
            id = id,
            name = name,
            coverFacePath = coverFacePath,
            photoPaths = photoPaths
        )
    }

    private companion object {
        const val TAG = "AndroidPeopleFaceScanner"
        const val MAX_PHOTOS_TO_SCAN = 250
        const val MAX_DECODE_SIDE = 640
        const val PATCH_SIZE = 16
        const val THUMB_SIZE = 160
        const val CLUSTER_SIMILARITY_THRESHOLD = 0.80f
    }
}
