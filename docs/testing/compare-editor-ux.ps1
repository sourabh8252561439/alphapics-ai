# Read-only screenshot review: create compact reference/current pairs, never update goldens.
Add-Type -AssemblyName System.Drawing
$reviewDir = Join-Path $PSScriptRoot '../../app/build/outputs/editor-ux-review'
New-Item -ItemType Directory -Force -Path $reviewDir | Out-Null
Get-ChildItem (Join-Path $PSScriptRoot '../../app/build/outputs/roborazzi') -Filter 'editor_*_actual.png' | ForEach-Object {
    $baseName = $_.Name.Replace('_actual.png', '.png')
    $referencePath = Join-Path $PSScriptRoot "../../app/src/test/screenshots/$baseName"
    $current = [System.Drawing.Image]::FromFile($_.FullName)
    $reference = if (Test-Path -LiteralPath $referencePath) { [System.Drawing.Image]::FromFile((Resolve-Path -LiteralPath $referencePath)) } else { $null }
    $canvas = [System.Drawing.Bitmap]::new(800, 1000)
    $graphics = [System.Drawing.Graphics]::FromImage($canvas)
    try {
        $graphics.Clear([System.Drawing.Color]::DarkGray)
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        if ($reference) {
            $scale = [Math]::Min(400.0 / $reference.Width, 1000.0 / $reference.Height)
            $graphics.DrawImage($reference, 0, 0, [int]($reference.Width * $scale), [int]($reference.Height * $scale))
        }
        $scale = [Math]::Min(400.0 / $current.Width, 1000.0 / $current.Height)
        $graphics.DrawImage($current, 400, 0, [int]($current.Width * $scale), [int]($current.Height * $scale))
        $canvas.Save((Join-Path $reviewDir $baseName), [System.Drawing.Imaging.ImageFormat]::Png)
    } finally { $graphics.Dispose(); $canvas.Dispose(); $current.Dispose(); if ($reference) { $reference.Dispose() } }
}
