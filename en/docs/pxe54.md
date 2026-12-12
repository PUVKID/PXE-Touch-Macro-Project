# PXE 54 · 5.4.0

[한국어](../../54차/README.md) · [Verification](../../54차/검증_결과.md) · [Comparison](../../54차/직전비교.md) · [Build notes](../../54차/source/빌드방법.txt)

The expanded widget keeps **Change text** at the bottom and lets the progress details and shortcuts scroll above it.

| Level | Topic |
| --- | --- |
| [LEVEL 1](#reading-level-1) | What changed on screen |
| [LEVEL 2](#reading-level-2) | Widget regions |
| [LEVEL 3](#reading-level-3) | Controls and checks |
| [LEVEL 4](#reading-level-4) | Layout boundary and implementation |
| [LEVEL 5](#reading-level-5) | Evidence and scope |

<a name="reading-level-1"></a>

## LEVEL 1 · What changed on screen

Expand the widget to see the run details. The text-edit action stays at the bottom when you scroll the details.

<a name="reading-level-2"></a>

## LEVEL 2 · Widget regions

Run controls sit at the top. The details and shortcuts use the scrollable middle area. Placement avoids the space taken by the system bars and display cutout.

<a name="reading-level-3"></a>

## LEVEL 3 · Controls and checks

Expand the widget, scroll the middle, and open **Change text**. Confirm that the edit action can be cancelled or applied. The reported tests also exercise collapse and expand, start, pause and stop, at both portrait and landscape sizes.

<a name="reading-level-4"></a>

## LEVEL 4 · Implementation

RunHud separates the top controls, the scrolling content and the footer. HudViewport measures the available widget area. The Android Rust library includes the widget measurement JNI entry point for ARM64 and x86_64.

<a name="reading-level-5"></a>

## LEVEL 5 · Evidence and scope

| Check | Android 12 emulator |
| --- | --- |
| Default portrait | 1080×2280 |
| Small portrait | 720×1280 with font scale 160% |
| Landscape | 1280×720 with font scale 130% |
| Expanded-widget OCR | 1 entry, 15 taps and 1 Back action. No missing widget in 996 observed frames. |
| Reported test results | 137 unit tests, 33 Android checks and lint passed. |

The run measurements, source changes and limitations are in the [comparison](../../54차/직전비교.md). Physical-device and long-duration performance were outside the measured scope.
