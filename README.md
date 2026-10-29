# NexusApp

Android client for **Nexus · 13th Chamber** (Kotlin, Jetpack Compose). The Gradle project name and launcher label are **Quantum Nexus**. Package id: `com.aistudio.quantumnexus.qxchamber`. Namespace: `com.example`.

This tree is a **Google AI Studio** repository template. The launch path today is still **AI Studio**. This repo does not contain a Play Store listing or a shipped store build.

## Honest status

- **QAI2** (`josephdougherty483/qai2`) is the foundation model the **web hub** calls. It is served on **rented Modal GPUs** through an Ollama-compatible API. That is not an owned on-prem datacenter or colo cage.
- The hub’s WordPress “data center” is a **knowledge-shard metaphor** (memory / skills / research / code / logs). It is not physical infrastructure.
- On the phone, `ChamberFoundationAI` is an **on-device analog** (S-Route kernel, local MCP tools, Room memory, circuit lab, Modelife clocks). It does **not** call the Modal QAI2 URL. The file header in `app/src/main/java/com/example/foundation/ChamberFoundationAI.kt` states that local path explicitly. Optional cloud enrichment is Gemini, and only when `GEMINI_API_KEY` is set.
- `QuantumHardwareBridge` can call IBM Quantum (`https://api.quantum.cloud.ibm.com/v1`), and it lists Google Willow and CTRL-C endpoints. If those calls fail, the bridge falls back to a local analog. Local QSAM / Cyril / Modelife engines are analogs, not proof of a live hardware job.
- API keys are never committed. Copy `.env.example` to `.env` for local secrets only.

## Related

| Piece | Where |
|-------|--------|
| Live hub | https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/ |
| Twin deploy | https://nexus-hub-three-ruby.vercel.app/ |
| QAI2 (Modal / Ollama) | `https://mastercyril--qai-service-ollamamultiserver-serve.modal.run` · model `josephdougherty483/qai2` |
| QAI2 model card | https://ollama.com/josephdougherty483/qai2 |
| Relay | https://nexus-relay.puter.work · channel `global` |
| Static hub snapshot | [`docs/hub-snapshot/`](docs/hub-snapshot/) |
| Architecture | [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) |
| Hub notes | [`docs/HUB.md`](docs/HUB.md) |

## App surfaces

Navigation is in-app state (`AppDestination` in `app/src/main/java/com/example/ui/Navigation.kt`), not a separate router library. Wide layouts (≥ 700dp) use a navigation rail; narrower layouts use a bottom bar. Hardware back returns to Command.

| Destination | Screen | Role |
|-------------|--------|------|
| Command | `CommandCenterScreen` | Fleet / telemetry overview |
| QAI MCP | `McpChatScreen` | Chat against the local foundation model and MCP tools |
| Circuit | `CircuitLabScreen` | Gate list, Bloch sphere, state-vector bars |
| Memory | `UserMemoryScreen` | Room profiles and long-term memories (`quantum_nexus_memory.db`) |
| Cyril Link | `CyrilLinkScreen` | Voice / TTS link (`CyrilLinkManager`) |
| Bio & Mkts | `DomainsScreen` | Domain engines (molecular VQE and portfolio analogs) |
| Skills & MCP | `SkillAndEvolutionScreen` | Skills, evolution artifacts, MCP server links |
| Inspector | `McpInspectorScreen` | MCP message inspection |

On-device release gating is the R18 equation in `SRouteKernel`: **PASS** at ≥ 0.85, **ESCORT** at ≥ 0.78, otherwise **CALIBRATE**. That is separate from the hub SCORE gate (PASS ≥ 0.72) in `docs/hub-snapshot/kernel.js`.

## Repo layout

| Path | What |
|------|------|
| `app/` | Android application (`:app`). Compose UI, Room, OkHttp, Firebase AI / App Check on the classpath. Do not delete these sources to “clean up” docs. |
| `public/` | Static files from the AI Studio export (notes, PDFs, archives). Not the web hub. |
| `metadata.json` | AI Studio project metadata. Name: Quantum Nexus. Capability: `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API`. |
| `.env.example` | Placeholder names only: `GEMINI_API_KEY`, `IBM_QUANTUM_TOKEN`. |
| `docs/` | Architecture, hub linkage, and the static hub snapshot. |
| `scripts/compare.mjs` | Node harness that probes QAI2 on Modal and, if `OPENAI_API_KEY` is set, OpenAI. Not a Gradle module. |
| `gradle/`, `build.gradle.kts`, `settings.gradle.kts` | Android build. Root project name: `Quantum Nexus`. `minSdk` 24, `targetSdk` 36. |

`app/build.gradle.kts` wires the Secrets Gradle plugin: `.env` is the properties file, `.env.example` is the default. Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` from the environment (AI Studio template). Debug uses `debug.keystore`, which is gitignored.

## Local

Open the repo in Android Studio (or Cursor) and let Gradle sync. To supply keys without committing them:

```bash
cp .env.example .env
# edit .env locally — never commit it
```

The compare harness is optional and talks to the live Modal endpoint (cold starts can take tens of seconds):

```bash
node scripts/compare.mjs "Explain the SCORE gate briefly"
OPENAI_API_KEY=sk-... node scripts/compare.mjs "Hello from Nexus"
```

It writes `reports/` at the repo root. That directory is gitignored.

To read the vendored hub UI without deploying:

```bash
npx --yes serve docs/hub-snapshot -l 8080
```

That serves the static snapshot only. Production is the two Vercel URLs above.

## Secrets

- `.env` is gitignored. `.env.example` may stay; it holds placeholders, not real keys.
- Do not commit keystores (`*.jks`, `*.keystore`), `local.properties`, or `reports/` from the harness.
- Hub Settings store OpenAI / Gemini keys in browser `localStorage` only. The CLI harness reads `OPENAI_API_KEY` from the environment and does not write the key into the report (`keyPresent` is a boolean).
