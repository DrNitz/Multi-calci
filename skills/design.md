# Multi-Calci design direction

Direction set for this app, so future changes extend it instead of guessing.
Source: the owner chose "Quiet instrument (calm, precise)" in chat on 2026-12-11.

## Design Read

> Reading this as: a personal scientific calculator and unit converter, for one
> person on a 6 to 11 inch Android screen, in a quiet instrument language
> (matte neutral body, hairline drawn controls, one amber accent), dial
> ENERGY 1 / RHYTHM 1 / MOTION 1.

## Product

One screen of tools, a scientific calculator, a unit converter, a history, and
five small math tools. Used in short bursts, often with one hand, sometimes in
bright light.

## Character

Precise. Matte. Unhurried. A physical instrument that is legible at a glance.

## Visual World

A matte black laboratory instrument with etched key outlines and a single amber
indicator lamp. Light mode is the same instrument on a paper white bench.

## Dials

- **ENERGY 1 (calm):** no gradients, no glow, no shadow, no decoration. The
  numbers carry the screen.
- **RHYTHM 1 (uniform):** one spacing scale, one control shape, one type scale
  across every screen. A utility is learned once and used for years.
- **MOTION 1 (still):** press and focus states only. Nothing animates on its
  own, and the scientific keys appear without a transition.

## Color

One neutral ramp plus one amber accent, per theme.

| Token | Dark | Light | Reason |
|---|---|---|---|
| body | `#0B0B0B` | `#F4F4F4` | the instrument's body, not pure black or pure white, so controls can sit on it |
| surface | `#151515` | `#FFFFFF` | app bars and menus: one step above the body instead of a divider line |
| control | `#171717` | `#FFFFFF` | keys, fields, tiles: a control reads as a pad on the body |
| edge | `#6B6B6B` | `#8A8A8A` | the 1dp control outline, the WCAG 1.4.11 boundary (3.69:1 dark, 3.14:1 light) |
| text | `#FFFFFF` | `#101010` | 19.68:1 / 17.30:1 |
| muted | `#A3A3A3` | `#5F5F5F` | labels and secondary lines, 7.80:1 / 5.81:1 on the body |
| accent | `#FFC107` | `#FFC107` | the one accent, used as a fill (11.30:1 with `onAccent`) |
| onAccent | `#141414` | `#141414` | text on the accent fill |
| accentText | `#FFC107` | `#8A6100` | the accent as text: 12.07:1 dark, 5.04:1 light |

The accent marks the three moments the app asks something of you: where you are
(the active destination), which tool you pick (each tile's glyph), and the key
that finishes a calculation (the `=` bar). Nowhere else.

Contrast was measured with the WCAG 2.x formula (antislop-human
`contrast-check.py`); the pairs above are the full set in use.

## Type

One family, the platform font, because the app should look native and needs
tabular digits rather than a downloaded face.

| Role | Size | Weight | Reason |
|---|---|---|---|
| display | 36sp | bold, `tnum` | the one focal point: the result |
| title | 22sp | bold | screen titles, tile glyphs |
| key | 20sp | bold, `tnum` | keypad and picker values |
| body | 16sp | regular | tool names, field values, history |
| label | 13sp | regular, `tnum` | field labels, hints, nav labels |

## Shape and spacing

- Controls (keys, fields, pickers) 10dp radius; surfaces (tiles) 14dp.
- Every control carries the same 1dp `edge` outline: it is the component
  boundary, not decoration. Nothing else has a border.
- Spacing: 4, 8, 12, 16, 24. One rhythm on purpose.
- Controls are 64dp tall with 8dp between them, well past the 44dp target,
  and keypad keys are clamped between 44dp and 80dp so they stay usable on a
  short phone and sane on a 1385dp tall tablet.

## Layout rules

- Breakpoints use the content area each screen is given, after navigation
  takes its space, never the display width.
- Compact calculator: one column, the scientific keys behind More, the readout
  above the keys. When the content height is too short for the readout plus
  44dp keys, the column scrolls rather than clipping the keypad. The keypad and
  readout keep a left-to-right math layout in RTL locales.
- Calculator split: at 620dp of content width and 360dp of content height it
  becomes one block centred on the body with the readout in a left column and
  the keys in a right column, so the reading side and the working side each
  have their own space instead of the readout floating above a tall empty
  field.
- Converter split: at 720dp of content width From and To sit side by side with
  Swap between them. Compact converter forms cap at 560dp.
- Reading surfaces (fields, results, history) cap at 560dp and center; the
  screens that put two regions side by side cap at 760dp; the tool grid does
  not cap, because more columns scan faster for a catalog.
- Readouts stay on one line and auto-size from 36sp down to 16sp, so long values
  stay whole inside boxes that use a minimum height instead of a fixed height.
- The numeric readout and the keypad keep their scale when the system font
  grows (up to 1.3x); they are fixed-size instrument parts. Everything else
  scales with the system setting.
- The accent stays on the active destination, tool glyphs and the `=` key.
  Actions, buttons, pickers, focus rings and text cursors use the text color;
  disabled actions use muted text.
- There is no permanent list/detail pane or SceneStrategy: the tool list is
  eight items, so a pane would repeat content and take width from the keypad.
  Adaptive dependencies that were not used for that role were removed.
- Top app bars on scrolling screens (Tools, Converter, History, small tools)
  slide away on scroll down and return on scroll up.
