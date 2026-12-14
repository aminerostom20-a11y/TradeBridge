. "$PSScriptRoot/env.ps1"
$evidence=(Resolve-Path '../../04_TESTING_AND_VERIFICATION').Path
$commit=git rev-parse HEAD
"$(Get-Date -Format o) $commit" | Set-Content "$evidence/services.txt" -Encoding utf8
& "$PSScriptRoot/smoke-check.ps1" | Out-File "$evidence/services.txt" -Encoding utf8 -Append
foreach($item in 'scripts/business','scripts/governance','scripts/extended','scripts/assistant','front-end/qa','scripts/measure'){
 $label=Split-Path $item -Leaf
 node "$item.mjs" | Tee-Object -Variable lines
 $code=$LASTEXITCODE
 $lines | Set-Content "$evidence/$label.txt" -Encoding utf8
 if($code){throw "$label failed"}
}
Get-Content '.runtime/8091.log' | Select-String 'caller=order|interruption after reservation|Reconciled order=' | ForEach-Object {$_.Line} | Set-Content "$evidence/order-traces.txt" -Encoding utf8
Copy-Item 'service-assistant/target/surefire-reports/shop.assistant.ChatTest.txt' "$evidence/assistant-junit.txt"
