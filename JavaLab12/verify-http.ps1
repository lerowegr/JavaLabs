param([string]$Java = 'java.exe')

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $jar = (Resolve-Path 'finance-web/target/finance-web-1.0-SNAPSHOT.jar').Path
    & $Java '-Dloader.main=ru.fa.finance.web.manual.FinanceApplication' -cp $jar 'org.springframework.boot.loader.launch.PropertiesLauncher'
    if ($LASTEXITCODE) { throw 'Manual wiring failed.' }

    foreach ($profile in @('default','jpa')) {
        $database = 'jdbc:h2:file:./target/smoke-' + [guid]::NewGuid().ToString()
        $logRoot = (New-Item -ItemType Directory -Force 'target').FullName
        $port = if ($profile -eq 'default') { 18090 } else { 18091 }
        $arguments = @('-jar',('"' + $jar + '"'),"--server.port=$port","--spring.profiles.active=$profile")
        if ($profile -eq 'jpa') { $arguments += "--spring.datasource.url=$database" }
        $server = Start-Process -FilePath $Java -ArgumentList $arguments -WindowStyle Hidden -PassThru `
            -RedirectStandardOutput (Join-Path $logRoot "$profile-server.log") `
            -RedirectStandardError (Join-Path $logRoot "$profile-server.err.log")
        try {
            $base = "http://127.0.0.1:$port"
            $deadline = (Get-Date).AddSeconds(45)
            $ready = $false
            while ((Get-Date) -lt $deadline) {
                if ($server.HasExited) { throw "Server exited for profile $profile" }
                try {
                    $null = Invoke-RestMethod "$base/api/transactions" -TimeoutSec 2
                    $ready = $true
                    break
                } catch {
                    Start-Sleep -Milliseconds 400
                }
            }
            if (-not $ready) { throw "Server did not start for profile $profile" }
            Write-Output "Profile: $profile"

            function Request($method, $path, $expected, $body) {
                $options = @{ Method = $method; Uri = "$base$path"; SkipHttpErrorCheck = $true }
                if ($null -ne $body) {
                    $options.ContentType = 'application/json'
                    $options.Body = $body
                }
                $response = Invoke-WebRequest @options
                if ($response.StatusCode -ne $expected) {
                    throw "$method $path returned $($response.StatusCode), expected $expected"
                }
                Write-Host "$method $path -> $($response.StatusCode)"
                if ($response.Content) {
                    $content = $response.Content
                    if ($content -is [byte[]]) { $content = [Text.Encoding]::UTF8.GetString($content) }
                    Write-Host $content
                    return $content | ConvertFrom-Json
                }
            }

            $body = '{"date":"2026-09-13","type":"EXPENSE","amount":1250.50,"category":"EDUCATION","description":"Java course"}'
            $created = Request POST '/api/transactions' 201 $body
            $id = $created.id
            if ($created.amount -ne 1250.50 -or $created.type -ne 'EXPENSE' -or -not $id) { throw 'Unexpected created transaction' }
            $all = @(Request GET '/api/transactions' 200)
            if ($all.Count -ne 1 -or $all[0].id -ne $id) { throw 'List does not contain the created transaction' }
            $found = Request GET "/api/transactions/$id" 200
            if ($found.id -ne $id -or $found.date -ne $created.date) { throw 'Wrong transaction returned by id' }
            $summary = Request GET '/api/reports/summary' 200
            if ($summary.count -ne 1 -or $summary.expenses -ne 1250.50 -or $summary.balance -ne -1250.50) { throw 'Wrong summary' }
            $category = Request GET '/api/reports/by-category' 200
            if ($category.EDUCATION -ne 1250.50) { throw 'Wrong category total' }
            $null = Request POST '/api/transactions' 400 $body.Replace('1250.50','1750.01')
            $afterRejection = Request GET '/api/reports/summary' 200
            if ($afterRejection.count -ne 1 -or $afterRejection.expenses -ne 1250.50) { throw 'Rejected expense changed storage' }
            Request DELETE "/api/transactions/$id" 204
            Request GET "/api/transactions/$id" 404
            Request DELETE "/api/transactions/$id" 404
            $null = Request POST '/api/transactions' 400 $body.Replace('1250.50','0')
            Write-Output "HTTP checks passed: $profile"
        } finally {
            if (-not $server.HasExited) { Stop-Process -Id $server.Id }
        }
    }
} finally {
    Pop-Location
}
