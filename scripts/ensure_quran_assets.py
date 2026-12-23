#!/usr/bin/env python3
"""
Verifies (and restores from official public sources if missing after text-only workspace sync)
the 4 bundled offline Quran corpora in app/src/main/assets/:
  1. quran_hafs.json.gz          (Tanzil / Al-Quran Cloud quran-uthmani, 114 surahs / 6236 ayahs)
  2. quran_warsh.json.gz         (King Fahd Complex via fawazahmed0/quran-api, 114 surahs / 6236 ayahs)
  3. quran_fr_hamidullah.json.gz (Muhammad Hamidullah via Al-Quran Cloud, 6236 ayahs)
  4. quran_en_sahih.json.gz      (Saheeh International via Al-Quran Cloud, 6236 ayahs)

Always validates GZIP integrity, JSON structure, all 114 surah counts, 6236 ayahs, and non-empty text.
Exits non-zero if any corpus is missing, corrupt, or incomplete.
"""

from __future__ import annotations

import gzip
import hashlib
import json
import os
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

ASSETS_DIR = Path(
    os.environ.get("BISMILLAH_ASSETS_DIR")
    or (Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets")
)

FAWAZ_QURAN_API_COMMIT = "93e6f64925ae76273520d636fcaaf061129f2316"

EXPECTED_SURAH_COUNTS = [
    7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
    112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53,
    89, 59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12,
    12, 30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26,
    30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6,
]
TOTAL_SURAHS = 114
TOTAL_AYAHS = 6236


def fetch_json_with_retry(urls: list[str], label: str) -> dict:
    last_err: Exception | None = None
    for url in urls:
        for attempt in range(1, 5):
            try:
                req = urllib.request.Request(
                    url,
                    headers={"User-Agent": "Bismillah-Quran-Verifier/1.0"},
                )
                with urllib.request.urlopen(req, timeout=45) as resp:
                    if resp.status != 200:
                        raise RuntimeError(f"HTTP {resp.status} for {url}")
                    raw = resp.read().decode("utf-8")
                return json.loads(raw)
            except Exception as exc:  # noqa: BLE001
                last_err = exc
                print(f"[warn] {label} attempt {attempt}/4 failed ({url}): {exc}", file=sys.stderr)
                time.sleep(min(attempt * 2, 6))
    raise RuntimeError(f"Unable to fetch {label} from any authorized source: {last_err}")


def write_gzip_json(dest: Path, payload: dict) -> None:
    dest.parent.mkdir(parents=True, exist_ok=True)
    tmp = dest.with_suffix(dest.suffix + ".tmp")
    raw_bytes = json.dumps(payload, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    with open(tmp, "wb") as raw_file:
        with gzip.GzipFile(filename="", mode="wb", fileobj=raw_file, mtime=0) as gz:
            gz.write(raw_bytes)
    os.replace(tmp, dest)


def restore_hafs(dest: Path) -> None:
    doc = fetch_json_with_retry(
        ["https://api.alquran.cloud/v1/quran/quran-uthmani"],
        "Hafs (quran-uthmani)",
    )
    surahs = doc["data"]["surahs"]
    rows = []
    for s in surahs:
        sn = int(s["number"])
        for a in s["ayahs"]:
            an = int(a["numberInSurah"])
            gn = int(a["number"])
            juz = int(a["juz"])
            hizb = (int(a["hizbQuarter"]) + 3) // 4
            page = int(a["page"])
            sajda = 1 if a.get("sajda") else 0
            text = str(a["text"])
            rows.append([sn, an, gn, juz, hizb, page, sajda, text])
    payload = {
        "riwaya": "hafs",
        "nameAr": "حفص عن عاصم",
        "nameLatin": "Hafs 'an 'Asim",
        "source": "Al-Quran Cloud / Tanzil Project (quran-uthmani, King Fahd Complex Madani pagination)",
        "edition": "quran-uthmani",
        "license": "CC BY 3.0 — Tanzil Project (https://tanzil.net), verbatim copying only with attribution",
        "totalSurahs": TOTAL_SURAHS,
        "totalAyahs": TOTAL_AYAHS,
        "ayahs": rows,
    }
    write_gzip_json(dest, payload)


def restore_warsh(dest: Path) -> None:
    doc = fetch_json_with_retry(
        [
            f"https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@{FAWAZ_QURAN_API_COMMIT}/editions/ara-quranwarsh.json",
            f"https://raw.githubusercontent.com/fawazahmed0/quran-api/{FAWAZ_QURAN_API_COMMIT}/editions/ara-quranwarsh.json",
        ],
        "Warsh (ara-quranwarsh)",
    )
    quran = doc["quran"]
    rows = [
        [int(item["chapter"]), int(item["verse"]), idx + 1, str(item["text"])]
        for idx, item in enumerate(quran)
    ]
    payload = {
        "riwaya": "warsh",
        "nameAr": "ورش عن نافع",
        "nameLatin": "Warsh 'an Nafi'",
        "source": f"King Fahd Complex via fawazahmed0/quran-api@{FAWAZ_QURAN_API_COMMIT}",
        "edition": "ara-quranwarsh",
        "license": "Repo: Unlicense; upstream text: King Fahd Glorious Quran Printing Complex (no official Warsh Mushaf page numbers included)",
        "totalSurahs": TOTAL_SURAHS,
        "totalAyahs": TOTAL_AYAHS,
        "ayahs": rows,
    }
    write_gzip_json(dest, payload)


def restore_translation(dest: Path, edition: str, source: str, license_note: str) -> None:
    doc = fetch_json_with_retry(
        [f"https://api.alquran.cloud/v1/quran/{edition}"],
        f"Translation ({edition})",
    )
    texts = [str(a["text"]) for s in doc["data"]["surahs"] for a in s["ayahs"]]
    payload = {
        "edition": edition,
        "source": source,
        "license": license_note,
        "texts": texts,
    }
    write_gzip_json(dest, payload)


def validate_gzip_json(path: Path) -> dict:
    if not path.is_file() or path.stat().st_size == 0:
        raise AssertionError(f"Missing or empty asset: {path}")
    with open(path, "rb") as raw:
        magic = raw.read(2)
        if magic != b"\x1f\x8b":
            raise AssertionError(f"Invalid GZIP header in {path}: {magic!r}")
    with gzip.open(path, "rt", encoding="utf-8") as gz:
        return json.load(gz)


PINNED_GZIP_SHA256: dict[str, str] = {
    "quran_hafs.json.gz": "f9f30ad7da8b74adccc99b5a28b942880749110faa3aaf3cb30ad6aec1da4132",
    "quran_warsh.json.gz": "873b423e40c1a52b2ef258a27e1e5b563350b51904fb32aff97e518290fff095",
    "quran_fr_hamidullah.json.gz": "eb4c9b356d98203ed2748dbf211a6498cfad7031579c676335b93e1f3f578e6e",
    "quran_en_sahih.json.gz": "60ea398a4099d63975f2e85363ac622672e4a2c528f15b53b05cc9d5271047bc",
}


def validate_riwaya_rows(path: Path, text_index: int, name: str) -> None:
    data = validate_gzip_json(path)
    ayahs = data.get("ayahs")
    if not isinstance(ayahs, list) or len(ayahs) != TOTAL_AYAHS:
        raise AssertionError(f"{name}: expected {TOTAL_AYAHS} ayahs, got {len(ayahs) if isinstance(ayahs, list) else type(ayahs)}")
    seen = set()
    counts: dict[int, int] = {}
    for idx, row in enumerate(ayahs):
        sn = int(row[0])
        an = int(row[1])
        gn = int(row[2])
        txt = str(row[text_index])
        if gn != idx + 1:
            raise AssertionError(f"{name}: invalid global ayah number at {idx}: {gn}")
        if not txt.strip():
            raise AssertionError(f"{name}: blank ayah text at {sn}:{an}")
        key = (sn, an)
        if key in seen:
            raise AssertionError(f"{name}: duplicate key {key}")
        seen.add(key)
        counts[sn] = counts.get(sn, 0) + 1
    if len(counts) != TOTAL_SURAHS:
        raise AssertionError(f"{name}: expected {TOTAL_SURAHS} surahs, got {len(counts)}")
    for s in range(1, TOTAL_SURAHS + 1):
        exp = EXPECTED_SURAH_COUNTS[s - 1]
        act = counts.get(s, 0)
        if act != exp:
            raise AssertionError(f"{name}: surah {s} count mismatch: {act} != {exp}")
    sha = hashlib.sha256(path.read_bytes()).hexdigest()
    pinned = PINNED_GZIP_SHA256.get(name)
    if pinned and sha != pinned:
        raise AssertionError(f"{name}: SHA-256 mismatch! expected {pinned}, got {sha}")
    print(f"[ok] {path.name}: {path.stat().st_size} bytes, 114 surahs, 6236 ayahs, sha256={sha}")


def validate_translation_texts(path: Path, name: str) -> None:
    data = validate_gzip_json(path)
    texts = data.get("texts")
    if not isinstance(texts, list) or len(texts) != TOTAL_AYAHS:
        raise AssertionError(f"{name}: expected {TOTAL_AYAHS} texts, got {len(texts) if isinstance(texts, list) else type(texts)}")
    for idx, txt in enumerate(texts):
        if not isinstance(txt, str) or not txt.strip():
            raise AssertionError(f"{name}: blank translation at index {idx}")
    sha = hashlib.sha256(path.read_bytes()).hexdigest()
    pinned = PINNED_GZIP_SHA256.get(name)
    if pinned and sha != pinned:
        raise AssertionError(f"{name}: SHA-256 mismatch! expected {pinned}, got {sha}")
    print(f"[ok] {path.name}: {path.stat().st_size} bytes, 6236 texts, sha256={sha}")


def main() -> int:
    assert len(EXPECTED_SURAH_COUNTS) == TOTAL_SURAHS and sum(EXPECTED_SURAH_COUNTS) == TOTAL_AYAHS
    ASSETS_DIR.mkdir(parents=True, exist_ok=True)

    targets = [
        (ASSETS_DIR / "quran_hafs.json.gz", restore_hafs),
        (ASSETS_DIR / "quran_warsh.json.gz", restore_warsh),
        (
            ASSETS_DIR / "quran_fr_hamidullah.json.gz",
            lambda p: restore_translation(
                p,
                "fr.hamidullah",
                "Al-Quran Cloud (Dr. Muhammad Hamidullah)",
                "Distinct editorial rights (1959 Leturmy / revised King Fahd Complex editions); personal/educational attribution only, no unrestricted commercial redistribution",
            ),
        ),
        (
            ASSETS_DIR / "quran_en_sahih.json.gz",
            lambda p: restore_translation(
                p,
                "en.sahih",
                "Al-Quran Cloud (Saheeh International)",
                "Dar Abul-Qasim (1997): verbatim copying only with attribution and publisher notification per printed terms; no unrestricted redistribution claimed",
            ),
        ),
    ]

    for path, restorer in targets:
        if not path.is_file() or path.stat().st_size == 0:
            print(f"[fetch] {path.name} absent from checkout; restoring from authorized upstream source...")
            restorer(path)

    validate_riwaya_rows(ASSETS_DIR / "quran_hafs.json.gz", 7, "quran_hafs.json.gz")
    validate_riwaya_rows(ASSETS_DIR / "quran_warsh.json.gz", 3, "quran_warsh.json.gz")
    validate_translation_texts(ASSETS_DIR / "quran_fr_hamidullah.json.gz", "quran_fr_hamidullah.json.gz")
    validate_translation_texts(ASSETS_DIR / "quran_en_sahih.json.gz", "quran_en_sahih.json.gz")
    return 0


if __name__ == "__main__":
    sys.exit(main())
