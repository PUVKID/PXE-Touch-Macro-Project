# PXE round 42 · On-screen run controls

[한국어](../../42차/상세설명.md) · [Source](../../42차/source/) · [Comparison](../../42차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Use the controls

| Topic | Behavior |
|---|---|
| Repeat count | Shows the current iteration even while detection is running. |
| Play | Starts watch-list detection from idle or resumes from pause. |
| Pause and Stop | Separate buttons pause or end the run. |
| Arrow | Opens and closes the details. |

The arrow changes the detail panel while play, pause and stop control the run.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Read and move the panel

| Topic | Behavior |
|---|---|
| Detecting | The count and all controls remain visible. |
| Unavailable action | The corresponding button remains in place and appears dimmed. |
| Moving the panel | Drag from the repeat-count area. |

If the panel covers a target, move it to expose the pixels and check the next frame.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Expand the details

| Topic | Behavior |
|---|---|
| Open | See the current step, recognition, last result, wait, elapsed time, text-change controls and favorites. |
| Close | Return to the single row of controls. |
| Full-screen search | The panel occupies a corner and covered pixels remain unobserved. |

The dedicated Android 12 check observed OCR continuing while the details were open.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Display and OCR responsibilities

| Topic | Behavior |
|---|---|
| RunHud | Keep the control surface and update button state and the detail area. |
| FloatingController | Keep both on-screen windows and choose placement with less overlap near protected regions. |
| OCR mask | Exclude the actual overlay bounds from recognition so the widget’s own words do not match. |

Covered pixels are not treated as confirmed absence.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Evidence and scope

| Topic | Behavior |
|---|---|
| Input | Actual Android 12 test touches to start, pause, resume and stop, and to expand and collapse details. |
| Frame sampling | 156 collapsed-panel frames with zero position, visibility or opacity changes. |
| Complete test | 10 OCR captures and one OCR-triggered tap after text appeared. |
| Regression | 136 unit tests, 39 Android 12 instrumentation tests and lint passed in the producer record. |

A full-screen capture cannot observe pixels under the on-screen controls. The 156-frame observation covers the collapsed panel. [Original report](../../42차/검증_결과.md).
