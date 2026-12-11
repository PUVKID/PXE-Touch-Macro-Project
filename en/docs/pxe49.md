# PXE 49 · Detection screen and run timing

[한국어](../../49%EC%B0%A8/상세설명.md) · [Test results](../../49%EC%B0%A8/검증_결과.md) · [Source comparison](../../docs/changes/pxe49.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Prepare a run

| Topic | Behavior |
| --- | --- |
| Target text | Choose the text to detect from the home card. |
| Search area | Open the region editor in the same card. |
| Run | Check the repeat count for a normal run. Continuous detection continues until you stop it. |

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Read the floating controls

| Topic | Behavior |
| --- | --- |
| Details | Scroll the expanded details while the controls stay visible. Move the widget if it covers another target. |
| Progress | Read the completed repetitions and the configured count. |
| Most recent match | Check when the target text was last recognized. |
| Wait | Read the configured wait or time until the next refresh. |

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Compare completed runs

| Topic | Behavior |
| --- | --- |
| Recent runs | See the median and range of at most five completed runs. |
| Saved settings | The old one-minute setting no longer stops the run. Pause, resume, and stop worked after 62 seconds. |
| Last completed run | Check active time, OCR, capture, and configured wait. |
| Appearance | Use the light or dark theme and scroll shortcut labels horizontally where needed. |

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Trace the implementation

| Topic | Behavior |
| --- | --- |
| MainActivity | Groups target text, detected regions and macro settings, with secondary options folded. |
| Time limit | The former app-wide run limit and the internal 30-minute stop were removed. The timed check covered 62 seconds. |
| RunHud | Displays progress, state, recovery elapsed time, and last recognition. |
| ExecutionMetrics | Includes completed runs in recent timing summaries and excludes pauses from active time. |

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Read the device evidence

| Check | Android 12 emulator |
| --- | --- |
| Reproduction | With the original widget expanded, the first target was obscured and no tap occurred within six seconds. |
| New layout | Three runs of 15 OCR taps with expanded details. Entry to tap 15 took 16.345, 16.450 and 16.439 seconds. |
| Visibility | No missing widget frames across 3,093 sampled frames. |
| Regression | 136 unit tests and 18 Android checks passed, plus the three expanded runs. One ML Kit timer interruption occurred in a separate multi-text test. Eight checks passed on the same APK on retry. |
| Earlier baseline | Before this fix, five default-state runs per version had medians of 17.681 s on 48 and 16.074 s on 49 from entry to tap 15. |

[Expanded-widget measurements](../../49차/펼친_위젯_15회.json) · [Verification report](../../49차/검증_결과.md)
