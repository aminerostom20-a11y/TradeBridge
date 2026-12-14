param([switch]$SkipBuild,[switch]$ServicesOnly,[string[]]$Restart)
. "$PSScriptRoot/env.ps1"
foreach($tool in 'docker','node','npm.cmd','curl.exe'){Get-Command $tool | Out-Null}
if((docker version --format '{{.Server.Os}}') -ne 'linux'){throw 'Start Docker Desktop with Linux containers'}
if(!$Restart){
if(Get-ChildItem "$state/*.pid"){throw 'Run scripts/stop-all.ps1 first'}
$occupied=[Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners() | Where-Object {$_.Port -in 9092,8071,8072,8081,8091,8092,7000,5173}
if($occupied){throw "Ports already in use: $($occupied.Port)"}
$names=docker ps -a --format '{{.Names}}'
if('nacos' -in $names){
 if((docker inspect -f '{{.Config.Image}}' nacos) -ne 'nacos/nacos-server:v2.2.1'){throw 'Expected Nacos 2.2.1'}
 docker start nacos | Out-Null
}else{
 $tok = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("TradeBridgeLocalDevTokenKey1234567890abcdef"))
 docker run -d --name nacos --restart unless-stopped -e MODE=standalone -e NACOS_AUTH_ENABLE=false -e NACOS_AUTH_IDENTITY_KEY=tradebridge -e NACOS_AUTH_IDENTITY_VALUE=tradebridge -e NACOS_AUTH_TOKEN=$tok -p 8848:8848 -p 9848:9848 -p 9849:9849 nacos/nacos-server:v2.2.1
}
Wait-Url nacos "$registry/console/health/readiness" 'OK'
if(!$env:TB_CACHE){$env:TB_CACHE='redis'}
if($env:TB_CACHE -eq 'redis'){
 if('tradebridge-redis' -in $names){docker start tradebridge-redis | Out-Null}else{docker run -d --name tradebridge-redis --restart unless-stopped -p 6379:6379 redis:7-alpine}
 for($k=0;$k -lt 20;$k++){if((docker exec tradebridge-redis redis-cli ping) -eq 'PONG'){break};Start-Sleep 1}
 if($k -eq 20){throw 'Redis unavailable'}
}
if((curl.exe -s -o NUL -w '%{http_code}' $configUrl) -eq '404'){
 if((curl.exe -s -X POST $configUrl --data-urlencode 'content@infra/tradebridge.properties') -ne 'true'){throw 'Nacos publish failed'}
}
if(!$SkipBuild){
 & .\mvnw.cmd -B -ntp -T 2 clean package
 if($LASTEXITCODE){throw 'Maven build failed'}
 Push-Location front-end
 try{
  npm.cmd ci --no-audit --no-fund
  if($LASTEXITCODE){throw 'npm ci failed'}
  npm.cmd run build
  if($LASTEXITCODE){throw 'Vue build failed'}
 }finally{Pop-Location}
}
$h2="$env:USERPROFILE\.m2\repository\com\h2database\h2\2.1.214\h2-2.1.214.jar"
if(!(Test-Path $h2)){throw 'Build first to resolve H2 2.1.214'}
}
$vm=@('-Xms32m','-Xmx192m','-XX:ActiveProcessorCount=2','-XX:TieredStopAtLevel=1','-Dfile.encoding=UTF-8','-Djava.net.preferIPv4Stack=true')
if(!$Restart){
Start-Local h2 $java ($vm+@('-cp',('"' + $h2 + '"'),'org.h2.tools.Server','-tcp','-tcpPort','9092','-baseDir','.runtime/db','-ifNotExists'))
for($k=0;$k -lt 30;$k++){
 if([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains 9092){break}
 Start-Sleep -Milliseconds 300
}
if($k -eq 30){throw 'H2 failed'}
}
$env:TB_SIGNING=Get-DemoKey signing
$env:TB_INTERNAL=Get-DemoKey internal
if(!$env:TB_PROFILES){$env:TB_PROFILES='demo,config'}
function Start-Module($module,$port){
 $env:TB_DB_PASSWORD=Get-DemoKey $module
 $env:TB_INIT=if($port -eq 8072){'never'}else{'always'}
 Start-Local $port $java ($vm+@('-jar',"$module/target/$module-1.0.jar","--server.port=$port","--spring.profiles.active=$env:TB_PROFILES"))
}
function Wait-Service($port){Wait-Url "$port" "http://127.0.0.1:$port/actuator/health" '"status":"UP"'}
if($Restart){
 $mapping=@{'8091'='service-order';'8081'='service-product';'8092'='service-assistant';'7000'='api-gateway';'8071'='service-user';'8072'='service-user'}
 foreach($port in $Restart){Start-Module $mapping[$port] $port}
 foreach($port in $Restart){Wait-Service $port}
 return
}
Start-Module service-user 8071
Start-Module service-product 8081
Start-Module service-order 8091
Wait-Service 8071
Start-Module service-user 8072
Start-Module service-assistant 8092
foreach($port in 8072,8081,8091,8092){Wait-Service $port}
Start-Module api-gateway 7000
Wait-Service 7000
if(!$ServicesOnly){
 Start-Local ui (Get-Command node.exe).Source @('node_modules/vite/bin/vite.js','--host','127.0.0.1','--strictPort') "$repo/front-end"
 Wait-Url ui 'http://127.0.0.1:5173/' 'TradeBridge'
 & "$PSScriptRoot/smoke-check.ps1"
}
