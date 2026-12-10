# PXE 49 · Detection screen and run timing

[한국어](../../49%EC%B0%A8/상세설명.md) · [Test results](../../49%EC%B0%A8/검증_결과.md) · [Source comparison](../../docs/changes/pxe49.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Prepare a run

| Topic | Behavior |
| --- | --- |
| Target text | Choose the text to detect from the home card. |
| Search area | Open the region editor in the same card. |
| Run | Check the macro and repeat count before starting. |

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Read the floating controls

| Topic | Behavior |
| --- | --- |
| Progress | Read the completed repetitions and the configured count. |
| Most recent match | Check when the target text was last recognized. |
| Wait | Read the configured wait or time until the next refresh. |

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Compare completed runs

| Topic | Behavior |
| --- | --- |
| Recent runs | See the median and range of at most five completed runs. |
| Last completed run | Check active time, OCR, capture, and configured wait. |
| Appearance | Use the light or dark theme and scroll shortcut labels horizontally where needed. |

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Trace the implementation

| Topic | Behavior |
| --- | --- |
| MainActivity | Groups target text, detected regions and macro settings, with secondary options folded. |
| RunHud | Displays progress, state, recovery elapsed time, and last recognition. |
| ExecutionMetrics | Includes completed runs in recent timing summaries and excludes pauses from active time. |

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Read the device evidence

| Topic | Behavior |
| --- | --- |
| Scope | Dedicated Android 12 emulator, five runs per version and 15 OCR taps per run. |
| Median | Entry to tap 15: 17.681 s on 48 and 16.074 s on 49. |
| Caveat | The initially expanded widget state failed the speed precheck. The report describes the default-state recheck and the display sizes tested. |
| Regression | 136 unit tests, 44 device tests, and lint passed. The existing OCR, scroll and macro paths remain in place. |
