# PXE Revision 59 · 5.9.0

[한국어](../../59차/README.md) · [Tests](../../59차/검증_결과.md) · [Comparison](../../59차/직전비교.md) · [Source](../../59차/source/)

**Distinguish products that share the same search term.** Once a product link has been completed, the app returns to the list and checks another candidate.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | Products with identical visible text |
| [LEVEL 2](#user-content-reading-level-2) | New, completed, and invalid links |
| [LEVEL 3](#user-content-reading-level-3) | Setting and fixture flow |
| [LEVEL 4](#user-content-reading-level-4) | Clipboard checks and local history |
| [LEVEL 5](#user-content-reading-level-5) | Tests and measurement limits |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

When two products carry the same label, the link copied from their details can tell them apart.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Link result | Behavior |
| --- | --- |
| A new product link | Runs the configured macro |
| A completed product link | Returns to the list and checks the next candidate |
| Invalid or stale clipboard data | Holds the macro for that product |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Enable **Share and verify links to prevent duplicates** in detection settings. The local fixture performed the detail scroll, Share action, and link copy using the system clipboard. It exercised two different links under the same label and skipped a completed link after stopping and restarting detection. The toggle was also saved in both states. [Synthetic fixture screenshot](../../59차/화면/59_product_fixture.png)

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[ProductClipboardActivity](../../59차/source/app/src/main/java/kr/yunseok/touchmacro/ProductClipboardActivity.java) checks that the copied value is fresh. [ProductLinks](../../59차/source/app/src/main/java/kr/yunseok/touchmacro/ProductLinks.java) retains product-identifying path and query data during normalization and removes utm_*, gclid, and fbclid tracking parameters. Local SQLite stores the target app’s package name and the SHA-256 of the normalized product link in separate columns. The Android clipboard can still retain the copied text. [Rust](../../59차/source/android-native/src/lib.rs) supplies the freshness and next-candidate checks.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The build passed **137 unit tests**, lint, and signature checks. The Android 12 emulator passed **49 instrumented tests**. The OCR run recorded 15 taps, one Back action, and **zero missing widget frames out of 929**. The single regular OCR run completed in 16.484 s. The real product app and physical devices were outside this test. The revision has no records from which to backfill older completions.

Copy the required typeface from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../59차/source/빌드방법.txt).
