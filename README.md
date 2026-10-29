# NexusApp

Android client for **Nexus · 13th Chamber** (Kotlin). Sourced from Google AI Studio’s repository template.

> Honest status: mobile launch today is still **Google AI Studio**. The production web hub and QAI2 foundation model already run independently (Vercel + Modal).

## Live stack

| Piece | URL / value |
|-------|-------------|
| Hub (production) | https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/ |
| Hub (twin) | https://nexus-hub-three-ruby.vercel.app/ |
| QAI2 (Modal / Ollama) | `https://mastercyril--qai-service-ollamamultiserver-serve.modal.run` |
| Model | `josephdougherty483/qai2` |
| Relay | https://nexus-relay.puter.work · channel `global` |
| Site | https://www.13thchamberllc.com |

QAI2 is hosted on **rented Modal GPUs**, not an owned on-prem datacenter.

## Repo layout

- `app/` — Android application (Kotlin)
- `public/` — static / web assets from the AI Studio export
- `gradle/`, `build.gradle.kts`, `settings.gradle.kts` — Android build
- `metadata.json` — AI Studio project metadata
- `docs/` — architecture, hub notes, compare harness
- `.env.example` — env template only (never commit real keys)

## Local

1. Open the project in Android Studio or Cursor.
2. Copy `.env.example` → local secrets as needed; keep secrets out of git.
3. Build/run the Android target.

## Docs

- [Architecture](docs/ARCHITECTURE.md) — hub + QAI2 + Puter relay
- [Hub](docs/HUB.md) — web orchestration UI and compare panel
- Provider compare CLI: `docs/scripts/compare.mjs`

## Owner

13th Chamber LLC · Mastercyril
