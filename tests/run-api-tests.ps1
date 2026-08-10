param(
  [string]$BaseUrl = 'http://localhost:18080',
  [string]$Password = '123456'
)

$ErrorActionPreference = 'Stop'
$passed = 0
$failed = 0

function Assert-That([bool]$condition, [string]$name) {
  if ($condition) { Write-Host "PASS $name" -ForegroundColor Green; $script:passed++ }
  else { Write-Host "FAIL $name" -ForegroundColor Red; $script:failed++ }
}

function Invoke-Api([string]$method, [string]$path, $body = $null, [string]$token = $null) {
  $headers = @{}
  if ($token) { $headers.Authorization = "Bearer $token" }
  try {
    $params = @{ Uri = "$BaseUrl$path"; Method = $method; Headers = $headers; UseBasicParsing = $true; TimeoutSec = 15 }
    if ($null -ne $body) {
      $params.ContentType = 'application/json'
      $params.Body = $body | ConvertTo-Json -Depth 10
    }
    $response = Invoke-WebRequest @params
    return @{ Status = [int]$response.StatusCode; Json = ($response.Content | ConvertFrom-Json) }
  } catch {
    $response = $_.Exception.Response
    if ($null -eq $response) { throw }
    $reader = [IO.StreamReader]::new($response.GetResponseStream())
    return @{ Status = [int]$response.StatusCode; Json = ($reader.ReadToEnd() | ConvertFrom-Json) }
  }
}

function Login([string]$username) {
  $result = Invoke-Api 'POST' '/auth/login' @{ username = $username; password = $Password }
  Assert-That ($result.Status -eq 200 -and $result.Json.code -eq 200) "login $username"
  return $result.Json.data.token
}

$userToken = Login 'vayo'
$merchantToken = Login 'merchant1'
$adminToken = Login 'admin'

$public = Invoke-Api 'GET' '/categories/tree'
Assert-That ($public.Status -eq 200 -and $public.Json.code -eq 200 -and $null -ne $public.Json.data) 'public categories'

$unauthorized = Invoke-Api 'GET' '/order/user/3'
Assert-That ($unauthorized.Status -eq 403) 'unauthorized order access rejected'

$wrongOwner = Invoke-Api 'GET' '/order/user/4' $null $userToken
Assert-That ($wrongOwner.Status -eq 403) 'cross-user order access rejected'

$merchantOrders = Invoke-Api 'GET' '/order/merchant/1?page=1&size=10' $null $merchantToken
Assert-That ($merchantOrders.Status -eq 200 -and $merchantOrders.Json.code -eq 200) 'merchant order query'

$adminOrders = Invoke-Api 'GET' '/order/all?page=1&size=10' $null $adminToken
Assert-That ($adminOrders.Status -eq 200 -and $adminOrders.Json.code -eq 200) 'admin order query'

$invalidPage = Invoke-Api 'GET' '/order/user/3?page=0&size=10' $null $userToken
Assert-That ($invalidPage.Status -ge 400 -or $invalidPage.Json.code -ge 400) 'invalid page rejected'

$userAllComplaints = Invoke-Api 'GET' '/complaints/all' $null $userToken
Assert-That ($userAllComplaints.Status -eq 403) 'user cannot read all complaints'

$userDashboard = Invoke-Api 'GET' '/dashboard/metrics/1' $null $userToken
Assert-That ($userDashboard.Status -eq 403) 'user cannot read merchant dashboard'

$userBadgeCheck = Invoke-Api 'POST' '/badge/check/999999' $null $userToken
Assert-That ($userBadgeCheck.Status -eq 403) 'user cannot check another user badges'

$userMatch = Invoke-Api 'GET' '/skill-exchange/match?userId=999999' $null $userToken
Assert-That ($userMatch.Status -eq 403) 'user cannot match for another user'

$userMatchOther = Invoke-Api 'GET' '/skill-exchange/match/user/999999' $null $userToken
Assert-That ($userMatchOther.Status -eq 403 -or $userMatchOther.Json.code -eq 403) 'user cannot read another user match results'

$invalidMatchLimit = Invoke-Api 'GET' '/skill-exchange/match/user/3?limit=0' $null $userToken
Assert-That ($invalidMatchLimit.Status -ge 400 -or $invalidMatchLimit.Json.code -ge 400) 'invalid match limit rejected'

$userMerchantList = Invoke-Api 'GET' '/merchants/list' $null $userToken
Assert-That ($userMerchantList.Status -eq 403) 'user cannot read merchant management list'

$userMerchantStatus = Invoke-Api 'GET' '/merchants/status/0' $null $userToken
Assert-That ($userMerchantStatus.Status -eq 403) 'user cannot read merchant audit status'

$userAllServices = Invoke-Api 'GET' '/service/all' $null $userToken
Assert-That ($userAllServices.Status -eq 403) 'user cannot read all service management records'

$userMerchantServices = Invoke-Api 'GET' '/service/merchant/1/all' $null $userToken
Assert-That ($userMerchantServices.Status -eq 403) 'user cannot read merchant unpublished services'

Write-Host "API result: $passed passed, $failed failed"
if ($failed -gt 0) { exit 1 }
