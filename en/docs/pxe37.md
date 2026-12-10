# PXE round 37 · OCR timeout and gesture recovery

[한국어](../../37차/상세설명.md) · [Source](../../37차/source/) · [Comparison](../../37차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### When the screen is covered

| Topic | Behavior |
|---|---|
| Covered target | Wait for the screen area to become visible and read the text again. |
| Manual input | Continue the macro when an Android gesture cancellation is recoverable. |

The log records any cancelled automated gesture.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### When the timer runs

| Topic | Behavior |
|---|---|
| PXE widget | Use the earlier brief transparency handling for overlapping progress and shortcut windows. |
| Remaining cover | Wait while the region is unobservable. A covered area is not counted as an absence. |
| Visible area | With no cover, the configured text timeout and branch still apply. |

The overall execution limit continues to apply during occlusion.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### What happens after cancellation

| Topic | Behavior |
|---|---|
| Cancelled touch | Do not resend an action the OS might already have partly delivered. Proceed to the next eligible step. |
| Cancelled refresh | Keep the refresh gate in place and do not record completion. |
| Stop or disconnect | Run the existing stop and cleanup path. |

The behavior is for recoverable cancellation. Delivery refusal and permission errors are handled separately.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Implementation boundaries

| Topic | Behavior |
|---|---|
| Timeout accounting | Exclude occluded frames and time spent waiting for cover to clear in both fixed and adaptive text waits. |
| Before touching | Wait for an observable frame and check the target again. |
| Cancellation callback | Distinguish cancellation from permission or delivery refusal and recheck the target app during detection. |

No guarantee is made that manual and automated touches can both succeed simultaneously.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Validation and limitations

| Topic | Behavior |
|---|---|
| Tests | 136 unit tests and 34 Android 12 emulator checks in the producer report. |
| Occlusion | An occlusion beyond the 0.7 s text limit cleared before a genuine OCR tap; validated with adaptive wait on and off. |
| Injected cancellation | The callback was injected and the next real touch succeeded. |
| Manual input | A separate real manual touch during a wait was followed by one automated touch. |

Physical overlap of a real user touch with automated input was not measured on the Note10+. [Original report](../../37차/검증_결과.md).
