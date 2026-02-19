# Start Eureka Server
Write-Host "Starting Eureka Server..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\eureka-server'; mvn spring-boot:run"

Start-Sleep -Seconds 15

# Start API Gateway
Write-Host "Starting API Gateway..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\api-gateway'; mvn spring-boot:run"

Start-Sleep -Seconds 10

# Start Product Service
Write-Host "Starting Product Service..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\product-service'; mvn spring-boot:run"

Start-Sleep -Seconds 10

# Start Order Service
Write-Host "Starting Order Service..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\order-service'; mvn spring-boot:run"

Write-Host "`nAll services are starting..." -ForegroundColor Cyan
Write-Host "Eureka Server: http://localhost:8761" -ForegroundColor Yellow
Write-Host "API Gateway: http://localhost:8080" -ForegroundColor Yellow
Write-Host "Product Service: http://localhost:8081/products" -ForegroundColor Yellow
Write-Host "Order Service: http://localhost:8082/orders" -ForegroundColor Yellow

