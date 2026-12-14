# PXE Revision 58 · 5.8.0

[한국어](../../58차/README.md) · [Test results](../../58차/검증_결과.md) · [Comparison](../../58차/직전비교.md) · [Source](../../58차/source/)

**Set a total repeat count for each search term.** Two terms can use the same saved macro and still run it a different number of times.

| Reading level | What it covers |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | Repeating the same macro different numbers of times |
| [LEVEL 2](#user-content-reading-level-2) | Overrides and the shared default |
| [LEVEL 3](#user-content-reading-level-3) | Settings and a live tap check |
| [LEVEL 4](#user-content-reading-level-4) | Stored settings and Rust count selection |
| [LEVEL 5](#user-content-reading-level-5) | Tests and measurement limits |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

One term can run the selected macro three times and another can run it twice. At completion, the widget displays the actual count as 3/3 or 2/2.

<a name="reading-level-2"></a>

## LEVEL 2 · Explorer

| Per-term setting | Total repetitions |
| --- | --- |
| A whole number from 1 to 100,000 | The count assigned to the matched term |
| Blank | The detection profile's shared default |
| Profile saved in an earlier version | The shared default if there is no per-term value |

<a name="reading-level-3"></a>

## LEVEL 3 · Practitioner

Enable **Find any of several terms** (여러 글자 중 하나 찾기) in detection settings and enter one term per line. Open the per-term macro panel. Enter 3 for one term, leave another blank, set the shared default to 2 and save the profile. Present each term on a controlled test screen and check the tap count and final widget count. The [settings screenshot](../../58차/화면/58_word_repeats.png) shows an example value of 7.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

[WatchConfig](../../58차/source/app/src/main/java/kr/yunseok/touchmacro/WatchConfig.java) stores the override under a normalized search term. [WatchStore](../../58차/source/app/src/main/java/kr/yunseok/touchmacro/WatchStore.java) reuses each saved macro definition while carrying per-term counts in separate execution plans. [WatchRepetitions](../../58차/source/app/src/main/java/kr/yunseok/touchmacro/WatchRepetitions.java) calls the [Rust](../../58차/source/android-native/src/lib.rs) selector through JNI. Zero represents a blank override, and Java applies the same rule when the native library is unavailable.

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The build passed **137 unit tests**, lint and APK signature verification. The Android 12 emulator passed **46 instrumented tests**. The OCR run recorded **15 taps, one Back action and zero missing widget frames out of 913**. The first widget-control test stopped with an emulator ML Kit timer issue and passed when the same APK was retested. Completion took 15.821 s in a single emulator run. [Test results](../../58차/검증_결과.md) · [Measurement comparison](../../58차/직전비교.md)

Copy the required `app/src/main/res/font/nanum_gothic_bold.ttf` from the [previously reviewed source](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source) to the same path in this revision. Set `PXE_GRADLE` to Gradle 8.13 as described in the [build notes](../../58차/source/빌드방법.txt).
