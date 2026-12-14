param(
    [string]$ApkPath = "app\build\outputs\apk\release\app-release-unsigned.apk"
)

if (-not (Test-Path $ApkPath)) {
    $signed = "app\build\outputs\apk\release\app-release.apk"
    if (Test-Path $signed) {
        $ApkPath = $signed
    } else {
        Write-Error "Release APK not found at '$ApkPath' or '$signed'. Run '.\gradlew.bat assembleRelease' first."
        exit 1
    }
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$fileInfo = Get-Item $ApkPath
$totalBytes = $fileInfo.Length
$totalMb = [Math]::Round($totalBytes / 1MB, 3)

Write-Host "=== RELEASE APK SIZE REPORT ==="
Write-Host ("APK: {0}" -f $fileInfo.FullName)
Write-Host ("Total Size: {0:N0} bytes ({1} MB) | Budget: 8.000 MB | Status: {2}" -f $totalBytes, $totalMb, $(if ($totalBytes -lt 8MB) { "UNDER BUDGET" } else { "OVER BUDGET" }))
Write-Host ""

$zip = [System.IO.Compression.ZipFile]::OpenRead($fileInfo.FullName)
try {
    $entries = $zip.Entries | Select-Object FullName, CompressedLength, Length

    Write-Host "--- Top 5 Largest Entries (compressed in APK) ---"
    $entries | Sort-Object CompressedLength -Descending | Select-Object -First 5 | ForEach-Object {
        $kb = [Math]::Round($_.CompressedLength / 1KB, 2)
        $pct = [Math]::Round(($_.CompressedLength * 100.0) / $totalBytes, 1)
        Write-Host ("  {0,-48} {1,8} KB ({2,5}%)" -f $_.FullName, $kb, $pct)
    }

    Write-Host ""
    Write-Host "--- Breakdown by Category (compressed in APK) ---"
    $grouped = $entries | Group-Object {
        if ($_.FullName -like "*.dex") { "DEX bytecode (*.dex)" }
        elseif ($_.FullName -eq "resources.arsc") { "Resource table (resources.arsc)" }
        elseif ($_.FullName -like "res/font/*") { "Fonts (res/font/*)" }
        elseif ($_.FullName -like "res/*") { "Resources (res/*)" }
        elseif ($_.FullName -like "lib/*") { "Native libs (lib/*)" }
        elseif ($_.FullName -like "assets/*") { "Assets (assets/*)" }
        else { "Other / Manifest / META-INF" }
    } | ForEach-Object {
        $sum = ($_.Group | Measure-Object CompressedLength -Sum).Sum
        [PSCustomObject]@{ Category = $_.Name; Bytes = $sum }
    } | Sort-Object Bytes -Descending

    $grouped | ForEach-Object {
        $kb = [Math]::Round($_.Bytes / 1KB, 2)
        $pct = [Math]::Round(($_.Bytes * 100.0) / $totalBytes, 1)
        Write-Host ("  {0,-34} {1,8} KB ({2,5}%)" -f $_.Category, $kb, $pct)
    }
} finally {
    $zip.Dispose()
}
