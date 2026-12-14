$ErrorActionPreference='Stop'
$repo=(Resolve-Path "$PSScriptRoot/..").Path
Set-Location -LiteralPath $repo
$env:JAVA_HOME=Split-Path (Split-Path (Get-Command javac.exe).Source)
$java="$env:JAVA_HOME/bin/java.exe"
if ((& $java -version 2>&1 | Out-String) -notmatch 'version "17\.') {throw 'Temurin 17 required on PATH'}
$state="$repo/.runtime"
$null=New-Item -ItemType Directory -Force -Path $state,"$state/db"
$env:PLAYWRIGHT_BROWSERS_PATH="$state/browsers"
function Get-DemoKey([string]$label){
 $file="$state/$label.key"
 if(!(Test-Path $file)){
  $bytes=New-Object byte[] 48
  [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
  [IO.File]::WriteAllText($file,[Convert]::ToBase64String($bytes))
 }
 return [IO.File]::ReadAllText($file)
}
function Start-Local([string]$label,[string]$exe,[string[]]$params,[string]$folder=$repo){
 $process=Start-Process -FilePath $exe -ArgumentList $params -WorkingDirectory $folder -WindowStyle Hidden -PassThru -RedirectStandardOutput "$state/$label.log" -RedirectStandardError "$state/$label.err"
 "$($process.Id) $($process.StartTime.ToUniversalTime().Ticks)" | Set-Content "$state/$label.pid" -Encoding ascii
 Write-Host "Starting $label PID $($process.Id)"
}
function Wait-Url($label,$url,$match){
 for ($i=0;$i -lt 100;$i++){
  $response=curl.exe --noproxy '*' -s --max-time 2 $url
  if($LASTEXITCODE -eq 0 -and ($response -join '') -match $match){Write-Host "$label ready";return}
  if(Test-Path "$state/$label.pid"){
   $procId=(Get-Content "$state/$label.pid").Split(' ')[0]
   if(!(Get-Process -Id $procId -ErrorAction SilentlyContinue)){break}
  }
  Start-Sleep -Milliseconds 850
 }
 throw "$label failed. See .runtime/$label.log and .err"
}
$registry='http://127.0.0.1:8848/nacos/v1'
$configUrl="$registry/cs/configs?dataId=tradebridge.properties&group=TRADEBRIDGE"
