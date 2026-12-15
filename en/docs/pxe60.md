# PXE Revision 60 · 6.0.0

[한국어](../../60차/README.md) · [Tests](../../60차/검증_결과.md) · [Comparison](../../60차/직전비교.md) · [Source](../../60차/source/)

**Skip products already on the wishlist.** After a new candidate completes the configured repeats, the app rechecks its heart before marking it.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | Filled and outlined hearts |
| [LEVEL 2](#user-content-reading-level-2) | What each state does |
| [LEVEL 3](#user-content-reading-level-3) | Settings and the synthetic test |
| [LEVEL 4](#user-content-reading-level-4) | OCR bounds and input revalidation |
| [LEVEL 5](#user-content-reading-level-5) | Test results and measurement limits |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

Two products with the same title can have different wishlist states. A red heart in the detail view identifies one to skip.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Heart state | Behavior |
| --- | --- |
| Filled red | Returns to the list and checks the next candidate |
| Outline | Finishes the configured repeats, checks again, then taps once if the heart is still outlined |
| Unclear | Holds the heart tap and displays a reason |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Enable **Skip wishlisted products** (찜한 상품 건너뛰기) in advanced detection settings. This mode requires tapping the detected text to enter the detail view. Select either wishlist or link-based duplicate checks. In the [synthetic test](../../60차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Wishlist60Test.java), the second candidate ran 15 taps and received one wishlist tap. Both candidates were skipped when detection restarted.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[MacroService](../../60차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) looks for the wishlist label in Android accessibility data and falls back to OCR when necessary. It searches for the heart to the left of the label. [OcrNative](../../60차/source/app/src/main/java/kr/yunseok/touchmacro/OcrNative.java) calls [Rust JNI](../../60차/source/android-native/src/lib.rs) to distinguish a heart outline from a filled heart. The service revalidates the window and control before dispatch and checks the red fill after the tap.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The build record shows **138 unit tests** and **11 instrumented Android tests**, lint, signature verification, and ARM64 and x86_64 JNI checks. In three runs per revision on the same Android 12 fixture with button accessibility metadata hidden, the median for 15 OCR taps through the Back event changed from **17.896 s to 14.715 s**. The physical device and actual product app were outside the test. [Measurements](../../60차/직전비교.md)

Copy the required typeface from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../60차/source/빌드방법.txt).
