# Ignore list (canonical)

Agents: skip these when searching; open one only by explicit path when the task is about it.
Never read secrets. Enabled tool files (`.ignore`, `.geminiignore`) are synced from the two blocks below
via `sh scripts/agent-lint.sh --fix`:
- `ignore-secrets` → every ignore file and `.gitignore`.
- `ignore-bulk` → both blocks go to `.ignore` (ripgrep and VS Code search skip it; reads by path work)
  and `.geminiignore` (blocks Gemini CLI reads too; use the shell only when a task explicitly needs a
  non-secret bulk file).
Binary files (images, archives, APKs) need no entry: search tools and indexers skip them already.

```ignore-secrets
.env
.env.*
!.env.example
*.pem
*.key
*.p12
*.pfx
*.jks
*.keystore
local.properties
secrets.*
```

```ignore-bulk
# dependencies & caches
.gradle/
.m2/
.kotlin/
# build output
build/
out/
target/
coverage/
# lockfiles, generated, logs
*.lock
*_generated.*
core/data/schemas/
*.log
# project tooling and outputs
.tools/
artifacts/
# agent history and scratch
.agents/archive/
.agents/tmp/
```
