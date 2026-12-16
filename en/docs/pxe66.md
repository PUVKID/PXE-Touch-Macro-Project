# PXE Revision 66 · 6.6.0

[한국어](../../66차/README.md) · [Validation](../../66차/검증_결과.md) · [Changes since Revision 65](../../66차/직전비교.md) · [Source](../../66차/source/)

**Find products by title or by a registered photo. Process the remaining unsaved matches on the same screen before refreshing.**

| Reading level | Focus |
| --- | --- |
| [LEVEL 1 · Beginner](#user-content-reading-level-1) | Add photos and choose how to search |
| [LEVEL 2 · Explorer](#user-content-reading-level-2) | Priority and repeat settings |
| [LEVEL 3 · Practitioner](#user-content-reading-level-3) | Two products processed in sequence |
| [LEVEL 4 · Advanced](#user-content-reading-level-4) | Image matching, tiny text, and capture timing |
| [LEVEL 5 · Expert](#user-content-reading-level-5) | Measurements and test limits |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

Add up to **six** photos from the device. The first import enables **Text or photo**. Registered photos stay in the app’s local storage.

| Mode | What the list search uses |
| --- | --- |
| Text only | Product titles matching a configured phrase |
| Text or photo | A matching title or a thumbnail matching a registered photo |
| Photo only | Thumbnails matching a registered photo |

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

Text candidates are checked before photo candidates at the same priority. Matches found by photo use the **default macro and repeat count**.

| Situation | Behavior |
| --- | --- |
| A card is already saved | Leave its heart alone and check the next priority |
| Repeats end on an unsaved product | Return to the list, confirm the same card and an empty heart, and tap once |
| Text or photo mode has saving enabled and the same screen still contains another unsaved match | Search again from priority 1 |
| The current screen has no remaining match | Apply the configured refresh delay |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

| Test scenario | Observed behavior |
| --- | --- |
| One text match and one photo match on the same screen | Ran 15 repetitions on each and saved both cards with zero intervening refreshes |
| The matching card moved on return | Reidentified the card and tapped its heart only |
| A small thumbnail appeared beside a distractor | Found the smaller matching thumbnail and skipped the distractor |

[Synthetic photo tests](../../66차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ProductPhoto66Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

| Implementation | Behavior |
| --- | --- |
| [Photo import](../../66차/source/app/src/main/java/kr/yunseok/touchmacro/ProductPhotos.java) and [Rust matching](../../66차/source/android-native/src/photo.rs) | Stores an app-local PNG and compares it against thumbnail candidates in a capture |
| [OCR search](../../66차/source/app/src/main/java/kr/yunseok/touchmacro/OcrSearchIndex.java) and [input preparation](../../66차/source/app/src/main/java/kr/yunseok/touchmacro/OcrInput.java) | Retries small text at different scales and interpolation settings, and compares aligned text split across two lines |
| [List execution](../../66차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) and [Rust heart detection](../../66차/source/android-native/src/lib.rs) | Rechecks the card’s image and text, then checks the heart’s window boundaries and overlay overlap |
| [Capture pacing](../../66차/source/app/src/main/java/kr/yunseok/touchmacro/CapturePacer.java) | Android 11 starts at 1,040 ms. A rejection doubles the wait and sets a 1,100 ms response-based floor |

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

| Test | Result |
| --- | --- |
| Android 11 cycle from priority-6 detection through 15 repetitions, return, and one save | Median of **21.79 s** in Revision 64 (3 runs), **22.29 s** in Revision 65 (2 runs), and **20.52 s** in Revision 66 (3 runs) on the same 720×1280 synthetic setup |
| Tiny text at 8, 9, 10, 12, and 14 px | **128/130** on both Android 11 and 12. Each environment recognized 104/104 at the four larger sizes and 24/26 at 8 px |
| Separate small-script fixture | **60/60** |
| Build and regression | **138** unit tests, **33** Android test executions, lint, matching signing identity, and ARM64 and x86_64 JNI |

The test environments covered 720×1280, 1080×2280, and 1440×3120 at 560 dpi for the high-resolution test. Physical Galaxy devices and the seller app on BlueStacks were outside this validation. [Validation details in Korean](../../66차/검증_결과.md)
