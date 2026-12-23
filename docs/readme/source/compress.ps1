# Turns the renders in out/ into the compressed files the README uses, in docs/readme.
#
#   powershell -File docs/readme/source/compress.ps1
#
# Panels and the banner become JPEGs at quality 86. social-preview.png and the download button stay
# PNG: GitHub's social preview wants a PNG under 1 MB, and the button needs its transparency.
Add-Type -AssemblyName System.Drawing
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$out = Join-Path $here "out"
$dest = Split-Path -Parent $here
$jpeg = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { $_.MimeType -eq "image/jpeg" }
$params = New-Object System.Drawing.Imaging.EncoderParameters(1)
$params.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter([System.Drawing.Imaging.Encoder]::Quality, 86L)

Get-ChildItem $out -Filter "*.png" | ForEach-Object {
    if ($_.Name -eq "download-button.png") {
        Copy-Item $_.FullName (Join-Path $dest $_.Name) -Force
    } else {
        $img = [System.Drawing.Image]::FromFile($_.FullName)
        $img.Save((Join-Path $dest ($_.BaseName + ".jpg")), $jpeg, $params)
        $img.Dispose()
    }
}
Copy-Item (Join-Path $out "banner.png") (Join-Path $dest "social-preview.png") -Force
Get-ChildItem $dest -File | Select-Object Name, @{ n = "KB"; e = { [math]::Round($_.Length / 1KB) } } | Format-Table -AutoSize
