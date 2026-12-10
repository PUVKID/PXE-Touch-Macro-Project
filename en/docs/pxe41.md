# PXE round 41 · Persistent full-screen run badge

[한국어](../../41차/상세설명.md) · [Source](../../41차/source/) · [Comparison](../../41차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Read and control the badge

| Topic | Behavior |
|---|---|
| While waiting | The small badge shows the repeat count, such as 0/3, and the pause control. |
| Tap | Pause or resume the same run. |
| Press and hold | Stop the run. |

The badge remains available during full-screen text detection.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Where the badge goes

| Topic | Behavior |
|---|---|
| Space outside the target | Keep the controls outside the protected region. |
| Full-screen target | Keep a small badge at a corner with less overlap. |

You can move the badge if it covers a word you need to read.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### What OCR can see

| Topic | Behavior |
|---|---|
| Repeated OCR | The badge remains visible through capture. |
| Letter beneath the badge | The covered pixels are unobserved. Move the badge and capture a new frame. |
| Notification | Pause, resume and stop remain available there too. |

An unobserved region does not count as confirmed text absence.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Placement and frame masks

| Topic | Behavior |
|---|---|
| DetectionPlacement | Compare overlap areas at candidate corners and select placement for the run. |
| FloatingController | Place once for the run rather than moving at each OCR capture. |
| Mask | Exclude the badge area so its own text is not used as a detection match. |

Full-screen detection trades a small covered corner for a persistent on-screen control.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Test evidence and limits

| Topic | Behavior |
|---|---|
| Full-screen run | Eight OCR captures and 158 observed frames with zero changes to badge position, visibility or opacity. |
| Detection and controls | One actual detection-triggered tap plus pause, resume and long-press stop through the badge. |
| Broader checks | 136 unit tests and 39 tests in the dedicated Android 12 environment. |

Android 12 capture cannot directly observe the pixels physically covered by the badge. The zero-change measurement applies to the observed test run. [Original report](../../41차/검증_결과.md).
