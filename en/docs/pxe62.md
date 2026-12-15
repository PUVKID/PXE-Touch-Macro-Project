# PXE Revision 62 · 6.2.0

[한국어](../../62차/README.md) · [Tests](../../62차/검증_결과.md) · [Comparison](../../62차/직전비교.md) · [Source](../../62차/source/)

**Check the wishlist from the list, then mark the same card after the repeat run.** A card with a red heart is skipped before opening the detail view.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | From the list to the details and back |
| [LEVEL 2](#user-content-reading-level-2) | How each card state is handled |
| [LEVEL 3](#user-content-reading-level-3) | Settings and the synthetic fixture |
| [LEVEL 4](#user-content-reading-level-4) | Matching the card and return handling |
| [LEVEL 5](#user-content-reading-level-5) | Tests and scope |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

A card with an outlined heart can start the configured repeats. When the run returns to the list, the app checks the original card before tapping its heart once.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Situation | Behavior |
| --- | --- |
| A red heart in the list | Skips the card before opening it |
| All repeats completed | Returns to the list and rechecks the original card |
| Card changed, became obscured, or input was canceled | Skips the wishlist tap and continues detection |
| The macro already returned to the list | Sends no extra Back event |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Enable **Skip wishlisted products** in detection settings. The [synthetic Android 12 test](../../62차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ListWishlist61Test.java) used a three-column list. It skipped a saved card, ran 15 taps for the next card, and tapped that card's heart once after returning.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[MacroService](../../62차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) keeps a pixel patch covering the image, price and title areas along with the heart position. It calls [Rust JNI](../../62차/source/android-native/src/lib.rs) to compare the card pixels and read the heart again after returning. It checks for overlap and window changes. An inconclusive result after the tap does not cause a second tap.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The release record shows **138 unit tests**, **7 instrumented Android tests**, lint, signature checks and JNI in both ARM64 and x86_64. Nine static pixel checks used a private attachment. All tap tests used the synthetic emulator fixture. Physical devices and the real product account were outside the test.

Copy the required font from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../62차/source/빌드방법.txt).
