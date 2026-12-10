# PXE round 47 · Round 39 operation with round 45 controls

[한국어](../../47차/상세설명.md) · [Source](../../47차/source/) · [Comparison](../../47차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Use the on-screen controls

| Topic | Behavior |
|---|---|
| Play | Start detection or resume the run. |
| Pause and Stop | Use the separate run buttons. |
| Arrow | Open and close the detail panel. |

The buttons use the round-45 layout.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Where controls appear

| Topic | Behavior |
|---|---|
| Room outside protected OCR areas | Place the controls on screen. |
| No room beside the detection region | Use notification controls as in round 39. |
| Text not found | Use the existing round-39 scroll settings. |

Full-screen detection can leave no room for an on-screen panel.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### What changed and what runs

| Topic | Behavior |
|---|---|
| Scrolling and macro operation | Use the round-39 execution flow. |
| Screen preparation and controls | Use round-45 capture preparation and on-screen controls. |
| Install compatibility | The dedicated Android 12 update from round 39 to round 47 succeeded. |

The development comparison uses the original round 39.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Four operating source changes

| Topic | Behavior |
|---|---|
| MacroService | Apply round-45 stabilization for positioning the panel around capture; keep the round-39 scroll and macro behavior. |
| FloatingController | Connect screen placement and the updated controls. |
| RunHud and arrow resource | Use the round-45 control layout. |
| ScrollMotion | Keep the round-39 implementation. |

The [source comparison](../../47차/docs/차수비교.md) shows these changes against round 39.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Test evidence

| Topic | Behavior |
|---|---|
| Update | Installed round 47 over round 39 in the dedicated Android 12 test environment. |
| Recognition and control | Short scroll, actual OCR tap in the selected area, on-screen controls and notification actions. |
| Visible panel | Zero changes in 158 observed frames during selected-area OCR. |
| Regression | 136 unit tests, 38 Android 12 checks and Android lint passed in the producer record. |

The frame observation applies to the tested selected-area run. [Original report](../../47차/검증_결과.md).
