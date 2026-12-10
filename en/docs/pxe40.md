# PXE round 40 · Compact run controls

[한국어](../../40차/상세설명.md) · [Source](../../40차/source/) · [Comparison](../../40차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Where to pause or stop

| Topic | Behavior |
|---|---|
| Small panel | See the repeat counter and tap Pause, Resume or Stop. |
| Smaller badge | Tap to pause or resume. Press and hold to stop. |
| Full-screen search | See run or paused status in the Android status bar and use the notification controls. |

The control changes shape when the region leaves less free screen space.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### How the display is selected

| Topic | Behavior |
|---|---|
| Room for standard controls | Place the regular floating controls outside protected regions. |
| Reduced space | Try the 144 dp control panel, then the 88 dp badge. |
| No protected-area clearance | Keep the screen clear and provide status and actions in an Android notification. |

Text-watch and macro OCR regions keep the protection added in round 39.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Control the active run

| Topic | Behavior |
|---|---|
| Pause | Keep the current run waiting. |
| Resume | Continue the same run. |
| Stop | End the remaining actions and detection. |

The 88 dp badge uses a long press for Stop because it has no separate Stop button.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Component responsibilities

| Topic | Behavior |
|---|---|
| RunHud | Render the normal panel, small panel or badge and the repeat count. |
| FloatingController | Compare actual window bounds with the run’s protected OCR regions. |
| KeepAliveService | Show running and paused status icons and expose notification actions for the run. |

The status bar and notification settings depend on the Android device.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Verification evidence

| Topic | Behavior |
|---|---|
| Unit and device checks | 136 unit tests and 38 dedicated Android 12 emulator tests passed in the producer record. |
| Compact controls | Both sizes were checked on screen with actual test touches. The badge long press stopped the run. |
| Full-screen fallback | Status icon changes and notification controls were verified without a floating PXE widget covering the OCR region. |
| Regression | Narrow-region OCR, full-screen absence and reappearance, priority 6, multiple terms and a 15-touch run. |

The evidence is from the dedicated test environment. Hidden system bars or disabled notifications can prevent the icon from being visible. [Original report](../../40차/검증_결과.md).
