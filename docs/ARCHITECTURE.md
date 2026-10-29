# Nexus Hub architecture

**Owner:** 13th Chamber LLC (Joseph / Mastercyril)

## Honest framing

- **QAI2** is the foundation model endpoint, served on **rented Modal GPUs** (Ollama-compatible). This is not an owned on-prem datacenter.
- The WordPress “data center” is a **knowledge shard metaphor** (37 pages grouped into memory / skills / research / code / logs), not physical colo.
- The Android app ([Mastercyril/NexusApp](https://github.com/Mastercyril/NexusApp)) still launches through **Google AI Studio** until a standalone store path exists.
- API keys for OpenAI / Gemini are never hardcoded. Browser: `localStorage.nexus`. CLI: env vars.

## Stack

```
┌─────────────────────┐     ┌──────────────────────────────┐
│  Nexus Hub (static) │────▶│  QAI2 on Modal (Ollama API)  │
│  Vercel / Puter     │     │  josephdougherty483/qai2     │
│  dist/              │     └──────────────────────────────┘
│                     │     ┌──────────────────────────────┐
│  Compare panel      │────▶│  OpenAI / Gemini (optional)  │
│  SCORE · Modelife   │     └──────────────────────────────┘
│                     │     ┌──────────────────────────────┐
│  Relay + shards     │────▶│  Puter workers (relay, kv)   │
└─────────────────────┘     └──────────────────────────────┘
```

In this Android repo the hub `dist/` tree is vendored at `docs/hub-snapshot/` (the same static export the hub project ships as `deploy-ready/`). There is no `dist/` directory here. Puter workers are not in that snapshot; relay and shard URLs stay in `docs/hub-snapshot/config.json`.

| Layer | Role | Default |
|-------|------|---------|
| Hub UI | Chat, SCORE gate, Modelife, compare, settings | `docs/hub-snapshot/` (hub `dist/`) plus the live Vercel deploys below |
| QAI2 | Foundation chat | `https://mastercyril--qai-service-ollamamultiserver-serve.modal.run` · model `josephdougherty483/qai2` |
| Puter | Fallback + Argon skills + TTS | model `gpt-4o-mini` |
| Relay | Cross-client feed | `https://nexus-relay.puter.work` channel `global` |
| OpenAI | Compare / sell-side benchmark | key in Settings |
| Gemini | Optional compare | key in Settings |
| Android | Companion app | AI Studio → NexusApp repo (`app/`) |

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

Cold starts on Modal can take tens of seconds — probes may time out once, then succeed.

## SCORE + Modelife

See `docs/hub-snapshot/kernel.js` (hub path `dist/kernel.js`): answers are scored before release (PASS ≥ 0.72, HOLD retry Deep, FAIL warn). Modelife clocks tick vitals in the header bar. Local QSAM / Cyril engines are **analogs**, not live IBM jobs.

The on-device companion uses a different gate in `app/src/main/java/com/example/foundation/SRouteKernel.kt`: R18 **PASS** ≥ 0.85, **ESCORT** ≥ 0.78, otherwise **CALIBRATE**. `ChamberFoundationAI` runs locally and does not call the Modal URL.

## Compare harness

- UI: Compare providers panel in the hub.
- CLI from this repo root: `node docs/scripts/compare.mjs "your prompt"` → writes `reports/` (gitignored). The hub project invokes the same harness as `node scripts/compare.mjs`.

## Related repos / deploys

- Hub static export in this repo: `docs/hub-snapshot/`. The hub project’s own tree is `nexus-hub` (`dist/` / `deploy-ready/`); this folder is the Android client, not that source tree.
- Platform / glass UI: `Mastercyril/nexus-platform` (Vercel `nexusxo`)
- Unfinished Quantum Nexus: Vercel project `quantumnexus`
- Android: `Mastercyril/NexusApp`

## Live deployments

- Production: https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/
- Twin: https://nexus-hub-three-ruby.vercel.app/
