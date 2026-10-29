# Nexus Hub architecture

**Owner:** 13th Chamber LLC (Joseph / Mastercyril)

This note lives in the **NexusApp** Android repo. The hub UI it describes is the static site deployed on Vercel. A copy of that static export is vendored at [`hub-snapshot/`](hub-snapshot/) (the hub project calls the same tree `dist/` or `deploy-ready/`). Paths below are for **this** repo unless they name a URL.

## Honest framing

- **QAI2** is the foundation model endpoint, served on **rented Modal GPUs** (Ollama-compatible). This is not an owned on-prem datacenter.
- The WordPress “data center” is a **knowledge shard metaphor** (pages grouped into memory / skills / research / code / logs), not physical colo. Shard URLs are listed in `docs/hub-snapshot/config.json`.
- The Android app ([Mastercyril/NexusApp](https://github.com/Mastercyril/NexusApp)) still launches through **Google AI Studio** until a standalone store path exists. `metadata.json` records `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API`. Display name: Quantum Nexus (`applicationId` `com.aistudio.quantumnexus.qxchamber`).
- On device, `ChamberFoundationAI` (`app/src/main/java/com/example/foundation/ChamberFoundationAI.kt`) runs locally. It does not call the Modal QAI2 URL. Optional Gemini enrichment uses a key from `.env` via the Secrets Gradle plugin (`BuildConfig.GEMINI_API_KEY`). IBM Quantum access uses `IBM_QUANTUM_TOKEN` the same way.
- API keys for OpenAI / Gemini are never hardcoded in the hub. Browser: `localStorage` under the nexus settings object. CLI: environment variables. See [HUB.md](HUB.md).

## Stack

```
┌─────────────────────┐     ┌──────────────────────────────┐
│  Nexus Hub (static) │────▶│  QAI2 on Modal (Ollama API)  │
│  Vercel / Puter     │     │  josephdougherty483/qai2     │
│  hub-snapshot/      │     └──────────────────────────────┘
│                     │     ┌──────────────────────────────┐
│  Compare panel      │────▶│  OpenAI / Gemini (optional)  │
│  SCORE · Modelife   │     └──────────────────────────────┘
│                     │     ┌──────────────────────────────┐
│  Relay + shards     │────▶│  Puter workers (relay, kv)   │
└─────────────────────┘     └──────────────────────────────┘

┌─────────────────────┐
│  NexusApp (Android) │  on-device analog + optional Gemini
│  app/  Compose      │  AI Studio launch path today
└─────────────────────┘
```

The Android client is a companion. It does not sit on the hub’s request path to Modal.

| Layer | Role | Default in this repo |
|-------|------|----------------------|
| Hub UI | Chat, SCORE gate, Modelife, compare, settings | Live: the two Vercel URLs in [HUB.md](HUB.md). Snapshot: `docs/hub-snapshot/` (`index.html`, `app.js`, `kernel.js`, `prompts.js`, `config.json`, `knowledge.json`, `corpus.json`, `nexus-embed.js`, `vercel.json`) |
| QAI2 | Foundation chat for the **hub** | `https://mastercyril--qai-service-ollamamultiserver-serve.modal.run` · model `josephdougherty483/qai2` |
| Puter | Hub fallback + Argon skills + TTS | model `gpt-4o-mini` (Argon model in config: `gemini-2.5-flash`) |
| Relay | Cross-client feed | `https://nexus-relay.puter.work` channel `global` |
| OpenAI | Compare / benchmark | key in hub Settings or `OPENAI_API_KEY` for the CLI |
| Gemini | Optional compare (hub) and optional enrichment (Android) | hub: Settings. Android: `GEMINI_API_KEY` in `.env` |
| Android | Companion app | `app/` · AI Studio template → this repo |

Puter **workers** (`dist/workers/` in the hub project) are not in the snapshot. The hub’s deploy prep skips `workers/`. Relay and shard worker URLs remain in `config.json` as remote endpoints.

## API shapes (QAI2 / Modal)

Primary (hub + harness):

```http
POST {base}/api/chat
{"model":"josephdougherty483/qai2","stream":false,"messages":[...]}
```

Also try OpenAI-compatible (some Ollama Multiserver builds expose it):

```http
POST {base}/v1/chat/completions
{"model":"josephdougherty483/qai2","messages":[...]}
```

Cold starts on Modal can take tens of seconds. Probes may time out once, then succeed. The harness uses a 60s timeout on the chat paths and 15s on `/api/tags` and `/`.

## SCORE + Modelife

Two different gates. Do not treat them as the same number.

**Hub** (`docs/hub-snapshot/kernel.js`): answers are scored before release. **PASS** ≥ 0.72, **HOLD** from 0.50 up to that line (retry Deep), **FAIL** below 0.50 (retry once, then show with a warning). Modelife clocks tick vitals in the header bar. Local QSAM / Cyril engines in that file are **analogs**, not live IBM jobs. The kernel labels itself as a local analog.

**Android** (`app/src/main/java/com/example/foundation/SRouteKernel.kt`): R18 release gate. **PASS** ≥ 0.85, **ESCORT** ≥ 0.78, otherwise **CALIBRATE**. `ModelifeGovernor` ticks a local heartbeat (cell phases G1 / S / G2 / M / Q) for the Compose UI. `ChamberProprietaryStack` emits QSAM text with `SCORE_GATE_THRESHOLD 0.85`, matching the on-device PASS line, not the hub’s 0.72 line.

## Android modules

All Kotlin sources stay under `app/src/main/java/com/example/`.

| Package | Types | Role |
|---------|-------|------|
| `foundation` | `ChamberFoundationAI`, `SRouteKernel` | Local reply synthesis, entity routing (NEXUS, ORACLE, GENESIS, CODEX, XOALPHA, OPUS), optional Gemini HTTP call |
| `mcp` | `McpEngine`, `McpModels` | Local MCP tool dispatch. Default server link string in the skills screen: `https://mcp.13thchamberllc.com/v1/sse` |
| `memory` | `AppDatabase`, `UserMemoryRepository` | Room database `quantum_nexus_memory.db` |
| `modelife` | `ModelifeGovernor`, `CyrilLinkManager` | On-device clocks and TTS |
| `quantum` | `QuantumSimulator`, `Transpiler`, `QuantumHardwareBridge`, `QTokenEngine`, `DomainEngines`, `ChamberProprietaryStack` | 4-qubit simulator default, OpenQASM-style transpile, hardware bridge with analog fallback |
| `ui` | `MainActivity`, `Navigation`, screens, Compose theme | Eight destinations listed in the root README |
| `evolution` | `EvolutionEngine` | Ingested artifacts and training progress for the skills screen |

`public/` is the AI Studio asset export. It is not loaded by the hub snapshot.

## Compare harness

- UI: Compare providers panel in the hub (`docs/hub-snapshot/index.html`, logic in `app.js`).
- CLI, from the **NexusApp repo root**: `node scripts/compare.mjs "your prompt"`.
- Writes `reports/` (gitignored). The script’s `reports/` directory is the parent of `scripts/`, which is this repo root. It is not a Gradle source set and is not referenced from `settings.gradle.kts`.

## Related

- Hub write-up for this repo: [HUB.md](HUB.md)
- Android: https://github.com/Mastercyril/NexusApp (private)
- Live hub: https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/
- Twin deploy: https://nexus-hub-three-ruby.vercel.app/
- QAI2 on Ollama: https://ollama.com/josephdougherty483/qai2
- Modal endpoint: `docs/hub-snapshot/config.json` → `providers.qai2`
- Hub config also records a platform repo name at `links.github_hub` (`https://github.com/Mastercyril/nexus-platform`). The running hub is the Vercel pair above; this repo vendors the static snapshot only.
