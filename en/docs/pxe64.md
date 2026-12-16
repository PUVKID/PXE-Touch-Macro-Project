# PXE Revision 64 · 6.4.0

[한국어](../../64차/README.md) · [Tests](../../64차/검증_결과.md) · [Comparison](../../64차/직전비교.md) · [Source](../../64차/source/)

**Read small text in six priority boxes and recheck ranked evidence before dispatch.**

| Level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | Small text and search priority |
| [LEVEL 2](#user-content-reading-level-2) | When the app checks again |
| [LEVEL 3](#user-content-reading-level-3) | Small-text and window tests |
| [LEVEL 4](#user-content-reading-level-4) | Tile ownership and Rust checks |
| [LEVEL 5](#user-content-reading-level-5) | Recorded results and scope |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

Nearby search areas can contain small text while keeping their configured ranking. If the target window changes after recognition, PXE holds the tap.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Situation | Behavior |
| --- | --- |
| A candidate appears with immediate tapping disabled | Rechecks the highest priority through the first candidate on a fresh capture |
| No candidate appears | Changes tile order on the next detection and can use the union crop afterward |
| A glyph or earlier evidence changes | Keeps OCR reconfirmation |
| Window changes or input is canceled | Holds the stale-coordinate tap |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

The synthetic fixture used Korean, English, digits and symbols at 8–14px on light and dark backgrounds. Tests covered all six priorities, a higher-priority candidate appearing during reconfirmation, and a new window in the same app. [Small-text tests](../../64차/source/app/src/androidTest/java/kr/yunseok/touchmacro/PriorityTiny64Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[OcrInput](../../64차/source/app/src/main/java/kr/yunseok/touchmacro/OcrInput.java) binds each OCR result to its original search box. Compact regions prefer 4× scaling. On Android 11, compact light boxes at most 22px high are capped at 3.25×. [MacroService](../../64차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) carries the window ID and generation from recognition to dispatch. [Rust JNI](../../64차/source/android-native/src/lib.rs) compares glyph and earlier-ranking evidence on a fresh capture. A matching, current detection capture can also supply the wishlist check.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The release record reports **138 unit tests**, **34 Android instrumented tests**, lint, signature verification, and ARM64 and x86_64 JNI. The synthetic 15-tap and Back test with button metadata hidden had a median of **26.318 s → 18.706 s** and **31 → 18 OCR calls**. The real account and physical devices were outside the test. [Comparison](../../64차/직전비교.md)

Copy the required font from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../64차/source/빌드방법.txt).
