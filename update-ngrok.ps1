# 自动更新 ngrok 域名并重启后端脚本
# 使用方法: 右键 -> 使用 PowerShell 运行

Write-Host "=== 启动 ngrok 并自动更新配置 ===" -ForegroundColor Green

# 1. 启动 ngrok（后台运行）
Write-Host "正在启动 ngrok..." -ForegroundColor Yellow
Start-Process -FilePath ".\ngrok.exe" -ArgumentList "http", "8080" -WindowStyle Hidden

# 等待 ngrok 启动
Write-Host "等待 ngrok 启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

# 2. 获取 ngrok 公网地址
try {
    $ngrokInfo = Invoke-RestMethod -Uri "http://127.0.0.1:4040/api/tunnels" -ErrorAction Stop
    $publicUrl = $ngrokInfo.tunnels[0].public_url
    
    if (-not $publicUrl) {
        Write-Host "获取 ngrok 域名失败，请检查 ngrok 是否正常运行" -ForegroundColor Red
        pause
        exit
    }
    
    Write-Host "ngrok 公网地址: $publicUrl" -ForegroundColor Green
} catch {
    Write-Host "获取 ngrok 域名失败: $_" -ForegroundColor Red
    Write-Host "请检查 ngrok 是否已启动" -ForegroundColor Red
    pause
    exit
}

# 3. 更新 application.yml
$configFile = ".\Skillon-backend\src\main\resources\application.yml"
$content = Get-Content $configFile -Raw

# 替换 return-url
$content = $content -replace "return-url: https://.*\.ngrok-free\.app/alipay/return", "return-url: $publicUrl/alipay/return"

# 替换 notify-url  
$content = $content -replace "notify-url: https://.*\.ngrok-free\.app/alipay/notify", "notify-url: $publicUrl/alipay/notify"

# 保存文件
$content | Set-Content $configFile -NoNewline

Write-Host "application.yml 已更新" -ForegroundColor Green

# 4. 重新编译并启动后端
Write-Host "正在重新编译后端..." -ForegroundColor Yellow
Set-Location .\Skillon-backend

# 编译
mvn clean compile -q
if ($LASTEXITCODE -ne 0) {
    Write-Host "编译失败，请检查错误" -ForegroundColor Red
    pause
    exit
}

Write-Host "编译成功，正在启动后端..." -ForegroundColor Green

# 启动后端（在新窗口）
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WindowStyle Normal

Set-Location ..

Write-Host "" 
Write-Host "=== 完成！===" -ForegroundColor Green
Write-Host "ngrok 地址: $publicUrl" -ForegroundColor Cyan
Write-Host "支付宝回调地址已更新" -ForegroundColor Cyan
Write-Host "后端正在启动..." -ForegroundColor Cyan
Write-Host ""
Write-Host "按任意键关闭此窗口..." -ForegroundColor Gray
pause
