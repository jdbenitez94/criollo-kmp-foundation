# Vendored Obsidian community plugins and themes

Binary/`main.js` builds and CSS themes under `plugins/` and `themes/` are
third-party community artifacts checked in so every clone opens the vault with
the same diagram/image tooling. They are **not** Criollo product code.

MkDocs (`docs/`), Docs CI (lychee + `mkdocs build`), and Codacy exclude
`.vault/.obsidian/**` from site/analysis. Do not point `docs_dir` at `.vault/`.

| Path | Upstream | License (SPDX) |
| :--- | :------- | :------------- |
| `plugins/mermaid-popup/` | [gitcpy/obsidian-diagram-popup](https://github.com/gitcpy/obsidian-diagram-popup) | MIT |
| `plugins/mermaid-view/` | [weppos/obsidian-mermaid-view](https://github.com/weppos/obsidian-mermaid-view) | MIT |
| `plugins/obsidian-image-toolkit/` | [sissilab/obsidian-image-toolkit](https://github.com/sissilab/obsidian-image-toolkit) | MIT |
| `plugins/vault-nickname/` | [rscopic/obsidian-vault-nickname](https://github.com/rscopic/obsidian-vault-nickname) | CC0-1.0 |
| `themes/Tokyo Night/` | [tcmmichaelb139/obsidian-tokyonight](https://github.com/tcmmichaelb139/obsidian-tokyonight) | MIT |

Tracked plugin settings (`data.json` / `data-shared.json`) hold only non-secret
vault preferences (diagram height, nickname display). Personal workspace layout
(`workspace.json`, `workspace-mobile.json`) stays gitignored.
