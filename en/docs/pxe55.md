# PXE revision 55 · 5.5.0

[한국어](../../55차/README.md) · [Test results](../../55차/검증_결과.md) · [Comparison with revision 54](../../55차/직전비교.md) · [Source](../../55차/source/)

The current and total counts in the progress overlay use fixed-width glyphs on a shared baseline, with the slash fixed at the center.

| Reading level | Topic |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | What changes on screen |
| [LEVEL 2](#user-content-reading-level-2) | The two number columns |
| [LEVEL 3](#user-content-reading-level-3) | How to check the display |
| [LEVEL 4](#user-content-reading-level-4) | Android rendering and Rust layout |
| [LEVEL 5](#user-content-reading-level-5) | Evidence and measurement scope |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

At `1/2`, the slash stays centered in both the [compact](../../55차/화면/55_1of2_compact.png) and [expanded](../../55차/화면/55_1of2_expanded.png) overlay. The numbers share one baseline as they gain digits.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

The count appears on the left and the total on the right. Both columns reserve the width required by the wider number. If the available width or height is too small, the font scales uniformly.

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Start a two-repeat run and compare the compact and expanded overlay at `1/2`. The small portrait case was checked at 720×1280 with 160% system font size. [Test results](../../55차/검증_결과.md) list the other rendered counter values.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

`RunHud` uses `RepeatCounter` to measure and draw the monospace glyphs. `HudViewport.counterScale` calls the Rust JNI implementation on ARM64 and x86_64. It derives a symmetric width from the larger digit column and returns a uniform scale. A Java fallback uses the same formula if native loading fails.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

Evidence records 137 unit tests, 37 Android tests and lint passing. The first OCR trial stopped on the emulator. A repeat with the same APK recorded 15 taps, one back action and no missing overlay in 817 frames. The [previous-revision comparison](../../55차/직전비교.md) records single emulator runs and the scope of the measurements. Real-device duration was not measured.
