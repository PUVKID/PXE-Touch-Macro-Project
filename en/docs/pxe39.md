# PXE round 39 · Clear OCR regions and notification controls

[한국어](../../39차/상세설명.md) · [Source](../../39차/source/) · [Comparison](../../39차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Where to see progress

| Topic | Behavior |
|---|---|
| Room beside the detection region | The floating controls move outside the target before the run. |
| The region fills the screen | Use the Android notification to see progress and pause, resume or stop. |

The two display modes use the same macro run.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Which areas stay clear

| Topic | Behavior |
|---|---|
| Text watch list | Protect actual configured regions ranked 1 through 6. |
| Macro actions | Also protect regions for OCR actions and auto-mode actions that may use OCR. |
| While running | Keep the selected placement clear of the protected areas. |

Placement is based on the combined set of regions for the run.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Use placement and notification controls

| Topic | Behavior |
|---|---|
| Small region | The widget can stay nearby without covering the search area. |
| Full-screen OCR | Switch to notification controls for the active run. |
| Stop and pause | The notification applies pause, resume and stop to the same running session. |

Android notification settings control whether the notification is displayed.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Placement and the capture boundary

| Topic | Behavior |
|---|---|
| DetectionPlacement | Find a nearby position that fits the screen and avoids every protected rectangle. |
| Before capture | If actual window bounds differ or newly overlap, move control to the notification. |
| KeepAliveService | Track the run and expose the matching notification actions. |

The capture loop does not repeatedly hide the widget. Other apps and OS secure-capture restrictions can still obstruct observation.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Test evidence and limits

| Topic | Behavior |
|---|---|
| Local checks | 136 unit tests and 36 tests in the dedicated Android 12 environment. |
| Observed touch | Narrow-region and full-screen OCR led to actual touches; full-screen absence and reappearance were also observed. |
| Layout | Six protected rectangles; deterministic placement and existing priority-order checks. |
| Run continuity | 15-touch regression and notification pause, resume and stop. |
| Expanded widget | 0 hidden frames across 156 sampled frames with six OCR calls. |

Opening a settings overlay can cover the target again. Close it to continue observation. [Original verification report](../../39차/검증_결과.md).
