param([switch]$Demo)
. "$PSScriptRoot/env.ps1"
if(!$Demo){throw 'Use -Demo to archive the local demo database and restore seed data.'}
& "$PSScriptRoot/stop-all.ps1"
if([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains 9092){throw 'H2 still running'}
$archive="$state/db-$(Get-Date -Format yyyyMMdd-HHmmss)"
New-Item -ItemType Directory -Path $archive | Out-Null
foreach($db in 'user','order','product','assistant'){
 foreach($ext in 'mv.db','trace.db'){
  $source="$state/db/$db.$ext"
  if(Test-Path -LiteralPath $source){Move-Item -LiteralPath $source -Destination $archive}
 }
}
if('tradebridge-redis' -in (docker ps --format '{{.Names}}')){
 $keys=docker exec tradebridge-redis redis-cli --scan --pattern 'tradebridge:catalog::*'
 foreach($cacheKey in $keys){if($cacheKey -like 'tradebridge:catalog::*'){docker exec tradebridge-redis redis-cli del $cacheKey | Out-Null}}
}
Write-Output 'Demo data archived locally. Start the stack to seed the four databases.'
