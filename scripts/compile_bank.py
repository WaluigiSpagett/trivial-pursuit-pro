#!/usr/bin/env python3
"""
Merge, audit, deduplicate, punchy-answer verify, enforce exact 80/20 Lit/Art ratio,
and compile all v2 calibrated question shards into:
  1) /home/will/Coding/trivial-pursuit-android/app/src/main/assets/questions.json
  2) /home/will/Coding/trivial-pursuit-updated/questions-bundle.js
"""

import difflib
import json
import pathlib
import re
import sys
from collections import Counter, defaultdict

ANDROID_ROOT = pathlib.Path("/home/will/Coding/trivial-pursuit-android")
SHARDS_DIR = ANDROID_ROOT / "question-shards"
V2_DIR = ANDROID_ROOT / "question-shards-v2"
ANDROID_ASSET = ANDROID_ROOT / "app/src/main/assets/questions.json"
WEB_BUNDLE = pathlib.Path("/home/will/Coding/trivial-pursuit-updated/questions-bundle.js")

CATEGORIES = ["geography", "entertainment", "history", "arts", "science", "sports"]
REQUIRED_FIELDS = {"id", "category", "question", "answer", "detail", "source", "difficulty", "era"}
VALID_DIFFICULTIES = {"tough", "fiendish"}
VALID_ERAS = {"classic", "modern"}
STOPWORDS = {
    "the", "a", "an", "of", "in", "on", "to", "for", "and", "or", "is", "was", "were",
    "what", "which", "who", "whose", "where", "when", "how", "many", "name", "named",
    "known", "as", "by", "from", "with", "that", "this", "its", "their", "his", "her",
    "are", "be", "been", "has", "have", "had", "did", "does", "at", "into", "between",
    "first", "only", "world", "famous", "country", "city", "film", "movie", "book",
}


def normalize_text(s: str) -> str:
    return re.sub(r"[^a-z0-9]+", " ", s.lower()).strip()


def clean_punchy_answer(ans: str, detail: str) -> tuple[str, str]:
    ans = " ".join(ans.split()).strip().rstrip(".")
    detail = " ".join(detail.split()).strip()

    m = re.match(r"^(.+?)\s*\(([^()]{24,})\)\s*$", ans)
    if m:
        core = m.group(1).strip()
        extra = m.group(2).strip()
        if len(core) >= 2:
            ans = core
            if extra.lower() not in detail.lower():
                detail = f"{detail} ({extra})" if detail else extra

    m2 = re.match(r"^(.+?)\s+[—–-]\s+(.{22,})$", ans)
    if m2:
        core = m2.group(1).strip()
        extra = m2.group(2).strip()
        if len(core) >= 2:
            ans = core
            if extra.lower() not in detail.lower():
                detail = f"{extra}. {detail}" if detail else extra

    return ans, detail


def key_tokens(q: str) -> set[str]:
    return {w for w in normalize_text(q).split() if len(w) > 2 and w not in STOPWORDS}


def main() -> int:
    shard_files = [f for f in sorted(SHARDS_DIR.glob("*.json")) if f.stem != "art_music_myth"] + sorted(V2_DIR.glob("*.json"))
    if not shard_files:
        print(f"ERROR: No shard files found in {SHARDS_DIR}")
        return 1

    raw_items = []
    for path in shard_files:
        try:
            items = json.loads(path.read_text(encoding="utf-8"))
        except json.JSONDecodeError as exc:
            print(f"ERROR: Invalid JSON in {path.name}: {exc}")
            return 1
        if not isinstance(items, list):
            print(f"ERROR: {path.name} is not a JSON list")
            return 1
        for item in items:
            item["_shard"] = path.name
            if item.get("category") == "arts" and not item.get("subtopic"):
                item["subtopic"] = "art" if "visual" in path.name else "literature"
            raw_items.append(item)

    print(f"Loaded {len(raw_items)} raw items from {len(shard_files)} v2 shards.")

    kept = []
    seen_q_norm = set()
    by_cat_ans = defaultdict(list)
    dropped_reasons = Counter()

    for item in raw_items:
        missing = REQUIRED_FIELDS - set(item.keys())
        if missing:
            dropped_reasons["missing_fields"] += 1
            continue

        cat = str(item["category"]).strip().lower()
        if cat not in CATEGORIES:
            dropped_reasons["bad_category"] += 1
            continue

        question = " ".join(str(item["question"]).split()).strip()
        answer, detail = clean_punchy_answer(str(item["answer"]), str(item["detail"]))
        source = " ".join(str(item["source"]).split()).strip()
        difficulty = str(item["difficulty"]).strip().lower()
        era = str(item["era"]).strip().lower()
        subtopic = item.get("subtopic")
        if subtopic is not None:
            subtopic = str(subtopic).strip().lower()

        if difficulty not in VALID_DIFFICULTIES:
            difficulty = "tough"
        if era not in VALID_ERAS:
            era = "classic"

        if not question or not answer or not detail or not source:
            dropped_reasons["empty_field"] += 1
            continue

        q_norm = normalize_text(question)
        if q_norm in seen_q_norm:
            dropped_reasons["exact_dup_question"] += 1
            continue

        a_norm = normalize_text(answer)
        q_toks = key_tokens(question)
        is_near_dup = False
        for prev_toks, prev_q_norm in by_cat_ans[(cat, a_norm)]:
            if len(q_toks & prev_toks) >= 3:
                is_near_dup = True
                break
            if difflib.SequenceMatcher(None, q_norm, prev_q_norm).ratio() >= 0.72:
                is_near_dup = True
                break

        if is_near_dup:
            dropped_reasons["near_dup_same_answer"] += 1
            continue

        if len(by_cat_ans[(cat, a_norm)]) >= 2:
            dropped_reasons["repeated_answer_cap"] += 1
            continue

        if len(answer.split()) > 8:
            dropped_reasons["overlong_non_punchy_answer"] += 1
            continue

        seen_q_norm.add(q_norm)
        by_cat_ans[(cat, a_norm)].append((q_toks, q_norm))

        entry = {
            "category": cat,
            "question": question,
            "answer": answer,
            "detail": detail,
            "source": source,
            "difficulty": difficulty,
            "era": era,
        }
        if subtopic:
            entry["subtopic"] = subtopic
        kept.append(entry)

    # Enforce exact 80% Literature / 20% Art ratio for 'arts'
    non_arts = [q for q in kept if q["category"] != "arts"]
    lit_items = [q for q in kept if q["category"] == "arts" and q.get("subtopic") == "literature"]
    art_items = [q for q in kept if q["category"] == "arts" and q.get("subtopic") == "art"]

    max_art = min(len(art_items), len(lit_items) // 4)
    target_lit = max_art * 4
    lit_balanced = lit_items[:target_lit]
    art_balanced = art_items[:max_art]
    arts_combined = lit_balanced + art_balanced
    all_kept = non_arts + arts_combined

    # Assign clean canonical IDs per category
    cat_counters = Counter()
    prefixes = {
        "geography": "geo",
        "entertainment": "ent",
        "history": "his",
        "arts": "art",
        "science": "sci",
        "sports": "spo",
    }
    final_items = []
    for item in all_kept:
        cat = item["category"]
        cat_counters[cat] += 1
        final_items.append({
            "id": f"{prefixes[cat]}-{cat_counters[cat]:04d}",
            **item,
        })

    ANDROID_ASSET.parent.mkdir(parents=True, exist_ok=True)
    ANDROID_ASSET.write_text(
        json.dumps(final_items, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )

    if WEB_BUNDLE.parent.exists():
        WEB_BUNDLE.write_text(
            "// Auto-generated by compile_bank.py\n"
            "window.TRIVIAL_QUESTIONS = "
            + json.dumps(final_items, ensure_ascii=False, separators=(",", ":"))
            + ";\n",
            encoding="utf-8",
        )

    print(f"\nCOMPILED {len(final_items)} CALIBRATED PUNCHY QUESTIONS -> {ANDROID_ASSET}")
    print(f"Asset size: {ANDROID_ASSET.stat().st_size / 1024:.1f} KB")
    print("\nCounts per category:")
    by_era = Counter((q["category"], q["era"]) for q in final_items)
    by_diff = Counter((q["category"], q["difficulty"]) for q in final_items)
    for cat in CATEGORIES:
        total = cat_counters[cat]
        mod = by_era[(cat, "modern")]
        cls = by_era[(cat, "classic")]
        fien = by_diff[(cat, "fiendish")]
        extra = ""
        if cat == "arts":
            pct_lit = (len(lit_balanced) / total * 100) if total else 0
            pct_art = (len(art_balanced) / total * 100) if total else 0
            extra = f" | {len(lit_balanced)} lit ({pct_lit:.1f}%) / {len(art_balanced)} art ({pct_art:.1f}%)"
        print(f"  - {cat:14s}: {total:4d} total ({mod:3d} modern / {cls:3d} classic | {fien:3d} fiendish{extra})")

    avg_words = sum(len(q["answer"].split()) for q in final_items) / max(1, len(final_items))
    max_words = max(len(q["answer"].split()) for q in final_items) if final_items else 0
    print(f"\nAnswer punchiness: avg {avg_words:.2f} words, max {max_words} words")
    if dropped_reasons:
        print(f"Filtered out during audit: {dict(dropped_reasons)}")

    return 0


if __name__ == "__main__":
    sys.exit(main())
