# PXE round 43 · Scroll and retry text detection

[한국어](../../43차/상세설명.md) · [Source](../../43차/source/) · [Comparison](../../43차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### When text is below the current list

| Topic | Behavior |
|---|---|
| Continue waiting | Keep the current text action active. |
| Scroll down and retry | Move the list a short distance and look again when the target is not visible. |
| Pause or stop | Use the existing on-screen controls to suspend or end automatic scrolling. |

Continuous scanning requires the user to select the scroll-and-retry option.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### One detection cycle

| Topic | Behavior |
|---|---|
| Text found | Run the linked text action. |
| Valid read with no target | Wait the configured interval, then scroll a short distance. |
| After scrolling | Wait for the screen to settle and read the new frame. |

A failed screen read is kept separate from a valid observation with no matching text.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Choose a wait mode

| Topic | Behavior |
|---|---|
| Continuous wait | Repeat movement and detection until a match or stop. |
| Finite wait | Use the saved retry count and wait intervals. |
| Target app changes | Hold the gesture until valid reading in the same target app. |

The panel stays visible during OCR. Full-screen scanning sees the exposed area while the pixels directly under the panel remain unobserved.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### ScrollMotion and gesture delivery

| Topic | Behavior |
|---|---|
| Shared behavior | Adaptive and conventional wait paths use the same scroll behavior. |
| Existing ScrollMotion | The round-42 source bytes are unchanged. A short gesture uses 22.5% of screen height and 900 ms. |
| Delivery boundary | Pause, stop and a change of foreground target are considered before sending the gesture. |

Move the on-screen controls if they cover pixels that need to be inspected.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Device evidence and limits

| Topic | Behavior |
|---|---|
| Adaptive wait on | Two actual short scrolls followed by one OCR-triggered tap. |
| Adaptive wait off | Two actual short scrolls followed by one OCR-triggered tap. |
| Pause and stop | No new scroll after pause or stop in the recorded trial. |
| Regression | 136 unit tests, 42 Android 12 instrumentation tests and lint reported successful. |

The trials were run on a dedicated Android 12 test list. [Original report](../../43차/검증_결과.md).
