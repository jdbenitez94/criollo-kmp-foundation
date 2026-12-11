#!/usr/bin/env python3
"""Propose a Conventional Commits squash title/body via Gemini.

Intended for GitHub Actions (suggest-squash-message.yml). Advisory only.
"""

from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.error
import urllib.request
from pathlib import Path
from typing import Any, Optional, Tuple
from urllib.parse import urlparse

MARKER = "<!-- criollo-squash-suggest -->"
SAFE_NAME = re.compile(r"^[A-Za-z0-9_.-]+$")
GEMINI_HOST = "generativelanguage.googleapis.com"
DEFAULT_MODEL = "gemini-2.5-flash"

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


def require_safe_name(value: str, label: str) -> str:
    if not SAFE_NAME.fullmatch(value):
        raise ValueError(f"Invalid {label}: {value!r}")
    return value


def gh_bin() -> str:
    path = shutil.which("gh")
    if not path:
        raise RuntimeError("gh CLI not found on PATH")
    return path


def git_bin() -> str:
    path = shutil.which("git")
    if not path:
        raise RuntimeError("git not found on PATH")
    return path


def run_cmd(argv: list[str]) -> str:
    """Run a fixed argv list (no shell)."""
    result = subprocess.run(  # noqa: S603 — argv is constructed from trusted binaries + validated args
        argv,
        check=True,
        text=True,
        capture_output=True,
        shell=False,
    )
    return result.stdout.strip()


def gh_api_json(method: str, api_path: str, payload: Optional[dict[str, Any]] = None) -> Any:
    argv = [gh_bin(), "api", "-X", method, api_path]
    if payload is None:
        out = run_cmd(argv)
        return json.loads(out) if out else None
    result = subprocess.run(  # noqa: S603
        [*argv, "--input", "-"],
        input=json.dumps(payload),
        check=True,
        text=True,
        capture_output=True,
        shell=False,
    )
    return json.loads(result.stdout) if result.stdout.strip() else None


def collect_context(base_oid: str, head_oid: str, pr_title: str, pr_body: str) -> str:
    if not re.fullmatch(r"[0-9a-f]{7,40}", base_oid) or not re.fullmatch(
        r"[0-9a-f]{7,40}", head_oid
    ):
        raise ValueError("Invalid git oid")
    log = run_cmd([git_bin(), "log", "--oneline", f"{base_oid}...{head_oid}"])
    lines = log.splitlines()
    if len(lines) > 80:
        log = "\n".join(lines[:80] + [f"... ({len(lines) - 80} more commits truncated)"])
    diffstat = run_cmd([git_bin(), "diff", "--stat", f"{base_oid}...{head_oid}"])
    return (
        f"PR title:\n{pr_title}\n\n"
        f"PR body:\n{pr_body or '(empty)'}\n\n"
        f"Commits ({base_oid}...{head_oid}):\n{log or '(none)'}\n\n"
        f"Diffstat:\n{diffstat}\n"
    )


def call_gemini(api_key: str, model: str, prompt: str) -> dict[str, str]:
    model = require_safe_name(model, "model")
    url = (
        f"https://{GEMINI_HOST}/v1beta/models/{model}:generateContent"
        f"?key={api_key}"
    )
    parsed = urlparse(url)
    if parsed.scheme != "https" or parsed.hostname != GEMINI_HOST:
        raise RuntimeError("Refusing non-HTTPS Gemini endpoint")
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
        with urllib.request.urlopen(req, timeout=120) as resp:  # noqa: S310 — scheme/host validated
            data = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        body = exc.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"Gemini HTTP {exc.code}: {body}") from exc

    parts = data.get("candidates", [{}])[0].get("content", {}).get("parts", [])
    text = "".join(p.get("text", "") for p in parts).strip()
    if not text:
        raise RuntimeError(f"Empty Gemini response: {json.dumps(data)[:500]}")
    parsed_json = json.loads(text)
    title = str(parsed_json.get("title", "")).strip()
    body = str(parsed_json.get("body", "")).strip()
    if not title or not body:
        raise RuntimeError(f"Missing title/body in model JSON: {text[:500]}")
    return {"title": title, "body": body}


def format_comment(title: str, body: str, model: str) -> str:
    return "\n".join(
        [
            MARKER,
            "## Suggested squash message",
            "",
            "**Proposed title**",
            "",
            "```",
            title,
            "```",
            "",
            "**Proposed body**",
            "",
            "```markdown",
            body,
            "```",
            "",
            f"_Model: `{model}`_",
            "",
            "### Checklist",
            "- [ ] Release impact matches Conventional type (`feat`/`fix` vs `chore`)",
            "- [ ] Summary is product-focused (not CI retry noise)",
            "",
            "Reply with **`/accept-squash-message`** to apply this title and body to the PR,",
            "or edit the PR manually.",
            "",
        ]
    )


def find_sticky_comment_id(owner: str, repo: str, pr_number: int) -> Optional[int]:
    result = subprocess.run(  # noqa: S603
        [
            gh_bin(),
            "api",
            "--paginate",
            f"repos/{owner}/{repo}/issues/{pr_number}/comments",
            "--jq",
            f'.[] | select(.body | contains("{MARKER}")) | .id',
        ],
        check=True,
        text=True,
        capture_output=True,
        shell=False,
    )
    for line in result.stdout.splitlines():
        line = line.strip()
        if line.isdigit():
            return int(line)
    return None


def upsert_comment(owner: str, repo: str, pr_number: int, body: str) -> None:
    existing = find_sticky_comment_id(owner, repo, pr_number)
    if existing is not None:
        gh_api_json(
            "PATCH",
            f"repos/{owner}/{repo}/issues/comments/{existing}",
            {"body": body},
        )
        return
    gh_api_json(
        "POST",
        f"repos/{owner}/{repo}/issues/{pr_number}/comments",
        {"body": body},
    )


def parse_proposal_from_comment(body: str) -> Optional[Tuple[str, str]]:
    title_m = re.search(
        r"\*\*Proposed title\*\*\s*```(?:\w*)\n(.*?)```",
        body,
        re.DOTALL,
    )
    body_m = re.search(
        r"\*\*Proposed body\*\*\s*```(?:markdown)?\n(.*?)```",
        body,
        re.DOTALL,
    )
    if not title_m or not body_m:
        return None
    return title_m.group(1).strip(), body_m.group(1).strip()


def post_plain_comment(owner: str, repo: str, pr_number: int, body: str) -> None:
    run_cmd(
        [
            gh_bin(),
            "pr",
            "comment",
            str(pr_number),
            "--repo",
            f"{owner}/{repo}",
            "--body",
            body,
        ]
    )


def cmd_suggest(args: argparse.Namespace) -> int:
    api_key = os.environ.get("GEMINI_API_KEY", "").strip()
    if not api_key:
        upsert_comment(
            args.owner,
            args.repo,
            args.pr,
            (
                f"{MARKER}\nSuggest-squash is enabled but `GEMINI_API_KEY` is not "
                "configured as a repository secret. Add a Google AI Studio key, "
                "then retry `/suggest-squash`.\n"
            ),
        )
        return 0

    pr = json.loads(
        run_cmd(
            [
                gh_bin(),
                "pr",
                "view",
                str(args.pr),
                "--repo",
                f"{args.owner}/{args.repo}",
                "--json",
                "title,body,baseRefOid,headRefOid",
            ]
        )
    )
    context = collect_context(
        pr["baseRefOid"],
        pr["headRefOid"],
        pr["title"],
        pr.get("body") or "",
    )
    proposal = call_gemini(api_key, args.model, context)
    upsert_comment(
        args.owner,
        args.repo,
        args.pr,
        format_comment(proposal["title"], proposal["body"], args.model),
    )
    print(f"Posted suggestion for PR #{args.pr}: {proposal['title']}")
    return 0


def apply_pr_title_body(
    owner: str, repo: str, pr_number: int, title: str, body: str
) -> None:
    with tempfile.NamedTemporaryFile(
        "w",
        encoding="utf-8",
        suffix=".md",
        delete=False,
    ) as handle:
        handle.write(body)
        body_path = Path(handle.name)
    try:
        run_cmd(
            [
                gh_bin(),
                "pr",
                "edit",
                str(pr_number),
                "--repo",
                f"{owner}/{repo}",
                "--title",
                title,
                "--body-file",
                str(body_path),
            ]
        )
    finally:
        body_path.unlink(missing_ok=True)


def cmd_accept(args: argparse.Namespace) -> int:
    existing_id = find_sticky_comment_id(args.owner, args.repo, args.pr)
    if existing_id is None:
        post_plain_comment(
            args.owner,
            args.repo,
            args.pr,
            "No sticky suggest-squash proposal found. Run `/suggest-squash` first.",
        )
        return 0
    comment = gh_api_json(
        "GET",
        f"repos/{args.owner}/{args.repo}/issues/comments/{existing_id}",
    )
    parsed = parse_proposal_from_comment((comment or {}).get("body") or "")
    if not parsed:
        post_plain_comment(
            args.owner,
            args.repo,
            args.pr,
            "Could not parse the sticky suggest-squash proposal. Re-run `/suggest-squash`.",
        )
        return 0
    title, body = parsed
    apply_pr_title_body(args.owner, args.repo, args.pr, title, body)
    post_plain_comment(
        args.owner,
        args.repo,
        args.pr,
        (
            f"Applied suggested squash message.\n\n**Title:** `{title}`\n\n"
            "Squash merge will use PR title + PR body (`PR_TITLE` / `PR_BODY`)."
        ),
    )
    print(f"Accepted suggestion for PR #{args.pr}: {title}")
    return 0


def cmd_disabled(args: argparse.Namespace) -> int:
    upsert_comment(
        args.owner,
        args.repo,
        args.pr,
        (
            f"{MARKER}\n`/suggest-squash` is **disabled** "
            "(repository variable `SUGGEST_SQUASH_ENABLED` is not `true`).\n\n"
            "To enable: Settings → Secrets and variables → Actions → Variables → "
            "set `SUGGEST_SQUASH_ENABLED=true`, and add secret `GEMINI_API_KEY` "
            "(Google AI Studio).\n"
        ),
    )
    print("SUGGEST_SQUASH_ENABLED is not true; no-op.")
    return 0


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--owner", required=True)
    parser.add_argument("--repo", required=True)
    parser.add_argument("--pr", type=int, required=True)
    sub = parser.add_subparsers(dest="command", required=True)

    p_suggest = sub.add_parser("suggest")
    p_suggest.add_argument("--model", default=DEFAULT_MODEL)
    p_suggest.set_defaults(func=cmd_suggest)

    p_accept = sub.add_parser("accept")
    p_accept.set_defaults(func=cmd_accept)

    p_disabled = sub.add_parser("disabled")
    p_disabled.set_defaults(func=cmd_disabled)
    return parser


def main() -> int:
    parser = build_parser()
    args = parser.parse_args()
    try:
        args.owner = require_safe_name(args.owner, "owner")
        args.repo = require_safe_name(args.repo, "repo")
        if args.pr < 1:
            raise ValueError("pr must be positive")
        return int(args.func(args))
    except Exception as exc:  # noqa: BLE001 — advisory workflow; never fail the PR
        print(f"::warning::suggest-squash-message failed: {exc}", file=sys.stderr)
        try:
            upsert_comment(
                getattr(args, "owner", "unknown"),
                getattr(args, "repo", "unknown"),
                int(getattr(args, "pr", 0) or 0),
                f"{MARKER}\nSuggest-squash failed (advisory): `{exc}`\n",
            )
        except Exception as nest:  # noqa: BLE001
            print(f"::warning::Could not comment failure: {nest}", file=sys.stderr)
        return 0


if __name__ == "__main__":
    raise SystemExit(main())
