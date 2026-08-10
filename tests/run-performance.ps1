param(
  [string]$BaseUrl = 'http://localhost:18080',
  [string]$Path = '/categories/tree',
  [int]$Requests = 20,
  [int]$DelayMs = 0
)

$ErrorActionPreference = 'Stop'
$times = [System.Collections.Generic.List[double]]::new()
for ($i = 0; $i -lt $Requests; $i++) {
  $watch = [Diagnostics.Stopwatch]::StartNew()
  $response = Invoke-WebRequest -UseBasicParsing -Uri "$BaseUrl$Path" -TimeoutSec 15
  $watch.Stop()
  if ($response.StatusCode -ne 200) { throw "request $i returned $($response.StatusCode)" }
  $times.Add($watch.Elapsed.TotalMilliseconds)
  if ($DelayMs -gt 0) { Start-Sleep -Milliseconds $DelayMs }
}
$sorted = $times | Sort-Object
$p95 = $sorted[[Math]::Floor($Requests * 0.95) - 1]
$avg = ($times | Measure-Object -Average).Average
Write-Host ("Performance {0}: requests={1}, avg_ms={2:N1}, p95_ms={3:N1}" -f $Path,$Requests,$avg,$p95)
if ($p95 -gt 1000) { exit 1 }
