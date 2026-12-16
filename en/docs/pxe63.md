# PXE Revision 63 · 6.3.0

[한국어](../../63차/README.md) · [Tests](../../63차/검증_결과.md) · [Comparison](../../63차/직전비교.md) · [Source](../../63차/source/)

**Find the same product card after it changes rows or columns.** PXE checks the relocated card before tapping its wishlist heart once.

| Level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | When a card moves |
| [LEVEL 2](#user-content-reading-level-2) | Tap and skip conditions |
| [LEVEL 3](#user-content-reading-level-3) | Synthetic Android test |
| [LEVEL 4](#user-content-reading-level-4) | Rust matching and translated position |
| [LEVEL 5](#user-content-reading-level-5) | Results and test scope |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

A product can move when the list reappears. The app looks for the original card at its new position before marking it.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Situation | Behavior |
| --- | --- |
| A delayed list shows the same card with an outlined heart | Taps the heart once at the new position |
| Card is obscured or several matching candidates remain | Holds the wishlist tap |
| Card is already saved or input was canceled | Skips the wishlist tap |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

The [synthetic list test](../../63차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ListWishlist61Test.java) delayed the return and moved the card both horizontally and vertically. The run produced 15 macro taps, then one tap on that product’s heart and zero on another product.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[MacroService](../../63차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) keeps a pixel patch from the image, price and title area. [Rust JNI](../../63차/source/android-native/src/lib.rs) searches the returned capture for the patch. The app translates the heart location by the same offset and checks the target window and overlay before dispatch.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The release record shows **138 unit tests**, **14 Android instrumented tests**, lint and signature checks, plus ARM64 and x86_64 JNI. Static checks on private screenshots changed from **5/9 to 9/9**. Tap tests used synthetic lists on isolated emulators. The real product account and physical devices were outside the test. [Test details](../../63차/검증_결과.md)

Copy the required font from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same relative path and follow the [build notes](../../63차/source/빌드방법.txt).
