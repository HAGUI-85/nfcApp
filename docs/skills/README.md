# Claude Code Skills — Shared Library

This folder contains reusable Claude Code skills for this project.
Each skill is a `SKILL.md` file that can be installed in any Claude Code environment.

## Available Skills

| Skill | Description |
|-------|-------------|
| [design-system](./design-system/SKILL.md) | Analyse a UI image, generate a Design System, apply it to the whole project |

---

## How to install a skill

Copy the skill folder into your Claude Code skills directory:

```bash
# macOS / Linux
cp -r docs/skills/design-system ~/.claude/skills/design-system

# Windows (PowerShell)
Copy-Item -Recurse docs\skills\design-system $env:USERPROFILE\.claude\skills\design-system
```

Then invoke it in Claude Code:

```
/design-system path/to/mockup.png -- Flutter, Clean Architecture, Material 3
```

---

## How to use `design-system`

```
/design-system <image_path_or_url> [-- project context]
```

**Examples:**

```bash
# Analyse a local screenshot and apply to the project
/design-system docs/design.png -- KMP Compose Multiplatform, Clean Architecture, Koin

# With a URL
/design-system https://example.com/mockup.png -- Flutter, Material 3

# Without context (skill will ask interactively)
/design-system docs/design.png
```

The skill will:
1. Analyse the image (colors, typography, spacing, components, mood)
2. Show you the extracted Design System for approval
3. Generate all token/theme files
4. Refactor every existing screen to use the new tokens
5. Report all changes and UX improvement suggestions
