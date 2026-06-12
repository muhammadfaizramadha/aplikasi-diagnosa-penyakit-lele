$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$sourceRoot = Join-Path $projectRoot "src\main\java"
$targetRoot = Join-Path $projectRoot "target\classes"

New-Item -ItemType Directory -Force -Path $targetRoot | Out-Null

$sources = Get-ChildItem -Path $sourceRoot -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $sources) {
    throw "Tidak ada file Java di $sourceRoot"
}

javac -encoding UTF-8 -d $targetRoot $sources
java -cp $targetRoot com.leleapp.Main
