. "$PSScriptRoot/env.ps1"
foreach($service in 'service-user','service-product','service-order','service-assistant','api-gateway'){
 $instances=@((Invoke-RestMethod "$registry/ns/instance/list?serviceName=$service&healthyOnly=true").hosts)
 $expected=if($service -eq 'service-user'){2}else{1}
 if($instances.Count -ne $expected){throw "$service instances: $($instances.Count)"}
 Write-Output "$service healthy $($instances.port)"
}
Wait-Url gateway 'http://127.0.0.1:7000/api/products' '"code":0'
Wait-Url storefront 'http://127.0.0.1:5173/' 'TradeBridge'
