# Devinehelp Android & Jetpack Compose Triage Playbook (`.agents/AGENTS.md`)

Generated for **Google Antigravity** (antigravity-preview-09-2026) & **Android Studio Agent Panel**.
Active Rule Count: 6 / 25 self-pruning rules.

## Core Android Guardrails for Antigravity
- Ground every edit in actual Kotlin, Gradle, or R8 `mapping.txt` symbols; never invent classes or dependencies.
- When touching `LazyColumn` / `LazyRow`, always provide stable unique `key` lambdas.
- When adding `@Serializable` DTOs or reflective models in R8-minified modules, verify explicit `-keep` rules.
- Before completing a crash fix, check the matching Crash Fingerprint (`fp-...`) below and run `./gradlew testDebugUnitTest`.

## Learned Project Crash & Build Rules (Priority Order)

### 1. R8 Full Mode Strips kotlinx.serialization Companion Serializer
Critical · Gradle & R8 · Score 1070.75 · 4 hits · Pinned · Fingerprint `fp-8af6daea`
Signature: `SerializationException @ LibrarySyncRepository.importJson`

1. Add keep rules for @kotlinx.serialization.Serializable classes and $Companion serializer() methods in proguard-rules.pro.
2. Verify org.jetbrains.kotlin.plugin.serialization matches the project Kotlin version in libs.versions.toml.
3. Re-test assembleRelease with ./gradlew :app:minifyReleaseWithR8 --info.

```kotlin
-keepattributes *Annotation*, InnerClasses
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> { static <1>$Companion Companion; }
```

### 2. Compose LazyColumn Duplicate Item Key Crash
High · Compose UI · Score 1049 · 3 hits · Pinned · Fingerprint `fp-3dc9cea2`
Signature: `IllegalArgumentException @ RuleListScreenKt.RuleListContent`

1. Ensure items(rules, key = { it.id }) uses a guaranteed unique immutable ID rather than normalized title or list index.
2. Deduplicate upstream StateFlow emissions with distinctBy { it.id } before rendering.

```kotlin
items(items = uiState.rules, key = { rule -> rule.id }) { rule -> RuleRow(rule) }
```

### 3. Gemma 4 E2B Context Window Overflow in MediaPipe / Ollama
High · Local AI · Score 39.75 · 2 hits · Fingerprint `fp-e957819c`
Signature: `LlmInferenceException @ LlmInferenceSession.generateResponseAsync`

1. Run prepareLogInput to trim logcat input to 60 anchor-windowed lines and cap payload at 2,000 characters (~500 tokens).
2. Pin temperature to 0.15 and increase maxTokens / num_ctx to >= 2048 so input + JSON response fit safely.

```kotlin
val sanitized = prepareLogInput(rawLog, trimToLast60Lines = true, maxChars = 2000)
```

### 4. Room Schema Identity Hash Mismatch After Entity Update
High · Storage & State · Score 30 · 0 hits · Fingerprint `fp-fc231605`
Signature: `IllegalStateException @ TriageDatabase_Impl$1.onValidateSchema`

1. Increment @Database(version = ...) in TriageDatabase.kt and add an explicit AutoMigration or Migration(old, new).
2. Export Room schemas via room.schemaLocation("$projectDir/schemas") to track column changes in Git.

```kotlin
@Database(entities = [TriageRuleEntity::class], version = 2, exportSchema = true)
```

### 5. Unused VectorDrawable Tint Inflation Notice in API 29 Emulator
Low · Compose UI · Score -21.25 · 0 hits

1. Use Icon(painter = painterResource(id), tint = MaterialTheme.colorScheme.onSurface) in Compose.

### 6. Deprecated AsyncTask Main Thread Warning in Legacy Demo
Low · Runtime Crash · Score -27 · 1 hit

1. Replace deprecated AsyncTask call with viewModelScope.launch(Dispatchers.IO).
2. Switch UI updates back to Main via withContext(Dispatchers.Main).
