# PXE round 36 · Widget status and OCR behind the overlay

[한국어](../../36차/상세설명.md) · [Source](../../36차/source/) · [Comparison](../../36차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Read the widget

| Topic | Behavior |
|---|---|
| Watching | Circle appears while detecting or waiting. |
| Running | Play symbol shows an active macro, even at 0/3. |
| Other states | Pause, stop, finish and error each have a distinct symbol. |

Use the compact indicator to check whether the macro is watching or already running.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### What the capture sees

| Topic | Behavior |
|---|---|
| Separate | The widget stays visible while the capture observes another region. |
| Overlap | The app tries moving the widget first. If overlap remains, the affected widget is briefly transparent. |
| After capture | The original opacity is restored. |

A full-screen search can briefly make the widget disappear at capture time.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Detection and control flow

| Topic | Behavior |
|---|---|
| Text behind widget | OCR works on the newly visible pixels and can trigger a touch. |
| Text missing | The observed region can now trigger the absence branch. |
| Reappearance | Confirmed absence clears the duplicate block so returning text can trigger again. |

These behaviors apply to PXE’s own progress widget and shortcuts.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Frame consistency and restoration

| Topic | Behavior |
|---|---|
| Overlap test | Compare the actual target rectangles after widget placement. |
| Protected restore | Restore on capture completion or use the 0.7-second safeguard. |
| Stale frames | Check overlay and window revisions and the observed coordinates before using the result. |

Overlays belonging to other apps and OS screen-capture restrictions still affect what can be observed.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Test evidence

| Topic | Behavior |
|---|---|
| Scope | 136 unit tests and 28 Android 12 emulator checks passed in the producer’s report. |
| Capture evidence | One confirmed OCR tap behind the expanded widget, plus absence and reappearance branches. |
| Visibility and failure | No hidden frames in non-overlap checks. Restore verified after a capture delay. |
| Package | Same package and signing certificate as 35. APK SHA recorded in the report. |

The evidence comes from a dedicated Android 12 emulator. See the [original verification report](../../36차/검증_결과.md).
