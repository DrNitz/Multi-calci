# Multi-Calci design direction

Direction set for this app, so future changes extend it instead of guessing.
Source: the owner asked for a calculator-first redesign on 2026-12-20, after
rejecting the outlined "quiet instrument" keypad as a grid of identical boxes.

## Design Read

> Reading this as: a personal scientific calculator and unit converter, for one
> person on a 5 to 13 inch Android screen, in a warm graphite language (soft
> filled key pads, a large tabular readout, one apricot signal), dial
> ENERGY 2 / RHYTHM 2 / MOTION 2.

## Product

The calculator is the app. Unit conversion lives in a top drawer and history
opens as a sheet over the calculator. The bottom bar and Tools tab are gone so
the keypad gets the full height. Used in short bursts, often with one hand,
sometimes on a desktop with a hardware keyboard.

## Character

Warm. Precise. Comfortable to hold. A desk calculator that happens to be a
phone app, not a form with numbers in it.

## Visual World

A matte graphite desk with soft key pads and one apricot lamp on the keys that
do the work. Light mode is the same desk in warm paper and white ceramic keys.

## Dials

- **ENERGY 2 (warm restraint):** no gradients, glow, shadow or decoration. The
  readout carries the screen; the apricot is the only saturated color and it
  marks operators, the equals key and active states.
- **RHYTHM 2 (keypad grid):** one spacing scale, one key shape, one type scale.
  The keypad is a grid the thumb learns; secondary functions are a quieter row,
  not a second keypad.
- **MOTION 2 (press only):** a key changes fill over 90ms and scales to 0.97
  while held. Nothing animates on its own.

## Color

One warm neutral ramp plus one apricot signal, per theme.

| Token | Dark | Light | Reason |
|---|---|---|---|
| body | `#0B0B0D` | `#F2F0EA` | the desk, not pure black or pure white |
| surface | `#16161A` | `#FFFFFF` | menus, drawers, sheets and app bars, one step above the body |
| key | `#212126` | `#FFFFFF` | number and function keys |
| keyPressed | `#2D2D34` | `#E7E2D8` | the held state of a neutral key |
| operator | `#2A2118` | `#FBEBD3` | the four operator keys, apricot-tinted |
| operatorText | `#F2B45C` | `#7A4A00` | operator labels |
| edge | `#34343C` | `#D9D3C8` | menu border only |
| text | `#FFFFFF` | `#141414` | 19.66:1 / 16.17:1 on the body |
| muted | `#9C9CA4` | `#63636B` | labels and secondary lines, 7.22:1 / 5.22:1 |
| ghost | `#C7C7CE` | `#3C3C42` | scientific keys and secondary glyphs, 11.69:1 / 9.61:1 |
| accent | `#F2B45C` | `#E0A03C` | the equals key and primary actions |
| onAccent | `#1A1408` | `#171208` | text on the accent, 9.99:1 / 8.22:1 |
| accentText | `#F2B45C` | `#9A5E00` | accent as text, 10.73:1 / 4.64:1 |

The accent marks what does the work: the four operators, the equals key, the
active scientific toggle and focus rings. It never fills a whole bar or a whole
screen.

Contrast was measured with the WCAG 2.x formula (antislop-human
`contrast-check.py`); the pairs above are the full set in use. Every label
meets 4.5:1. Key pads are identified by their fill, their 10dp gutters and
their labels rather than a 1dp outline; the outline was removed because it made
every key read as a form field. The non-text contrast of a key against the body
is 1.23:1 (dark) and 1.14:1 (light), the same trade the platform calculators
make; focus rings and pressed fills provide the state cue.

## Type

One family, the platform font, because the app should look native and needs
tabular digits rather than a downloaded face.

| Role | Size | Weight | Reason |
|---|---|---|---|
| readout | 72sp, auto 22–72 (96 wide) | medium, `tnum` | the one focal point; steps down to fit one line |
| expression | 18sp | regular, `tnum` | what was typed, muted above the result |
| key | 24sp | medium, `tnum` | digits and decimal point |
| operator | 26sp | medium, `tnum` | operators and equals |
| function | 17sp | medium, `tnum` | AC, Del, %, parenthesis |
| science | 15sp | medium, `tnum` | sin, cos, √, π and the rest |
| title | 22sp | semibold | screen titles and unit symbols |
| body | 16sp | regular | field values, history |
| label | 13sp | medium, `tnum` | field labels, chips, nav labels |
| hint | 14sp | regular | recent results and supporting lines |

## Shape and spacing

- Keys 20dp radius, fields and list cards 16dp, chips 12dp.
- No outlines on keys or fields. A filled pad on the body is the control.
- Header chips, category chips, fields and keys are at least 44dp tall; the
  wide header row is 44dp and its chips fill it. The recent panel's list
  scrolls inside its weight so the converter tile stays pinned on short
  windows.
- Spacing: 4, 8, 12, 16, 24. Keys sit 10dp apart so the grid reads as one pad.
- Keys are at least 44dp and at most 96dp tall. On a phone they are square
  (the width divided by four); on a wide screen they are clamped near square.
- The readout and keypad keep their scale when the system font grows (up to
  1.3x); they are fixed instrument parts. Everything else scales.

## Layout rules

- The app opens on the calculator. There is no bottom bar, rail or Tools tab:
  navigation is a top-left menu button opening a modal drawer with Calculator,
  Unit converter and the Dark theme switch. Future tools are added directly to
  the drawer list; an empty Tools section is not shown.
- The calculator has no top app bar. The display is the header, with a slim
  44dp chip row for the menu, DEG/RAD, the scientific toggle, History and Copy.
  History opens a bottom sheet on the calculator with each entry offering
  Copy formula (the typed expression) and Copy answer (the result only).
- Compact calculator (under 720dp wide or 480dp tall): one column of display,
  optional scientific strip, then the keypad. The keypad is four columns:
  `AC ( ) % ÷`, `7 8 9 ×`, `4 5 6 −`, `1 2 3 +`, `0 . Del =`. Parentheses are
  one smart key that closes an open group before it opens a new one.
- The scientific strip is three rows of four quiet keys behind `fx`:
  `sin cos tan π`, `ln log √ xʸ`, `x² n! 1/x e`. It is not a second keypad.
- Key height is derived from the width, then reduced to fit the available
  height. The column scrolls only when even 44dp keys and a 96dp readout do not
  fit, so a short landscape phone still reaches every key.
- Wide calculator (720dp wide and 480dp tall): the display and scientific keys
  take the left column, the keypad takes the right column, and the two are
  centred as one block. The scientific keys are always visible, two rows of six
  (`sin cos tan ln log π`, `√ x² xʸ n! 1/x e`), so nothing hides.
- At 1080dp of content width a Recent panel joins the right edge: the last five
  results, each tappable to reuse the value, plus a Unit converter shortcut.
- Keypad width caps at 480dp in one column and between 300dp and 380dp in the
  split, so keys stay a comfortable size from a 360dp phone to a 1280dp window.
- Converter: a horizontally scrolling row of 13 category chips, then value,
  from unit, swap, result card and to unit. From and To sit side by side at
  720dp with the swap button between them; compact forms cap at 560dp.
- Reading surfaces (forms) cap at 560dp and centre. The converter split caps
  at 760dp; its top bar carries the same menu button. The history sheet fills
  the width on compact screens and caps at 640dp on wide ones.
- Readouts stay on one line and auto-size, so long values stay whole.
- A physical keyboard works on the calculator: digits, `. + - * / ^ % ( )`,
  Enter to evaluate, Backspace to delete and Escape to close history or clear.
  The screen keeps input focus on its root so typing works without clicking
  first.
- There is no permanent list/detail pane or SceneStrategy. The Recent panel and
  the history sheet are parts of the calculator, not navigation panes.
- Top app bars on the other scrolling screens slide away on scroll down and
  return on scroll up.
