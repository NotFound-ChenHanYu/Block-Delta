param(
    [Parameter(Mandatory = $true)][string]$InputPath,
    [Parameter(Mandatory = $true)][string]$OutputDirectory
)

$ErrorActionPreference = 'Stop'
$projectDirectory = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).Path
$decompilerJar = Join-Path $projectDirectory 'tools/lib/procyon-decompiler-0.6.0.jar'
$resolvedInput = (Resolve-Path -LiteralPath $InputPath).Path
if (-not (Test-Path -LiteralPath $decompilerJar -PathType Leaf)) {
    throw "Missing Procyon release: $decompilerJar"
}
$javaCommand = if ($env:JAVA_HOME -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin/java.exe'))) {
    Join-Path $env:JAVA_HOME 'bin/java.exe'
} else {
    (Get-Command java -ErrorAction Stop).Source
}
New-Item -ItemType Directory -Path $OutputDirectory -Force | Out-Null
$resolvedOutput = (Resolve-Path -LiteralPath $OutputDirectory).Path
$decompilerArguments = @(
    '-Xmx4G', '-Dfile.encoding=UTF-8', '-jar', $decompilerJar,
    '--unicode', '--retain-explicit-casts', '-o', $resolvedOutput, $resolvedInput
)
& $javaCommand @decompilerArguments
exit $LASTEXITCODE
