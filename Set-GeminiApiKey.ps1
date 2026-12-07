$ErrorActionPreference = 'Stop'
$envFile = Join-Path $PSScriptRoot '.env'

Write-Host 'Get a Gemini API key at: https://aistudio.google.com/apikey' -ForegroundColor Cyan
$secure = Read-Host -Prompt 'Enter GEMINI_API_KEY (input hidden)' -AsSecureString
$bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try {
  $plain = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr).Trim()
} finally {
  [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
}

if ([string]::IsNullOrWhiteSpace($plain)) {
  Write-Host 'No key entered. Aborted.' -ForegroundColor Yellow
  exit 1
}

$lines = @()
if (Test-Path $envFile) {
  $lines = Get-Content -Path $envFile | Where-Object { $_ -notmatch '^\s*GEMINI_API_KEY=' }
}
$lines += "GEMINI_API_KEY=`"$plain`""
if (-not ($lines -match '^\s*HOST=')) {
  $lines += 'HOST="127.0.0.1"'
}
Set-Content -Path $envFile -Value $lines -Encoding UTF8
Write-Host "Saved GEMINI_API_KEY to $envFile (gitignored). Restart Devinehelp to apply." -ForegroundColor Green
