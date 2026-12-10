# PXE round 38 · Stable progress widget

[한국어](../../38차/상세설명.md) · [Source](../../38차/source/) · [Comparison](../../38차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Read the progress widget

| Topic | Behavior |
|---|---|
| Collapsed | Execution indicator and repeat counter. |
| Expanded | Six aligned rows show current action, detection, previous action, wait, cycle and total. |

Empty lists use short messages.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### What the camera-free screen capture observes

| Topic | Behavior |
|---|---|
| During OCR | The progress widget keeps its position and opacity. |
| Text is covered | Move the widget to expose the text, then check a new frame. |

The app can continue reading visible areas during OCR.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Reading changing status

| Topic | Behavior |
|---|---|
| Long labels | Use a single line in the widget and keep the original in the execution log. |
| Live values | Update the value in place within its row. |
| Large text | Keep row sizing consistent at the chosen scale. |

The narrow-layout check used 320 × 640 at 1.6× font scale.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Capture and gesture boundaries

| Topic | Behavior |
|---|---|
| Overlay stability | Remove the capture-specific transparency and automatic movement of the progress widget. |
| Observed area | Keep the covered pixels unobserved; do not treat them as text absence. |
| Gesture cancellation | Retain round-37 recovery behavior. |

User movement, collapse and Android window reconstruction can still change the displayed overlay.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Evidence and limitations

| Topic | Behavior |
|---|---|
| Overlapping OCR | 0 position, opacity or display changes across 118 sampled frames. |
| Full screen repeat | 0 hidden frames across 154 sampled frames. |
| Recovery | One actual OCR-triggered tap after moving the widget. |
| Validation | 136 unit checks, 34 Android 12 device checks plus one narrow-layout check in the producer report. |

Frame counts describe the tested runs. An overlay that continues to cover pixels makes them unobservable in the tested Android 12 capture. [Original verification report](../../38차/검증_결과.md).
