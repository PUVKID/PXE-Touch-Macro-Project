# PXE round 45 · Round 41 operation with round 44 controls

[한국어](../../45차/상세설명.md) · [Source](../../45차/source/) · [Comparison](../../45차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Use the on-screen controls

| Topic | Behavior |
|---|---|
| Play, Pause and Stop | Operate the current run from separate buttons. |
| Arrow | Expand or collapse the detail panel. |
| Count | See the current number of repeats. |

The controls have the same layout as round 44.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### What the application runs

| Topic | Behavior |
|---|---|
| List and text actions | Use round 41 detection and macro behavior. |
| Scrolling | Use the original round 41 small gesture. |
| Control panel | Use the same display through waiting and detection. |

The round-44 controls are used with the round-41 operating behavior.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Baseline and visible area

| Topic | Behavior |
|---|---|
| Development baseline | Round 41 is the baseline for the source comparison. |
| Full-screen OCR | The panel stays visible and its covered pixels cannot be observed in the capture. |
| Reveal the target | Move the panel to expose the area. |

The same Android 12 test environment was used for checking the existing touch and scroll behavior.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Source composition

| Topic | Behavior |
|---|---|
| RunHud and arrow resource | Match the corresponding round-44 bytes. |
| FloatingController | Connect the display and controls on the round-41 baseline. |
| Rest of operating source | 67 product files stayed byte-identical to round 41, including MacroService and ScrollMotion. |
| OCR implementation | OCR and capture code, model and native libraries were compared across rounds 41, 44 and 45. |

The original source comparison is [round 41 to round 45](../../45차/docs/차수비교.md).

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Verification evidence and limitations

| Topic | Behavior |
|---|---|
| Device and unit checks | 40 Android 12 device checks, 136 unit tests and lint passed in the producer record. |
| First 15-repeat trial | The test emulator’s ML Kit native timer terminated. The original record was retained. |
| Repeat trial | The same APK completed all 15 iterations on rerun. |
| Panel stability | No position, visibility or opacity changes in the observed 162 frames. |

The rerun records successful completion under its test conditions. [Original report](../../45차/검증_결과.md).
