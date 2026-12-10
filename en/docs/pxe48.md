# PXE round 48 · Full-screen controls and capture recovery

[한국어](../../48차/상세설명.md) · [Source](../../48차/source/) · [Comparison](../../48차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Read and control the current run

| Topic | Behavior |
|---|---|
| P shortcut | Open the on-screen shortcut menu. |
| Status and count | Read the current detection or run state and repeat count. |
| Controls | Play, pause or stop while OCR runs. |

The P shortcut and the progress controls remain on the screen during a full-screen search.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### What is visible

| Topic | Behavior |
|---|---|
| Room outside the target | Place the widgets outside the detection region. |
| Full-screen OCR | Keep both on-screen displays and recognize the exposed area. |
| Covered text | Move the widgets to expose the pixels they cover. |

OCR cannot directly see the pixels physically underneath either widget.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### When the screen responds late

| Topic | Behavior |
|---|---|
| Window lookup | Wait for the pending window response rather than accumulating requests. |
| Capture timing | Measure the capture timeout from actual request submission, separately from time in the UI queue. |
| After recovery | Read a fresh frame before issuing a touch. |

A late response is not treated as a confirmed missing text match.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Request boundaries

| Topic | Behavior |
|---|---|
| FloatingController | Maintain visibility for the shortcut and progress controls. |
| MacroService | Separate time waiting for UI scheduling from capture response time, and track pending target-window queries. |
| Persistent platform nonresponse | Wait for recovery without accumulating duplicate requests or issuing duplicate touches. The user can stop the run. |

Configured text limits apply to the handling of valid recognition results.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Device evidence and limits

| Topic | Behavior |
|---|---|
| Window delay injection | The delayed window query recovered after at least 2.4 s, followed by one touch. |
| Capture response injection | With no response for 8 s on the first submitted request, a fresh request recovered and the run tapped once. |
| On-screen stability | 157 sampled frames with no display, position or opacity change, plus an actual OCR tap. |
| Regression | 136 unit tests, 41 Android 12 tests and lint reported successful, including the update from round 47 and existing scrolling. |

These are dedicated Android 12 observations. They do not establish recovery when the platform remains unresponsive indefinitely. [Original report](../../48차/검증_결과.md).
