---
title: "Documentation Standard"
description: "Diátaxis taxonomy, YAML frontmatter schema, Mermaid diagram rules, and Obsidian vault conventions."
category: "standards"
tags:
  - "standards"
  - "diataxis"
  - "obsidian"
  - "mermaid"
updated: "2026-12-11"
---

## Documentation Standard

All documentation in `docs/` follows the **Diátaxis** taxonomy and Obsidian-compatible Markdown rules.

## Directory Taxonomy

| Directory       | Purpose                                                                      |
| :-------------- | :--------------------------------------------------------------------------- |
| `adr/`          | Architecture Decision Records (`0001-kebab-case.md`, 1 Mermaid diagram each) |
| `rfc/`          | Request for Comments (`0001-kebab-case.md`)                                  |
| `architecture/` | System design, module graphs, testing architecture, repository tree          |
| `features/`     | Deep dives into each module's public API and invariants                      |
| `guides/`       | Task-oriented how-to guides (Quick Start, JS/Wasm, Publishing, Contributing) |
| `reference/`    | Artifact tables, Dokka API links, and specifications                         |
| `canvas/`       | Spatial JSON Canvas 1.0 maps (`.canvas`)                                     |
| `standards/`    | Documentation and formatting standards                                       |

## YAML Frontmatter

Every Markdown file under `docs/` MUST start with YAML frontmatter containing:

- `title`: Human-readable title
- `description`: One-line summary
- `category`: `moc`, `adr`, `rfc`, `architecture`, `features`, `guides`, `reference`, or `standards`
- `tags`: List of lowercase kebab-case tags
- `updated`: ISO date (`YYYY-MM-DD`)

## Links & Mermaid Rules

- Use **relative Markdown links** (`[Core](../architecture/core.md)`), never `[[wikilinks]]`.
- Quote Mermaid node labels containing `<`, `>`, `(`, `)`, `[`, `]`, `:`, or `/` (`id["Label (Detail)"]`).
- Keep Mermaid labels concise and wrap with `<br/>` for 900px viewports.
- Run `./gradlew syncObsidianDocsFilter` after adding or moving docs so `.vault/` symlinks stay in sync.
- The Obsidian vault lives in `.vault/` (docs are symlinked). Community
  **plugins** and **themes** under `.vault/.obsidian/` are tracked so clones share
  the same Mermaid/image tooling; see `.vault/.obsidian/THIRD_PARTY.md` (tracked notices; not part of the MkDocs site).
  Workspace layout files stay gitignored. MkDocs and Docs CI use `docs/` only —
  never publish `.obsidian` to the site.
