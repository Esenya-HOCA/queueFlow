param([switch]$Deploy = $true)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
function Invoke-CheckedCommand {
    param([string]$Program, [string[]]$Arguments)
    & $Program @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Program başarısız oldu ($LASTEXITCODE)." }
}
$previousDb = $env:DB_URL
$previousOllama = $env:OLLAMA_URL
$previousRequire = $env:REQUIRE_LLM
$previousPort = $env:QF_DEPLOY_PORT
try {
    Invoke-CheckedCommand docker @('compose','-p','queueflow-test','-f','compose.test.yaml','up','-d','--wait')
    $env:DB_URL = 'jdbc:postgresql://localhost:15432/kuyrukakisi'
    Write-Host 'Derleme ve birim testleri'
    Invoke-CheckedCommand mvn @('-B','-ntp','clean','package')
    Write-Host 'Entegrasyon testleri'
    Invoke-CheckedCommand mvn @('-B','-ntp','-Dtest=*IT','test')
    Write-Host 'Selenium testleri'
    Invoke-CheckedCommand mvn @('-B','-ntp','-Dtest=*E2E','test')
    Write-Host 'Yapay zekâ testleri'
    Invoke-CheckedCommand docker @('compose','-p','queueflow-ai','-f','compose.ai.yaml','up','-d','--wait')
    $ready = $false
    for ($i=0; $i -lt 60; $i++) {
        try { Invoke-RestMethod 'http://localhost:11435/api/tags' | Out-Null; $ready=$true; break }
        catch { Start-Sleep -Seconds 2 }
    }
    if (-not $ready) { throw 'Ollama hazır değil.' }
    Invoke-CheckedCommand docker @('compose','-p','queueflow-ai','-f','compose.ai.yaml','exec','-T','ollama','ollama','pull','qwen2.5:0.5b')
    $env:OLLAMA_URL = 'http://localhost:11435'
    $env:REQUIRE_LLM = 'true'
    Invoke-CheckedCommand java @('-cp','target/classes','com.queueflow.agent.TestAjani','target/ai-report.md')
    Write-Host 'Birleşik JaCoCo raporu ve eşik kontrolü'
    Invoke-CheckedCommand mvn @('-B','-ntp','-Pfull-coverage','-DskipTests','verify')
    if ($Deploy) {
        $env:QF_DEPLOY_PORT = '18080'
        Invoke-CheckedCommand docker @('compose','-p','queueflow-deploy-test','-f','compose.ci.yaml','up','-d','--build')
        $ready = $false
        for ($i=0; $i -lt 60; $i++) {
            try {
                $page = Invoke-WebRequest 'http://localhost:18080/business-calendar' -UseBasicParsing
                if ($page.Content.Contains('QueueFlow')) { $ready=$true; break }
            } catch {}
            Start-Sleep -Seconds 3
        }
        if (-not $ready) { throw 'Dağıtım doğrulanamadı.' }
        Write-Host 'Yerel test dağıtımı doğrulandı: http://localhost:18080'
    }
} finally {
    $env:DB_URL = $previousDb
    $env:OLLAMA_URL = $previousOllama
    $env:REQUIRE_LLM = $previousRequire
    $env:QF_DEPLOY_PORT = $previousPort
}
