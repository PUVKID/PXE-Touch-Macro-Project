# PXE Revision 61 · 6.1.0

[한국어](../../61차/README.md) · [Tests](../../61차/검증_결과.md) · [Comparison](../../61차/직전비교.md) · [Source](../../61차/source/)

**Read the circular heart on the right side of the product detail view.** Products already on the wishlist are skipped. A newly completed product is checked again before the app taps its heart.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | Wishlist status in the detail view |
| [LEVEL 2](#user-content-reading-level-2) | Outcomes by heart state |
| [LEVEL 3](#user-content-reading-level-3) | Settings and profile migration |
| [LEVEL 4](#user-content-reading-level-4) | Shape detection, capture, and OCR |
| [LEVEL 5](#user-content-reading-level-5) | Results and test scope |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

Two products may share a title. The app checks the wishlist mark associated with the detail title and ignores hearts shown on list thumbnails.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Heart state | Behavior |
| --- | --- |
| Filled red | Skips the candidate |
| Outline | Completes the configured repeats. Taps the heart once if a fresh check still shows an outline. |
| Uncertain position or state | Holds the wishlist tap |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Use **Skip wishlisted products** in detection settings. A saved profile with the former link check enabled migrates to the wishlist check. Saved repeat counts, delays, and detection settings are read as before. The share and URL-copy controls, clipboard lookup, and link-history implementation were removed in this revision.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[MacroService](../../61차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) prioritizes the right-side circle associated with the detail title, with the label-adjacent heart check as a fallback. [Rust JNI](../../61차/source/android-native/src/lib.rs) classifies pixels once before comparing shape and fill. OCR buffers are reused within their lifetime. The final tap may skip its extra OCR check only when a fresh capture confirms an unchanged region. No run in the reported timing comparison met that condition.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The build record shows **138 unit tests**, **16 instrumented Android tests**, lint, signature checks, and ARM64 and x86_64 JNI checks. In three emulator runs per revision, the median time through the Back event was **16.335 s → 13.360 s**. Physical devices and the actual product app were outside the test. [Measurements](../../61차/직전비교.md)

Copy the required typeface from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../61차/source/빌드방법.txt). The published build script uses the 6.1.0 output filename.
