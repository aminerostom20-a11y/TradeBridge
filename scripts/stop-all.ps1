param([string[]]$Labels=@('ui','7000','8092','8091','8081','8072','8071','h2'))
. "$PSScriptRoot/env.ps1"
foreach($n in $Labels){
 $file="$state/$n.pid"
 if(Test-Path $file){
  $idText,$ticks=(Get-Content $file).Split(' ')
  $p=Get-Process -Id $idText -ErrorAction SilentlyContinue
  if($p -and $p.StartTime.ToUniversalTime().Ticks -eq [long]$ticks -and $p.Name -in 'node','java'){
   Stop-Process -InputObject $p -Force
   $p.WaitForExit(8000) | Out-Null
  }
  Remove-Item -LiteralPath $file
 }
}
