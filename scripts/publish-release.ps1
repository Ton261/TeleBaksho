param(
    [string]$Version = '',
    [string]$Notes = ''
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $repoRoot

$env:JAVA_HOME = 'E:\dev-tools\jdk-21'
$env:ANDROID_HOME = 'E:\dev-tools\android-sdk'
$env:ANDROID_SDK_ROOT = 'E:\dev-tools\android-sdk'
$env:GRADLE_USER_HOME = 'E:\dev-tools\.gradle'
$env:PATH = "E:\dev-tools\jdk-21\bin;E:\dev-tools\android-sdk\platform-tools;E:\dev-tools\gh\bin;$env:PATH"

if ([string]::IsNullOrWhiteSpace($Version)) {
    $toml = Get-Content (Join-Path $repoRoot 'gradle\libs.versions.toml') -Raw
    if ($toml -match 'appVersion\s*=\s*"([^"]+)"') {
        $Version = $Matches[1]
    } else {
        throw 'Could not read appVersion from gradle/libs.versions.toml'
    }
}

$tag = if ($Version.StartsWith('v')) { $Version } else { "v$Version" }
$verNum = $tag.TrimStart('v')

Write-Host "Building signed release APKs for TeleBaksho $tag..."
& .\gradlew.bat :android:assembleRelease --no-daemon
if ($LASTEXITCODE -ne 0) {
    throw "Gradle assembleRelease failed with exit code $LASTEXITCODE"
}

$apkDir = Join-Path $repoRoot 'android\build\outputs\apk\release'
$assets = @(
    (Join-Path $apkDir "TeleBaksho-$verNum-arm64-v8a-release.apk"),
    (Join-Path $apkDir "TeleBaksho-$verNum-armeabi-v7a-release.apk"),
    (Join-Path $apkDir "TeleBaksho-$verNum-universal-release.apk")
) | Where-Object { Test-Path $_ }

if ($assets.Count -eq 0) {
    throw "No release APKs found in $apkDir for version $verNum"
}

if ([string]::IsNullOrWhiteSpace($Notes)) {
    $Notes = "TeleBaksho $tag release with in-app GitHub Releases auto-update support."
}

Write-Host "Publishing release $tag to Ton261/TeleBaksho with $($assets.Count) APK assets..."
$ghExe = 'E:\dev-tools\gh\bin\gh.exe'
$ghArgs = @('release', 'create', $tag) + $assets + @('--repo', 'Ton261/TeleBaksho', '--title', "TeleBaksho $tag", '--notes', $Notes)
& $ghExe @ghArgs
if ($LASTEXITCODE -ne 0) {
    throw "gh release create failed with exit code $LASTEXITCODE"
}

Write-Host "Release $tag published successfully!"
