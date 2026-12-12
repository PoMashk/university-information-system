param([switch]$Demo, [switch]$Check)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$jdkRoot = $env:JAVA_HOME
if (-not $jdkRoot -or -not (Test-Path -LiteralPath (Join-Path $jdkRoot 'bin\javac.exe'))) {
    $jdk = Get-ChildItem -LiteralPath (Join-Path $env:USERPROFILE '.jdks') -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'bin\javac.exe') } | Select-Object -First 1
    if ($jdk) { $jdkRoot = $jdk.FullName }
    else {
        $compiler = Get-Command javac.exe -ErrorAction SilentlyContinue
        if ($compiler) { $jdkRoot = Split-Path (Split-Path $compiler.Source) }
    }
}
if (-not $jdkRoot) { throw 'Install JDK 21 and set JAVA_HOME.' }
New-Item -ItemType Directory -Force -Path 'build\classes' | Out-Null
$javaSources = @(Get-ChildItem 'src\main\java\university\*.java')
if ($Check) { $javaSources += @(Get-ChildItem 'src\test\java\university\*.java') }
& (Join-Path $jdkRoot 'bin\javac.exe') -encoding UTF-8 -d 'build\classes' $javaSources.FullName
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
if ($Check) { & (Join-Path $jdkRoot 'bin\java.exe') '-Dfile.encoding=UTF-8' -cp 'build\classes' university.DomainChecks }
elseif ($Demo) { & (Join-Path $jdkRoot 'bin\java.exe') '-Dfile.encoding=UTF-8' -cp 'build\classes' university.ConsoleApp --demo }
else { & (Join-Path $jdkRoot 'bin\java.exe') '-Dfile.encoding=UTF-8' -cp 'build\classes' university.ConsoleApp }
