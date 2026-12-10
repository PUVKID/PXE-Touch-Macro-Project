# PXE round 44 · Scroll after entering a list item

[한국어](../../44차/상세설명.md) · [Source](../../44차/source/) · [Comparison](../../44차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Find the first and next text

| Topic | Behavior |
|---|---|
| First text | Find the text on the list and tap to enter. |
| Next text visible | Tap it when it appears. |
| Next text not visible | After entry, a text action using Continue waiting can scroll and check the next area. |

The existing Continue waiting option is enough for this post-entry behavior.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Before and after entry

| Topic | Behavior |
|---|---|
| Initial list | Keep the configured detection priorities and refresh flow. |
| Post-entry continuous wait | Repeat the short scroll and text detection while the next target is not visible. |
| Other configured outcomes | Keep the selected failure behavior, such as Back or Skip. |

Initial list search and post-entry waiting are separate paths.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Observe the active run

| Topic | Behavior |
|---|---|
| No first match yet | The list follows its configured refresh interval. |
| First match tapped | Pass the entered target app to the next text action. |
| Stop | Suspend further gesture requests for the stopped run. |

Full-screen OCR excludes pixels physically covered by the on-screen control. Move it to expose that area.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Gesture conditions

| Topic | Behavior |
|---|---|
| MacroService | Derive the post-entry behavior from a completed first text tap. |
| ScrollMotion | Use the existing source bytes, a gesture spanning 22.5% of the screen height and taking 900 ms. |
| Before sending | Check OCR observation, foreground target app and pause generation. |

The documented source comparison records the unchanged ScrollMotion implementation.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Validation evidence

| Topic | Behavior |
|---|---|
| Adaptive wait enabled | Zero extra scrolls before entry, one entry tap, two post-entry scrolls and one next-text OCR tap. |
| Adaptive wait disabled | The same 0 / 1 / 2 / 1 sequence was observed. |
| Display | 155 observed OCR frames with no control-panel change in the producer trial. |
| Regression | 136 unit tests, 44 Android 12 device tests and Android lint reported successful. |

The results are from the dedicated Android 12 environment. [Original report](../../44차/검증_결과.md).
