# PXE Revision 57 · 5.7.0

[한국어](../../57차/README.md) · [Test results](../../57차/검증_결과.md) · [Comparison](../../57차/직전비교.md) · [Source](../../57차/source/)

**Assign a saved macro to each search term.** Within one detection profile, a matched term can run its assigned macro or fall back to the profile's default.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | What happens when a term appears |
| [LEVEL 2](#user-content-reading-level-2) | How the app picks a macro |
| [LEVEL 3](#user-content-reading-level-3) | How to set up and check the behavior |
| [LEVEL 4](#user-content-reading-level-4) | How routing and widget drawing work |
| [LEVEL 5](#user-content-reading-level-5) | Compatibility and test results |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

Different search terms can trigger different button taps. Terms with no assignment use the profile default. [Per-term settings](../../57차/화면/57_word_macros.png)

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Situation | Behavior |
| --- | --- |
| A saved macro is assigned | Runs that macro when its term is selected |
| No assignment | Runs the profile default |
| A previously assigned macro was deleted | Prompts for a replacement before starting |
| Several terms match | Uses the existing region and term priority and duplicate protection |

The detection profile's repeat count applies to either route.

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

In detection settings, enable **Find any of several terms** (여러 글자 중 하나 찾기) and enter one term per line. Open the per-term assignment panel, assign a saved macro to one term and leave another at the default. Save the profile. In a controlled test screen, present each term and check that the expected button is tapped.

| Running | Completed | Error | Counter |
| :---: | :---: | :---: | :---: |
| [Teal-to-purple bar](../../57차/화면/57_progress_run.png) | [Completion outline](../../57차/화면/57_progress_completed.png) | [Red bar and outline](../../57차/화면/57_progress_error.png) | [Centered 1/2](../../57차/화면/57_1of2_compact.png) |

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[WatchConfig](../../57차/source/app/src/main/java/kr/yunseok/touchmacro/WatchConfig.java) serializes the assignments. [WatchStore](../../57차/source/app/src/main/java/kr/yunseok/touchmacro/WatchStore.java) resolves the routes before execution and prepares each named macro once per run. [MacroService](../../57차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) applies the route for the selected search term within the existing detection order.

Android draws the gradients in [RepeatProgress](../../57차/source/app/src/main/java/kr/yunseok/touchmacro/RepeatProgress.java). Rust interpolates the completion outline color, with a Java fallback. The completion flash follows Android's animation setting. [RepeatCounter](../../57차/source/app/src/main/java/kr/yunseok/touchmacro/RepeatCounter.java) accounts for glyph ink bounds on either side of the centered slash.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The tests covered saving and clearing assignments, loading existing profiles, reordering and removing terms, and both assigned and default taps. The build passed **137 unit tests**, lint and signature verification. The Android 12 emulator passed **44 instrumented tests**. The OCR run recorded **15 taps, one Back action and zero missing frames out of 927**. Completion was 16.409 s in one emulator run. [Test results](../../57차/검증_결과.md) · [Measurement comparison](../../57차/직전비교.md)

Copy the required `app/src/main/res/font/nanum_gothic_bold.ttf` from the [reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same path in this revision. Set `PXE_GRADLE` to Gradle 8.13 as described in the [build notes](../../57차/source/빌드방법.txt).
