---
name: sonora-icons
description: Add or change an icon in Sonora. Every icon is a generated Phosphor ImageVector under ui/icon, addressed as SonoraIcons.<Name> — there is no material-icons dependency and no XML icon drawable. Use when adding a new icon, replacing one, or hitting ImageVector/Painter type errors.
---

# Sonora Icons

Icons live in `composeApp/src/commonMain/kotlin/app/vanshajpahwa/sonora/ui/icon/`, one file per
icon, each declaring `val SonoraIcons.<Name>: ImageVector`.

Two things are deliberately absent and must not come back:
- the `material-icons-core` / `material-icons-extended` dependency (`Icons.Rounded.*`)
- XML icon drawables in `composeResources/drawable` used through `painterResource(...)`

## Adding an icon

The set is Phosphor (MIT, licence text in `ui/icon/PHOSPHOR_LICENSE.txt`), regular weight.
`.claude/skills/sonora-icons/phosphor.mjs` turns a Phosphor SVG into the Compose file.

```bash
npm pack @phosphor-icons/core@2 && tar -xzf phosphor-icons-core-*.tgz   # in a scratch folder
node .claude/skills/sonora-icons/phosphor.mjs <scratch>/package/assets \
  composeApp/src/commonMain/kotlin/app/vanshajpahwa/sonora/ui/icon <PascalName>
```

1. Add `<PascalName>: "<phosphor-name>"` to the `ICONS` table in the script first. The table is
   the record of which glyph each name stands for, so keep it sorted and complete.
2. Regular weight is the default. Write `"<phosphor-name>:fill"` only for the filled half of a
   state pair: the active tab (`HomeFilled`, `SearchFilled`, `PlaylistPlayFilled`), a liked heart
   (`Favorite`), and play or pause on a light button (`PlayArrowFilled`, `PauseFilled`,
   `PlayCircle`, `PauseCircle`).
3. If the glyph must flip in RTL, add the name to `MIRRORED` in the script.

`Explicit`, `Forward5` and `Replay5` are still Material Symbols Rounded files, because Phosphor
has no glyph with the letter or the number. Do not regenerate them.

## Using an icon

```kotlin
import app.vanshajpahwa.sonora.ui.icon.PlayArrow   // per-icon import, required
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons

Icon(SonoraIcons.PlayArrow, contentDescription = null)
```

The project's own icon buttons take an `ImageVector`:
`RippleIconButton(imageVector = …)`, `LiquidGlassIconButton(imageVector = …)`,
`ActionButton(icon = …)`.

## Traps

**Every icon needs its own import.** `val SonoraIcons.X` is an *extension property*; importing the
`SonoraIcons` object alone leaves it unresolved. This is the same mechanism that lets R8 strip unused
icons, so never "simplify" the set into a `map` or a `when` — that would ship all of them.

**`ImageVector` is not a `Painter`.** `Icon` and `Image` have overloads for both, so those look
fine. These do not, and need `rememberVectorPainter(SonoraIcons.X)`:
- `AsyncImage(placeholder = …, error = …)`
- anything drawn inside a `DrawScope` (`with(painter) { draw(...) }`)
- custom composables whose parameter is typed `Painter`

**Do not text-replace blindly.** A regex swap of `Res.drawable.X` → `SonoraIcons.X` produced 40
compile errors in one pass: it also hit `Painter` parameters, and it landed *inside* multi-line
`painterResource(\n  Res.drawable.X,\n)` calls, leaving the syntactically valid but wrong
`painterResource(SonoraIcons.X)`.

**Do not replace an icon whose colour carries meaning.** These stay as resources:

| File | Why |
|---|---|
| `baseline_downloaded.xml` | `#FF00A0CB` — the blue *is* the "downloaded" state |
| `baseline_favorite_24.xml` | `#D10000` — the red *is* the "liked" state |
| `mono.xml`, `monochrome.xml` | Sonora logos (`#0AEAF8` / black) |
| `app_icon.png`, `circle_app_icon.png`, `holder*.png` | bitmaps, not icons |

If a state needs that colour with a shared symbol, pass it explicitly — e.g. `ActionButton`'s
`iconColor = Color(0xFF00A0CB)` for the downloaded state.
