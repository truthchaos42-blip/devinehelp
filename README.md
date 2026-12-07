# Devinehelp — Local-First Android Logcat, Compose, Gradle/R8 & AI Triage Workbench

[![Devinehelp CI](https://github.com/truthchaos42-blip/devinehelp/actions/workflows/ci.yml/badge.svg)](https://github.com/truthchaos42-blip/devinehelp/actions/workflows/ci.yml)

**Devinehelp** is a native Windows desktop app (Electron) and Android companion app (`devinehelp-android`) built for Android developers who want **0 ms deterministic crash fingerprinting**, **client-side R8 deobfuscation**, **private local AI triage via Ollama (`gemma4:e2b`)**, and **optional cloud escalation (Gemini API / Antigravity Agent)**—backed by a self-pruning 25-rule library that syncs directly to `.agents/AGENTS.md`.

## Architecture

```mermaid
flowchart LR
  Phone["Pixel 11 (Devinehelp APK / USB ADB)"] <-->|"adb reverse (3000 & 11434) or Wi-Fi"| Server["Devinehelp Local Server (server.ts)"]
  Desktop["Windows Desktop App (Electron)"] <--> Server
  Server -->|"0 ms O(1) Fingerprint + R8 Retrace"| Library[".triage/triage-library.json (25-rule cap)"]
  Server -->|"Local-First Proxy (/api/ollama/*)"| Ollama["Ollama (gemma4:e2b · GBNF JSON Schema)"]
  Server -->|"Cloud Escalation (Optional)"| Gemini["Gemini API / Antigravity Agent"]
  Library -->|"Auto-Export Playbook"| Agents[".agents/AGENTS.md (IDE & Studio Agents)"]
```

## Quick Start (Windows Desktop)

1. **Launch Devinehelp Desktop:** Double-click `Devinehelp.lnk` (or `Launch-Devinehelp.bat`), or run:
   ```powershell
   npm run build
   npm run desktop
   ```
2. **Local Offline AI (Default — Free & Private):**
   - Ensure Ollama is running with `gemma4:e2b` (`ollama pull gemma4:e2b`).
   - Devinehelp defaults to **Ollama (`gemma4:e2b`)** with automatic server proxying (`/api/ollama/*`) so both desktop and Pixel 11 work seamlessly.
3. **Optional Cloud Escalation (`GEMINI_API_KEY`):**
   - Double-click `Set-GeminiApiKey.bat` to store your Gemini API key securely in the gitignored `.env` file (hidden input).

## Pixel 11 Companion App (`devinehelp-android`)

- **Build & Install APK:**
  ```powershell
  .\gradlew.bat :devinehelp-android:installDebug
  ```
- **USB Bridge (Fastest + Live ADB Crash Capture):** Double-click `Connect-Phone-USB.bat` while Devinehelp is open on your PC.
- **Wireless Wi-Fi Mode (No Cable):** Double-click `Enable-WiFi-Mode.bat`, restart `Devinehelp.lnk`, and open the **Devinehelp** app on your Pixel 11.
- **Offline Fallback:** If unplugged from your PC, the Pixel 11 APK automatically loads the bundled Devinehelp UI so you can browse saved rules and run offline R8/JSON triage anywhere.

## Verification & Golden Eval Suite

- **Deterministic unit tests (15 tests):**
  ```powershell
  npm test
  ```
- **TypeScript type-check & production build:**
  ```powershell
  npm run lint
  npm run build
  ```
- **Live Ollama `gemma4:e2b` Golden Eval benchmark (6 real Android cases):**
  ```powershell
  npm run eval:ollama
  ```

## Workspace Layout

- `src/` — React + TypeScript triage UI, deterministic guardrails, R8 retracer, crash fingerprinter, JSON rescue, and 25-rule library engine
- `server.ts` — Local Express server (`127.0.0.1:3000` by default), safe ADB crash capture, `/api/ollama/*` proxy, workspace sync, and Gemini/Antigravity endpoints
- `electron/main.cjs` — Native Windows Electron wrapper
- `devinehelp-android/` — Installable Android companion APK (`com.devinehelp.app`)
- `scripts/eval-ollama.ts` — Golden Eval runner for benchmarking local LLMs
- `app/` — Separate Android Compose sample project (**Chatbot Academy**, `com.aistudio.chatbotacademy.qvxrkm`)
