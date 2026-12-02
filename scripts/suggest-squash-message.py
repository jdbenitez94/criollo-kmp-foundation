#!/usr/bin/env python3
"""Propose a Conventional Commits squash title/body via Gemini (Google AI Studio).

Intended for GitHub Actions (suggest-squash-message.yml). Advisory only.
"""

from __future__ import annotations

import argparse
import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.request
from typing import Any

MARKER = "<!-- criollo-squash-suggest -->"
GEMINI_URL = (
    "https://generativelanguage.googleapis.com/v1beta/models/"
    "{model}:generateContent?key={key}"
)

SYSTEM_RULES = """You propose a GitHub squash-merge commit for a Kotlin Multiplatform library repo.
Output STRICT JSON with keys: "title" (string) and "body" (string). No markdown fences.

Rules for title:
- One Conventional Commits subject: type(optional-scope): imperative summary
- Allowed types: feat, fix, perf, refactor!, chore, docs, ci, test, build
- Choose type from API/runtime/product impact, not CI flake volume
- Prefer feat/fix for library API, crypto, or coverage toolkit changes
- Prefer chore for infra-only / CI-only with no release expected
- Keep under 100 characters; no trailing period

Rules for body:
- Start with ## Summary then 5–10 bullets of user/product impact
- End with ## Test plan and a short checklist
- Do not invent Release-As; you may mention it only as a suggestion in a note
- Do not invent features not supported by the commits/diff
"""


def run(cmd: list[str], cwd: str | None = None) -> str:
    result = subprocess.run(
        cmd,
        cwd=cwd,
        check=True,
        text=True,
        capture_output=True,
    )
    return result.stdout.strip()


def gh_json(args: list[str]) -> Any:
    out = run(["gh", *args])
    return json.loads(out) if out else None


def collect_context(base: str, head: str, pr_title: str, pr_body: str) -> str:
    log = run(["git", "log", "--oneline", f"{base}...{head}"])
    lines = log.splitlines()
    if len(lines) > 80:
        log = "\n".join(lines[:80] + [f"... ({len(lines) - 80} more commits truncated)"])
    try:
        diffstat = run(["git", "diff", "--stat", f"{base}...{head}"])
    except subprocess.CalledProcessError:
        diffstat = "(diffstat unavailable)"
    return (
        f"PR title:\n{pr_title}\n\n"
        f"PR body:\n{pr_body or '(empty)'}\n\n"
        f"Commits ({base}...{head}):\n{log or '(none)'}\n\n"
        f"Diffstat:\n{diffstat}\n"
    )


def call_gemini(api_key: str, model: str, prompt: str) -> dict[str, str]:
    url = GEMINI_URL.format(model=model, key=api_key)
    payload = {
        "systemInstruction": {"parts": [{"text": SYSTEM_RULES}]},
        "contents": [{"role": "user", "parts": [{"text": prompt}]}],
        "generationConfig": {
            "temperature": 0.2,
            "responseMimeType": "application/json",
        },
    }
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            data = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        body = exc.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"Gemini HTTP {exc.code}: {body}") from exc

    parts = (
        data.get("candidates", [{}])[0]
        .get("content", {})
        .get("parts", [])
    )
    text = "".join(p.get("text", "") for p in parts).strip()
    if not text:
        raise RuntimeError(f"Empty Gemini response: {json.dumps(data)[:500]}")
    parsed = json.loads(text)
    title = str(parsed.get("title", "")).strip()
    body = str(parsed.get("body", "")).strip()
    if not title or not body:
        raise RuntimeError(f"Missing title/body in model JSON: {text[:500]}")
    return {"title": title, "body": body}


def format_comment(title: str, body: str, rationale: str = "") -> str:
    return (
        f"{MARKER}\n"
        f"## Suggested squash message\n\n"
        f"**Proposed title**\n\n```\n{title}\n```\n\n"
        f"**Proposed body**\n\n```markdown\n{body}\n```\n\n"
        f"{rationale}"
        f"### Checklist\n"
        f"- [ ] Release impact matches Conventional type (`feat`/`fix` vs `chore`)\n"
        f"- [ ] Summary is product-focused (not CI retry noise)\n\n"
        f"Reply with **`/accept-squash-message`** to apply this title and body to the PR, "
        f"or edit the PR manually.\n"
    )


def find_sticky_comment(owner: str, repo: str, pr_number: int) -> int | None:
    # Stream one id per line via jq so --paginate never concatenates JSON arrays.
    result = subprocess.run(
        [
            "gh",
            "api",
            "--paginate",
            f"repos/{owner}/{repo}/issues/{pr_number}/comments",
            "--jq",
            f'.[] | select(.body | contains("{MARKER}")) | .id',
        ],
        check=True,
        text=True,
        capture_output=True,
    )
    for line in result.stdout.splitlines():
        line = line.strip()
        if line.isdigit():
            return int(line)
    return None


def api_json(method: str, path: str, payload: dict[str, Any]) -> Any:
    result = subprocess.run(
        ["gh", "api", "-X", method, path, "--input", "-"],
        input=json.dumps(payload),
        check=True,
        text=True,
        capture_output=True,
    )
    return json.loads(result.stdout) if result.stdout.strip() else None


def upsert_comment(owner: str, repo: str, pr_number: int, body: str) -> None:
    existing = find_sticky_comment(owner, repo, pr_number)
    if existing is not None:
        api_json(
            "PATCH",
            f"repos/{owner}/{repo}/issues/comments/{existing}",
            {"body": body},
        )
        return
    api_json(
        "POST",
        f"repos/{owner}/{repo}/issues/{pr_number}/comments",
        {"body": body},
    )


def parse_proposal_from_comment(body: str) -> tuple[str, str] | None:
    title_m = re.search(r"\*\*Proposed title\*\*\s*```(?:\w*)\n(.*?)```", body, re.S)
    body_m = re.search(
        r"\*\*Proposed body\*\*\s*```(?:markdown)?\n(.*?)```", body, re.S
    )
    if not title_m or not body_m:
        return None
    return title_m.group(1).strip(), body_m.group(1).strip()


def cmd_suggest(args: argparse.Namespace) -> int:
    api_key = os.environ.get("GEMINI_API_KEY", "").strip()
    if not api_key:
        upsert_comment(
            args.owner,
            args.repo,
            args.pr,
            f"{MARKER}\nSuggest-squash is enabled but `GEMINI_API_KEY` is not configured "
            f"as a repository secret. Add a Google AI Studio key, then retry `/suggest-squash`.\n",
        )
        return 0

    pr = gh_json(
        [
            "pr",
            "view",
            str(args.pr),
            "--repo",
            f"{args.owner}/{args.repo}",
            "--json",
            "title,body,baseRefName,headRefName,headRefOid,baseRefOid",
        ]
    )
    base = pr["baseRefOid"]
    head = pr["headRefOid"]
    context = collect_context(base, head, pr["title"], pr.get("body") or "")
    proposal = call_gemini(api_key, args.model, context)
    comment = format_comment(
        proposal["title"],
        proposal["body"],
        rationale=f"_Model: `{args.model}`_\n\n",
    )
    upsert_comment(args.owner, args.repo, args.pr, comment)
    print(f"Posted suggestion for PR #{args.pr}: {proposal['title']}")
    return 0


def cmd_accept(args: argparse.Namespace) -> int:
    existing_id = find_sticky_comment(args.owner, args.repo, args.pr)
    if existing_id is None:
        run(
            [
                "gh",
                "pr",
                "comment",
                str(args.pr),
                "--repo",
                f"{args.owner}/{args.repo}",
                "--body",
                "No sticky suggest-squash proposal found. Run `/suggest-squash` first.",
            ]
        )
        return 0
    comment = gh_json(
        ["api", f"repos/{args.owner}/{args.repo}/issues/comments/{existing_id}"]
    )
    parsed = parse_proposal_from_comment(comment.get("body") or "")
    if not parsed:
        run(
            [
                "gh",
                "pr",
                "comment",
                str(args.pr),
                "--repo",
                f"{args.owner}/{args.repo}",
                "--body",
                "Could not parse the sticky suggest-squash proposal. Re-run `/suggest-squash`.",
            ]
        )
        return 0
    title, body = parsed
    # Write body via temp file to preserve newlines safely for gh.
    body_path = os.path.join(os.environ.get("RUNNER_TEMP", "/tmp"), "squash-body.md")
    with open(body_path, "w", encoding="utf-8") as fh:
        fh.write(body)
    run(
        [
            "gh",
            "pr",
            "edit",
            str(args.pr),
            "--repo",
            f"{args.owner}/{args.repo}",
            "--title",
            title,
            "--body-file",
            body_path,
        ]
    )
    run(
        [
            "gh",
            "pr",
            "comment",
            str(args.pr),
            "--repo",
            f"{args.owner}/{args.repo}",
            "--body",
            f"Applied suggested squash message.\n\n**Title:** `{title}`\n\n"
            f"Squash merge will use PR title + PR body (`PR_TITLE` / `PR_BODY`).",
        ]
    )
    print(f"Accepted suggestion for PR #{args.pr}: {title}")
    return 0


def cmd_disabled(args: argparse.Namespace) -> int:
    if args.pr:
        upsert_comment(
            args.owner,
            args.repo,
            args.pr,
            f"{MARKER}\n`/suggest-squash` is **disabled** "
            f"(repository variable `SUGGEST_SQUASH_ENABLED` is not `true`).\n\n"
            f"To enable: Settings → Secrets and variables → Actions → Variables → "
            f"set `SUGGEST_SQUASH_ENABLED=true`, and add secret `GEMINI_API_KEY` "
            f"(Google AI Studio).\n",
        )
    print("SUGGEST_SQUASH_ENABLED is not true; no-op.")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--owner", required=True)
    parser.add_argument("--repo", required=True)
    parser.add_argument("--pr", type=int, required=True)
    sub = parser.add_subparsers(dest="command", required=True)

    p_suggest = sub.add_parser("suggest")
    p_suggest.add_argument("--model", default="gemini-2.5-flash")
    p_suggest.set_defaults(func=cmd_suggest)

    p_accept = sub.add_parser("accept")
    p_accept.set_defaults(func=cmd_accept)

    p_disabled = sub.add_parser("disabled")
    p_disabled.set_defaults(func=cmd_disabled)

    args = parser.parse_args()
    try:
        return int(args.func(args))
    except Exception as exc:  # noqa: BLE001 — surface to Actions log; advisory exit 0
        print(f"::warning::suggest-squash-message failed: {exc}", file=sys.stderr)
        if args.command in {"suggest", "accept", "disabled"} and getattr(args, "pr", None):
            try:
                upsert_comment(
                    args.owner,
                    args.repo,
                    args.pr,
                    f"{MARKER}\nSuggest-squash failed (advisory): `{exc}`\n",
                )
            except Exception as nest:  # noqa: BLE001
                print(f"::warning::Could not comment failure: {nest}", file=sys.stderr)
        return 0


if __name__ == "__main__":
    raise SystemExit(main())
