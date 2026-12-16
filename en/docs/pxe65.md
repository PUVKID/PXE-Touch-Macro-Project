# PXE Revision 65 · 6.5.0

[한국어](../../65차/README.md) · [Tests](../../65차/검증_결과.md) · [Comparison](../../65차/직전비교.md) · [Source](../../65차/source/)

**Continue to the next candidate after a saved card and restart the search from priority 1.**

| Level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | Already-wishlisted cards |
| [LEVEL 2](#user-content-reading-level-2) | When the heart is tapped |
| [LEVEL 3](#user-content-reading-level-3) | Priority cycle and shifted-card test |
| [LEVEL 4](#user-content-reading-level-4) | Rust contour checks and capture pacing |
| [LEVEL 5](#user-content-reading-level-5) | Recorded results and limits |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

PXE skips the saved card and checks the remaining priorities. After reaching the end, it checks from priority 1 again and returns to the configured refresh interval if no new candidate appears.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| State | Behavior |
| --- | --- |
| Red or pale-pink filled heart | Leaves the saved state in place |
| The same card returns with an empty outline | Taps its heart once |
| The card changes or the match is uncertain | Holds the tap |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

The synthetic test skipped saved cards through priority 3 and checked again from priority 1 before returning to refresh. Another test entered at priority 6, completed 15 actions, and tapped the matching card once after it shifted columns. [Synthetic list test](../../65차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ListWishlist61Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[MacroService](../../65차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) rechecks the card’s image and text region after returning. [Rust JNI](../../65차/source/android-native/src/lib.rs) rejects candidates that cannot reach the contour score and reuses precomputed brightness maxima. On successful Android 11 captures, [CapturePacer](../../65차/source/app/src/main/java/kr/yunseok/touchmacro/CapturePacer.java) can count up to 80 ms of callback time already elapsed.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The release record reports **138 unit tests**, **17 Android instrumented runs**, lint, signature verification, and ARM64 and x86_64 JNI. Android 11’s complete cycle did not get faster in this sample. Physical Galaxy phones and the real sales app in BlueStacks were outside the test. [Measurements](../../65차/직전비교.md)

Copy the required font from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../65차/source/빌드방법.txt).
