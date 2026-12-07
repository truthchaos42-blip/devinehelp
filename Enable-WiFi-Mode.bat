@echo off
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$envFile = Join-Path '%~dp0' '.env';" ^
  "$lines = @(); if (Test-Path $envFile) { $lines = Get-Content $envFile | Where-Object { $_ -notmatch '^\s*HOST=' } };" ^
  "$lines += 'HOST=\"0.0.0.0\"';" ^
  "Set-Content -Path $envFile -Value $lines -Encoding UTF8;" ^
  "$ip = (Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -notlike '127.*' -and $_.IPAddress -notlike '169.254.*' -and $_.PrefixOrigin -ne 'WellKnown' } | Select-Object -First 1 -ExpandProperty IPAddress);" ^
  "Write-Host 'Enabled Wi-Fi LAN mode (HOST=0.0.0.0) in .env.' -ForegroundColor Green;" ^
  "Write-Host ('Restart Devinehelp.lnk on your PC, then open Devinehelp on your Pixel 11 (PC IP: http://' + $ip + ':3000).') -ForegroundColor Cyan;" ^
  "Write-Host 'Note: If Windows Firewall prompts, allow Private networks for Node.js.' -ForegroundColor Yellow"
pause
