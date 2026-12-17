param([switch]$Clean)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root 'src'
$out = Join-Path $root 'out'
$lib = Join-Path $root 'lib'

if ($Clean -and (Test-Path $out)) {
    Remove-Item -LiteralPath $out -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $out | Out-Null

$sources = @(Get-ChildItem -LiteralPath $src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) {
    throw "No Java sources found under $src"
}

$classpath = if (Test-Path $lib) { (@(Get-ChildItem -LiteralPath $lib -Filter *.jar | ForEach-Object { $_.FullName }) -join ';') } else { '' }
$arguments = @('-encoding', 'UTF-8', '--release', '21', '-d', $out)
if ($classpath) {
    $arguments += @('-cp', $classpath)
}
$arguments += $sources

& javac @arguments
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE"
}

$images = Join-Path $src 'images'
if (Test-Path $images) {
    Copy-Item -LiteralPath $images -Destination $out -Recurse -Force
}

Write-Host "Build OK: $($sources.Count) source files -> $out"
