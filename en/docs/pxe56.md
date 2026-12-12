# PXE Revision 56 · 5.6.0

[한국어](../../56차/README.md) · [Test results](../../56차/검증_결과.md) · [Comparison](../../56차/직전비교.md) · [Source](../../56차/source/)

The repeat widget fills its bar up to the **confirmed completed count**. The outline flashes twice when a run succeeds. The bar and outline turn red during recovery or execution failure.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | What appears on screen |
| [LEVEL 2](#user-content-reading-level-2) | Waiting, pause, success and errors |
| [LEVEL 3](#user-content-reading-level-3) | How to check the widget |
| [LEVEL 4](#user-content-reading-level-4) | Android state and Rust interpolation |
| [LEVEL 5](#user-content-reading-level-5) | Tests and measurement limits |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

The bar shows how much of a scheduled repeat run has finished. It moves as each completion is confirmed. For an unlimited run, the bar is visible only when a problem occurs.

| Running | Completed | Error |
| :---: | :---: | :---: |
| [Progress](../../56차/화면/56_progress_run.png) | [Outline flash](../../56차/화면/56_progress_completed.png) | [Error color](../../56차/화면/56_progress_error.png) |

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| State | Progress bar behavior |
| --- | --- |
| A repeat finishes | Moves to confirmed completions divided by planned repeats |
| Ordinary waiting or pause | Keeps its normal colors. A pause holds the current width. |
| The macro succeeds | Holds the completed width. With Android animations enabled, the outline alone flashes twice over 920 ms. |
| Screen capture, recognition or window lookup is recovering, or execution fails | Turns the bar and outline red |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Set a repeat count and start the run. Check the bar as the counter advances, pause partway through a transition, then resume and watch the outline at completion. The [test results](../../56차/검증_결과.md) cover failures, compact screens, large text and landscape.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[RunHud](../../56차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java) sends counts and run state to [RepeatProgress](../../56차/source/app/src/main/java/kr/yunseok/touchmacro/RepeatProgress.java). [HudViewport](../../56차/source/app/src/main/java/kr/yunseok/touchmacro/HudViewport.java) calls the [Rust](../../56차/source/android-native/src/lib.rs) curve `t²(3−2t)`. The Java fallback evaluates the same curve. The fill transition lasts 170–540 ms, or updates immediately when Android animations are disabled.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The build passed **137 unit tests**, lint and APK signature verification. The Android 12 emulator passed **40 instrumented tests**. The OCR run recorded 15 taps, one Back action and zero missing widget frames out of 840. The single measured completion took 14.557 s, compared with 13.822 s in the prior revision on the same emulator. Physical-device timing was outside this test.

Copy `app/src/main/res/font/nanum_gothic_bold.ttf` from the [previously reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same path in this revision. Set `PXE_GRADLE` to Gradle 8.13 as described in the [build notes](../../56차/source/빌드방법.txt).
