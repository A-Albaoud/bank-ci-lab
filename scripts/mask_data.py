#!/usr/bin/env python3
"""Objective 5: mask personal data before it is used as test data.

Reads   test-data/customers_original.csv        (before masking; invented people)
Writes  app/src/main/resources/customers_masked.csv   (after masking; the only file the app loads)
        docs/masking-before-after.md            (side-by-side evidence)
Exits with an error if any original value survives in the masked file.
"""
import csv
import hashlib
import hmac
import os
import secrets
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BEFORE = ROOT / "test-data/customers_original.csv"
AFTER = ROOT / "app/src/main/resources/customers_masked.csv"
EVIDENCE = ROOT / "docs/masking-before-after.md"

# Set MASKING_KEY to get the same masked values every run. Without it, a random key is
# used and thrown away, so nobody can recompute the tokens afterwards.
KEY = (os.environ.get("MASKING_KEY") or secrets.token_hex(32)).encode()

TECHNIQUES = {
    "full_name": "Substitution with a keyed token",
    "national_id": "Partial masking: keep first digit and last 2",
    "mobile": "Partial masking: keep +9665 and last 2",
    "email": "Substitution with a keyed token on a reserved test domain",
    "iban": "Partial masking: keep SA and last 4",
}


def token(value: str) -> str:
    """Keyed one-way hash (HMAC-SHA256), shortened."""
    return hmac.new(KEY, value.encode(), hashlib.sha256).hexdigest()[:8]


def keep_ends(value: str, start: int, end: int) -> str:
    return value[:start] + "*" * (len(value) - start - end) + value[-end:]


def mask(row: dict) -> dict:
    return {
        "username": row["username"],  # a test login, not personal data
        "full_name": f"Customer {token(row['full_name'])}",
        "national_id": keep_ends(row["national_id"], 1, 2),
        "mobile": keep_ends(row["mobile"], 5, 2),
        "email": f"user_{token(row['email'])}@example.com",
        "iban": keep_ends(row["iban"], 2, 4),
    }


def main() -> None:
    with BEFORE.open(newline="", encoding="utf-8") as f:
        originals = list(csv.DictReader(f))
    masked = [mask(row) for row in originals]

    with AFTER.open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=masked[0].keys(), lineterminator="\n")
        writer.writeheader()
        writer.writerows(masked)

    lines = ["# Masking evidence: before and after", "",
             "The \"before\" people are invented for this lab. This file is written by `scripts/mask_data.py`.", ""]
    for before, after in zip(originals, masked):
        lines += [f"## {before['username']}", "", "| Field | Before | After | Technique |", "| --- | --- | --- | --- |"]
        lines += [f"| {field} | `{before[field]}` | `{after[field]}` | {how} |" for field, how in TECHNIQUES.items()]
        lines.append("")
    EVIDENCE.write_text("\n".join(lines), encoding="utf-8")

    # Safety check: no original value may appear in the masked file.
    masked_text = AFTER.read_text(encoding="utf-8")
    leaks = [f"{r['username']}.{field}" for r in originals for field in TECHNIQUES if r[field] in masked_text]
    if leaks:
        sys.exit("MASKING FAILED, original values found: " + ", ".join(leaks))
    print(f"Masked {len(masked)} customers x {len(TECHNIQUES)} fields. No original values left.")


if __name__ == "__main__":
    main()
