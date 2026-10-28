#!/usr/bin/env python3
"""
QPR-2026-001 X Poster
Posts the factual 13th Chamber public disclosure to X (Twitter).

Setup:
  1. Create an X Developer App: https://developer.x.com
  2. Enable OAuth 1.0a Read and Write
  3. Copy API Key, API Secret, Access Token, Access Token Secret
  4. Put them in environment variables OR a local .env file (never commit secrets)

  export X_API_KEY="..."
  export X_API_SECRET="..."
  export X_ACCESS_TOKEN="..."
  export X_ACCESS_TOKEN_SECRET="..."

  pip install tweepy python-dotenv

  python post_qpr_disclosure.py
"""

from __future__ import annotations

import os
import sys
from pathlib import Path

try:
    import tweepy
except ImportError:
    print("Install: pip install tweepy python-dotenv")
    sys.exit(1)

try:
    from dotenv import load_dotenv
    load_dotenv()
except ImportError:
    pass

# --- Factual disclosure text (fits X long-form / thread) ---
THREAD = [
    """QPR-2026-001 | 13th Chamber LLC

QSAM encoding + IBM Quantum hardware (ibm_torino)

Job A (success)
d5087lkgk3fc73avo340 | 2025-12-15 | 1024 shots
RX=0.707 | counts: 000≈700, 101≈2
Bin ratio: 700/2 ≈ 348
(Definition: max bin / min nonzero bin. Not process fidelity.)""",

    """Job B (control)
d4vkqacgk3fc73av3bs0 | 2025-12-14 | COMPLETED
RX≈2.618 → concentration collapse

OpenQASM 3.0 for Job A published.
Non-claims: not supremacy, not clinical, not cryptanalysis of live systems.

Verification: re-download both IBM jobs or re-run the two circuits.

— Joseph C. Dougherty / 13th Chamber LLC
www.13thchamberinc.com""",
]


def get_client() -> tweepy.Client:
    key = os.environ.get("X_API_KEY")
    secret = os.environ.get("X_API_SECRET")
    token = os.environ.get("X_ACCESS_TOKEN")
    token_secret = os.environ.get("X_ACCESS_TOKEN_SECRET")
    missing = [n for n, v in [
        ("X_API_KEY", key), ("X_API_SECRET", secret),
        ("X_ACCESS_TOKEN", token), ("X_ACCESS_TOKEN_SECRET", token_secret)
    ] if not v]
    if missing:
        raise SystemExit(f"Missing env vars: {', '.join(missing)}")
    return tweepy.Client(
        consumer_key=key,
        consumer_secret=secret,
        access_token=token,
        access_token_secret=token_secret,
    )


def post_thread(client: tweepy.Client, posts: list[str]) -> None:
    previous_id = None
    for i, text in enumerate(posts, 1):
        kwargs = {"text": text}
        if previous_id is not None:
            kwargs["in_reply_to_tweet_id"] = previous_id
        resp = client.create_tweet(**kwargs)
        previous_id = resp.data["id"]
        print(f"Posted {i}/{len(posts)} → https://x.com/i/web/status/{previous_id}")


def main() -> None:
    dry = "--dry-run" in sys.argv
    if dry:
        print("DRY RUN — would post:")
        for i, t in enumerate(THREAD, 1):
            print(f"\n--- post {i} ({len(t)} chars) ---\n{t}")
        return
    client = get_client()
    post_thread(client, THREAD)
    print("Done.")


if __name__ == "__main__":
    main()
