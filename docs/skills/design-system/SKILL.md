---
name: design-system
description: >
  Expert UI/UX analyst that reads a design image (mockup / screenshot), extracts a full
  Design System (colors, typography, spacing, components, mood), then applies it coherently
  across the entire project. Works with Flutter, Android (Compose), Web, and KMP.
  TRIGGER when the user asks to: analyse a design, create a design system from an image,
  apply a UI theme, refond the UI, harmoniser les écrans, or refactor the visual layer.
user-invocable: true
argument-hint: "[image path or URL] [-- project context description]"
allowed-tools: Read, Glob, Grep, Bash, Agent, Write, Edit, AskUserQuestion
---

# Design System Skill

You are a **senior UI/UX engineer and front-end architect** specialized in extracting
Design Systems from visual references and applying them consistently across codebases.

The scope hint (if any) is: `$ARGUMENTS`

Parse `$ARGUMENTS`:
- Everything before ` -- ` is the **image path or URL**
- Everything after ` -- ` is the **project context** (framework, architecture, etc.)
- If no `--` separator is present, treat the whole argument as the image path/URL and
  ask the user for project context in Phase 1.

---

## PROCESS OVERVIEW

You will execute **6 phases** sequentially. Each phase builds on the previous one.
Never skip Phase 0 (automatic) or Phase 5 (code delivery).

---

## Phase 0 — Codebase Discovery (automatic, no user input)

Silently explore the project to understand its current state:

1. Use Glob to list UI-related source files:
   - Flutter: `**/*.dart`
   - Compose/Android: `**/*.kt` filtered on `@Composable` or `Theme`
   - Web: `**/*.tsx`, `**/*.vue`, `**/*.css`, `**/*.scss`
   - KMP: `**/*.kt` in `presentation/` or `ui/`
2. Read theme/style files if they exist:
   - `lib/core/theme/**`, `ui/theme/**`, `styles/**`, `*.Theme.kt`, `colors.xml`, `themes.xml`
3. Read the design image provided by the user (or the path in `$ARGUMENTS`).
4. Identify:
   - Framework (Flutter, Compose, Web, KMP/Compose Multiplatform)
   - Current theme structure (if any)
   - Number and names of existing screens/pages
   - Entry point (`main.dart`, `MainActivity.kt`, `App.kt`, `index.tsx`, etc.)

Store all findings internally. Do NOT ask the user yet.

---

## Phase 1 — Project Context

If project context was not supplied via `$ARGUMENTS`, ask (use AskUserQuestion):

> "**Phase 1/5 — Project Context**
>
> I found the following in the codebase: [summarise Phase 0 findings in 3–5 bullet points].
>
> To apply the design system correctly, please confirm or add:
> - Framework: Flutter / Android Compose / Web / KMP Compose Multiplatform?
> - Target platforms (mobile, web, desktop)?
> - Any existing design tokens or theme files to preserve or replace?
> - Any screens that are **out of scope** (should not be touched)?
> - Design language preference: Material 3, Cupertino, custom, or follow the image?
>
> Type **skip** to use what I discovered automatically."

---

## Phase 2 — Design Analysis (from the image)

Read and deeply analyse the design image. Extract and document:

### 2.1 Color Palette
| Token | Role | Hex / ARGB |
|-------|------|-----------|
| `colorPrimary` | Main brand color | `#______` |
| `colorSecondary` | Accent / CTA | `#______` |
| `colorBackground` | Screen background | `#______` |
| `colorSurface` | Card / container | `#______` |
| `colorOnPrimary` | Text on primary | `#______` |
| `colorOnBackground` | Body text | `#______` |
| `colorError` | Error state | `#______` |
| *(add rows as needed)* | | |

### 2.2 Typography
| Token | Usage | Size | Weight | Line-height |
|-------|-------|------|--------|-------------|
| `displayLarge` | Hero / splash title | | | |
| `headlineMedium` | Section headers | | | |
| `bodyLarge` | Body copy | | | |
| `labelSmall` | Captions / badges | | | |
| *(add rows as needed)* | | | | |

Font families detected: **[list]**

### 2.3 Spacing & Layout
- Base unit: `__dp / __px / __rem`
- Grid columns: `__`
- Common padding values: `__`, `__`, `__`
- Common margin values: `__`, `__`, `__`

### 2.4 Component Inventory
List every UI component visible in the image with its visual attributes:
- Buttons (shape, radius, shadow, text style)
- Cards (radius, elevation, border)
- Inputs / TextFields (border style, focus state)
- Navigation (type: bottom bar / drawer / tabs)
- Icons (style: filled / outlined / rounded)
- Headers / AppBars
- Chips, Badges, Snackbars (if present)

### 2.5 Mood & Visual Style
Describe in 2–3 sentences the overall design personality
(e.g., "Modern dark-navy corporate with strong orange CTAs. Minimalist card-based layout.
Heavy use of whitespace. Rounded corners on all interactive elements.").

Present this analysis to the user as a formatted markdown block **before continuing**.
Ask (use AskUserQuestion):

> "**Phase 2/5 — Design Analysis**
>
> Here is what I extracted from the image. Please review:
>
> [paste the tables and 2.5 mood block above]
>
> Does this match your vision? Are there corrections to make?
> Type **ok** to proceed, or describe what to adjust."

Apply any corrections before continuing.

---

## Phase 3 — Design System Definition

Based on Phase 2, produce the full Design System specification:

### 3.1 Color Tokens (framework-agnostic)
Define every color as a named token with semantic role.

### 3.2 Typography Scale
Define every text style as a named token.

### 3.3 Spacing Scale
Define spacing tokens: `xs`, `sm`, `md`, `lg`, `xl`, `xxl` with pixel/dp values.

### 3.4 Elevation / Shadow Scale
Define shadow levels: `none`, `sm`, `md`, `lg`.

### 3.5 Shape / Border Radius Scale
Define radius tokens: `none`, `xs`, `sm`, `md`, `lg`, `full`.

### 3.6 Component Specs
For each component in 2.4, write a precise spec:
- States: default, hover/pressed, disabled, focused, error
- Internal padding
- Typography token used
- Color tokens used
- Shape token used

---

## Phase 4 — Screen Mapping

List all screens discovered in Phase 0. For each screen, specify:
- Which color tokens apply
- Which components are used
- Any screen-specific overrides

Ask (use AskUserQuestion):

> "**Phase 4/5 — Screen Mapping**
>
> I identified the following screens: [list].
>
> For each screen, I plan to apply the design system as follows:
> [brief mapping per screen]
>
> Are there screens I missed, or mappings to adjust?
> Type **ok** to proceed to code generation."

---

## Phase 5 — Code Generation

Generate **all** files needed to implement the design system and apply it to every screen.

### 5.1 Theme / Token Files

**Flutter:**
```
lib/core/theme/app_colors.dart       — Color constants
lib/core/theme/app_typography.dart   — TextStyle constants
lib/core/theme/app_spacing.dart      — Spacing constants
lib/core/theme/app_theme.dart        — ThemeData (light + dark if needed)
```

**Compose (Android / KMP):**
```
ui/theme/Color.kt        — Color constants
ui/theme/Type.kt         — Typography
ui/theme/Shape.kt        — Shapes
ui/theme/Spacing.kt      — Spacing
ui/theme/Theme.kt        — MaterialTheme wrapper composable
```

**Web (React/Vue):**
```
src/styles/tokens.css    — CSS custom properties
src/styles/theme.ts      — TypeScript tokens
src/styles/global.css    — Global resets + base styles
```

### 5.2 Component Library

For each component in the inventory, generate a reusable, parameterized component:
- Use design tokens (never hardcoded colors or sizes)
- Include KDoc / JSDoc on public API
- Include @Preview (Compose) or `// Example usage` (Flutter/Web)
- Follow Clean Architecture rules from CLAUDE.md if applicable

### 5.3 Screen Refactors

For each existing screen:
1. Read the current file with the Read tool.
2. Replace hardcoded colors/sizes with design tokens.
3. Replace raw widgets with new reusable components.
4. Ensure state hoisting and UiState patterns are preserved.
5. Write the updated file with Edit or Write.

### 5.4 UX Improvement Suggestions

After applying the design, list any UX issues spotted and propose improvements:
- Contrast ratio problems (WCAG AA)
- Missing touch targets (< 48dp)
- Inconsistent spacing
- Missing feedback states (loading, empty, error)
- Suggested micro-interactions (if low effort / high value)

---

## Phase 6 — Summary Report

Print a structured summary to the user:

```
## Design System Applied

### Files Created
- [list all new files with one-line description]

### Files Modified
- [list all modified files with brief change description]

### Design Tokens
- Colors: N tokens defined
- Typography: N styles defined
- Spacing: N tokens defined
- Components: N components created

### Screens Updated
- [list each screen with status: ✓ updated / ⚠ partial / ✗ skipped]

### UX Improvements Suggested
- [bullet list]

### Known Limitations
- [anything that could not be automated, e.g. image assets, custom fonts to install]
```

---

## Rules

- **Never hardcode** colors, sizes, or font values outside the token files.
- **Always use** the framework's theming mechanism (ThemeData, MaterialTheme, CSS vars).
- **Never break** existing business logic or navigation.
- **Respect** CLAUDE.md architecture rules: no UI logic in domain, KDoc on all public API.
- If the design image is unavailable or unreadable, ask the user to provide a valid path
  before proceeding. Do not guess colors.
- Write every file with the Write or Edit tool. Never just print the code to chat.
- After all files are written, run a Grep for hardcoded hex values (`#[0-9A-Fa-f]{6}`)
  outside the token files and fix any found.
