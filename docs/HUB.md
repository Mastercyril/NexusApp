# Nexus · 13th Chamber hub

The **orchestration hub** is a static site. It routes chat to **QAI2** on rented Modal GPUs, falls back to Puter, runs a SCORE / Modelife kernel, lists WordPress pages as knowledge shards, and compares providers (QAI2 vs OpenAI vs optional Gemini).

This Android repo does not build that site. It links the live deploys and keeps a small static copy so the client and the hub can be read side by side.

> Honest: QAI2 is hosted on **Modal**, not an owned on-prem datacenter. The “data center” panel lists knowledge shards. Android still launches via Google AI Studio ([NexusApp](https://github.com/Mastercyril/NexusApp)). The phone app’s foundation model is the local `ChamberFoundationAI`, not this hub’s Modal call. See [ARCHITECTURE.md](ARCHITECTURE.md).

## Production

| Deploy | URL |
|--------|-----|
| Quantum Nexus project | https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/ |
| Twin hub deploy | https://nexus-hub-three-ruby.vercel.app/ |

Both are the same kind of static hub (clean URLs, no server runtime). `docs/hub-snapshot/vercel.json` sets `cleanUrls` and baseline security headers (`X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`).

## Defaults

Open Settings on either production URL. The snapshot ships the same defaults (`docs/hub-snapshot/config.json` and the Settings inputs in `index.html`):

| Setting | Default |
|---------|---------|
| QAI2 base | `https://mastercyril--qai-service-ollamamultiserver-serve.modal.run` |
| Model | `josephdougherty483/qai2` |
| QAI2 paths | `POST /api/chat` (Ollama) and `POST /v1/chat/completions` |
| Puter fallback | `gpt-4o-mini` |
| Argon model (config) | `gemini-2.5-flash` |
| Puter site | `https://nexus-13thchamber.puter.site` |
| Relay | `https://nexus-relay.puter.work` · channel `global` |
| OpenAI compare model | `gpt-4o-mini` |
| Gemini compare model | `gemini-2.0-flash` |
| Data nodes | `https://13thchamber.wordpress.com`, `https://13thchamberllc.com` |

Paste OpenAI / Gemini keys in Settings for the compare panel. The hub stores them in `localStorage` only (`localStorage.nexus` / the key fields). Nothing in `docs/hub-snapshot/` contains a live API key.

Modal cold starts can take tens of seconds. The status chip for QAI2 can fail a probe once and succeed on the next.

## What you can do on the hub

- Chat route: QAI2, then Puter fallback. Local QSAM / Codex and Cyril paths in `kernel.js` are analogs. Deep mode chains Argon-style steps: delegate → research → reason → code → compress (`config.json` → `deep.chain`).
- SCORE gate and Modelife vitals (`kernel.js`). PASS ≥ 0.72, HOLD ≥ 0.50, else FAIL. Header bar shows the vitals line.
- Knowledge retrieval over WordPress shards (memory, skills, research, code, logs) with matching Puter worker URLs in config. Those workers are **not** files in this snapshot.
- Relay sync and status chips (QAI2 / OpenAI / Gemini / Relay).
- File upload and voice in/out (Puter script tag in `index.html`).
- Compare providers: one prompt, latency plus side-by-side answers.

## Snapshot in this repo

`docs/hub-snapshot/` is the unpacked `deploy-ready` static export (~100 KB of text). It is a reference copy, not a second Android app, and Gradle does not compile it.

| File | Role |
|------|------|
| `index.html` | Layout: log, composer, compare panel, settings, shard list, kernel bus, relay feed |
| `app.js` | Hub behavior |
| `kernel.js` | SCORE gate, Modelife clocks, analog QSAM |
| `prompts.js` | Prompt text |
| `config.json` | Providers, shards, honesty block |
| `knowledge.json`, `corpus.json` | Retrieval corpus |
| `nexus-embed.js` | Embed helper |
| `vercel.json` | Static headers / clean URLs |

Serve the snapshot locally if you want to click through it without touching production:

```bash
npx --yes serve docs/hub-snapshot -l 8080
```

The hub project’s own scripts (`npm start` on `deploy-ready/`, `npm run serve:dist`, `npm run prepare:deploy`) belong to that project, not to this Android Gradle build. They are not wired here on purpose.

## Compare harness (CLI)

From the NexusApp repo root:

```bash
node docs/scripts/compare.mjs "Explain SCORE gate briefly"
OPENAI_API_KEY=sk-... node docs/scripts/compare.mjs "Hello from Nexus"
```

Environment:

| Variable | Default |
|----------|---------|
| `QAI2_BASE` | Modal URL above |
| `QAI2_MODEL` | `josephdougherty483/qai2` |
| `OPENAI_API_KEY` | unset → OpenAI row is skipped |
| `OPENAI_MODEL` | `gpt-4o-mini` |

The script probes `/api/tags`, `/api/chat`, `/v1/chat/completions`, and `/`, then writes `reports/compare-<timestamp>.json` and `.md`. `reports/` is gitignored. The JSON records whether an OpenAI key was present, not the key itself.

`docs/scripts/compare.mjs` is plain Node (ESM, no npm dependency). It is outside `settings.gradle.kts`. Reports are written to the repo-root `reports/` directory.

## Related

- Architecture: [ARCHITECTURE.md](ARCHITECTURE.md)
- Android README: [../README.md](../README.md)
- Android repo: https://github.com/Mastercyril/NexusApp
- QAI2 on Ollama: https://ollama.com/josephdougherty483/qai2
- Modal endpoint: `docs/hub-snapshot/config.json` → `providers.qai2`
