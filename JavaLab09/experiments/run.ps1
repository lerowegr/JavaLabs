param(
    [string]$Maven = 'mvn',
    [string]$LocalRepo
)

$ErrorActionPreference = 'Stop'
if (-not $env:JAVA_HOME) { throw 'Set JAVA_HOME to JDK 25.' }

$repoOption = @()
if ($LocalRepo) { $repoOption = @("-Dmaven.repo.local=$LocalRepo") }
$jdk = Join-Path $env:JAVA_HOME 'bin'
$java = Join-Path $jdk 'java.exe'
$javac = Join-Path $jdk 'javac.exe'
$jar = Join-Path $jdk 'jar.exe'
$jlink = Join-Path $jdk 'jlink.exe'

Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    & $Maven -B -ntp @repoOption package
    if ($LASTEXITCODE) { throw 'Maven build failed.' }

    $output = New-Item -ItemType Directory -Force 'target/jpms'
    $core = (Resolve-Path 'finance-core/target/finance-core-1.0-SNAPSHOT.jar').Path
    $cli = (Resolve-Path 'finance-cli/target/finance-cli-1.0-SNAPSHOT.jar').Path
    $reflect = (Resolve-Path 'finance-reflect/target/finance-reflect-1.0-SNAPSHOT.jar').Path
    $coreSource = (Resolve-Path 'finance-core/src/main/java').Path

    Write-Output 'Обычный запуск на module path'
    & $java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' --module-path "$core;$cli" -m 'ru.fa.finance.cli/ru.fa.finance.cli.Main'
    if ($LASTEXITCODE) { throw 'CLI launch failed.' }

    Write-Output 'Неэкспортируемый пакет'
    $blocked = New-Item -ItemType Directory -Force (Join-Path $output.FullName 'blocked')
    $probe = Join-Path $blocked.FullName 'Probe.java'
    'package ru.fa.finance.cli; import ru.fa.finance.internal.InternalCalculator; class Probe {}' |
        Set-Content -Encoding utf8 $probe
    & $javac '-J-Dstdout.encoding=UTF-8' '-J-Dstderr.encoding=UTF-8' --module-path $core -d $blocked.FullName 'finance-cli/src/main/java/module-info.java' 'finance-cli/src/main/java/ru/fa/finance/app/AnalyticsDataDemoApp.java' $probe
    if ($LASTEXITCODE -eq 0) { throw 'The internal package was unexpectedly accessible.' }

    Write-Output 'Только exports'
    $closed = New-Item -ItemType Directory -Force (Join-Path $output.FullName 'closed')
    $descriptor = Join-Path $closed.FullName 'module-info.java'
    Get-Content -Encoding utf8 (Join-Path $coreSource 'module-info.java') |
        Where-Object { $_ -notmatch '^\s*opens ' } |
        Set-Content -Encoding utf8 $descriptor
    & $javac -encoding UTF-8 --patch-module "ru.fa.finance.core=$coreSource" -d $closed.FullName $descriptor
    if ($LASTEXITCODE) { throw 'Compilation of the exports-only descriptor failed.' }
    $closedJar = Join-Path $output.FullName 'finance-core-exports-only.jar'
    Copy-Item -LiteralPath $core -Destination $closedJar -Force
    & $jar --update --file $closedJar -C $closed.FullName module-info.class
    if ($LASTEXITCODE) { throw 'Replacement of the exports-only descriptor failed.' }
    & $java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' --module-path "$closedJar;$reflect" -m 'ru.fa.finance.reflect/ru.fa.finance.reflect.ReflectionDemo'
    if ($LASTEXITCODE) { throw 'The exports-only run failed.' }

    Write-Output 'exports и направленный opens'
    & $java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' --module-path "$core;$reflect" -m 'ru.fa.finance.reflect/ru.fa.finance.reflect.ReflectionDemo'
    if ($LASTEXITCODE) { throw 'The qualified opens run failed.' }

    Write-Output 'Автоматический модуль'
    $legacy = New-Item -ItemType Directory -Force (Join-Path $output.FullName 'legacy')
    $automatic = New-Item -ItemType Directory -Force (Join-Path $output.FullName 'automatic')
    $legacyJar = Join-Path $output.FullName 'legacy-utils.jar'
    & $javac -d $legacy.FullName 'experiments/legacy/ru/fa/finance/legacy/MoneyLabel.java'
    if ($LASTEXITCODE) { throw 'Legacy library compilation failed.' }
    & $jar --create --file $legacyJar -C $legacy.FullName .
    if ($LASTEXITCODE) { throw 'Legacy JAR creation failed.' }
    & $jar --describe-module --file $legacyJar
    if ($LASTEXITCODE) { throw 'Legacy JAR inspection failed.' }
    & $javac --module-path $legacyJar -d $automatic.FullName 'experiments/automatic/module-info.java' 'experiments/automatic/ru/fa/finance/automatic/AutomaticDemo.java'
    if ($LASTEXITCODE) { throw 'Automatic module client compilation failed.' }
    & $java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' --module-path "$legacyJar;$automatic" -m 'ru.fa.finance.automatic/ru.fa.finance.automatic.AutomaticDemo'
    if ($LASTEXITCODE) { throw 'Automatic module client launch failed.' }

    Write-Output 'Сборка runtime image'
    $image = Join-Path $output.FullName 'runtime'
    if (Test-Path -LiteralPath $image) {
        $resolvedImage = (Resolve-Path -LiteralPath $image).Path
        if ($resolvedImage -ne (Join-Path $output.FullName 'runtime')) { throw 'Unexpected runtime image path.' }
        Remove-Item -LiteralPath $resolvedImage -Recurse -Force
    }
    & $jlink --module-path "$env:JAVA_HOME/jmods;$core;$cli" --add-modules ru.fa.finance.cli --launcher 'finance=ru.fa.finance.cli/ru.fa.finance.cli.Main' --strip-debug --no-header-files --no-man-pages --output $image
    if ($LASTEXITCODE) { throw 'jlink failed.' }
    $size = (Get-ChildItem -LiteralPath $image -File -Recurse | Measure-Object -Property Length -Sum).Sum
    Write-Output "Размер runtime image: $size байт"
    $modules = & "$image/bin/java.exe" --list-modules
    if ($LASTEXITCODE) { throw 'Module inspection failed.' }
    Write-Output "Модулей в образе: $($modules.Length)"
    $modules
    & "$image/bin/java.exe" '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -m 'ru.fa.finance.cli/ru.fa.finance.cli.Main'
    if ($LASTEXITCODE) { throw 'Runtime image launch failed.' }

    Write-Output 'Регрессия: лабораторная работа № 8'
    & $java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' --module-path "$core;$cli" -m 'ru.fa.finance.cli/ru.fa.finance.app.Lab08ValidationApp'
    if ($LASTEXITCODE) { throw 'Lab 8 regressions failed.' }
} finally {
    Pop-Location
}
