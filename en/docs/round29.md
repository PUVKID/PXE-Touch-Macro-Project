<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="../../README.md">한국어 홈</a> &nbsp; · &nbsp; <a href="round29.md">English</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=en#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=en%2Fdocs%2Fround29.md"><strong>Open explorer ↗</strong></a></p>
<p align="center"><a href="#reading-level-1"><img src="../../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="#reading-level-2"><img src="../../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="#reading-level-3"><img src="../../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="#reading-level-4"><img src="../../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="#reading-level-5"><img src="../../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE Revision 29 · 2.9.0

[한국어](../../docs/versions/29차.md) · [Project](../README.md) · [Full source](../../29차/source) · [Full comparison](../../29차/28차대비_전체변경.diff)

**Revision 29 preserves the recognition engine, macro execution and neutral native interface of 28/2.8.6.**

The new APK has versionCode 29/name 2.9.0 and its own build/delivery paths.

This is a new package and fresh regression run, not a new recognition algorithm, AI model or extra OCR pass.

<a name="reading-level-1"></a>
<details>
<summary><strong>LEVEL 1 - Beginner · Install and run</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 1 · Install and run

**Install the universal APK over the existing app, retaining the same package ID and signing certificate.**

Android 11 or later and ARM64/x86_64 are supported.

Grant accessibility and overlay connections, type the exact target, mark up to six rectangles and select a recorded macro.

Set the whole-macro repeat count, entry/back delays, post-completion delay and refresh interval separately.

Preview recognition before starting.

| Area | Current contract | Evidence or limit |
| :---: | :--- | :--- |
| **Package** | 2.9.0/code 29, same ID/certificate | APK and two ZIPs delivered locally |
| **Recognition** | One original OCR / exact accessibility text | Image emoji and arbitrary OCR errors not universally supported |
| **Controls** | Pause/resume/stop in app/top; editable compact bottom widget | Existing saved macros and favorites retained |
| **Fresh checks** | 112 unit/lint 0/55device/four UI configurations | Controlled fixtures, not user-game or long-run claims |

The small bottom widget shows1/15. Drag it, expand its arrow to edit text or choose a horizontal favorite, and adjust opacity40–100% (default 95%).

Pause/resume/stop remain in the app and top controls, not the bottom widget.

A successful new target starts from the beginning; invalid input and cancellation preserve previous settings.

[Same level Korean](../../docs/versions/29차.md#user-content-reading-level-1) · [Same level revision 28](round28.md#user-content-reading-level-1) · [Current verification](../../29차/검증_결과.md) · [Package hashes](../../29차/파일정보.json)

</details>

<a name="reading-level-2"></a>
<details>
<summary><strong>LEVEL 2 - Explorer · Understand recognition and execution</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 2 · Understand recognition and execution

**Accessibility matching uses the entire actual node text, not contentDescription.**

Automatic mode tries image OCR if accessibility finds nothing.

Image OCR uses one original frame and a bundled Korean recognizer; bounded pixel gaps can restore a missing outer Korean boundary.

It preserves inner characters/case/spaces and does not invent new Latin or digit boundaries.

Adobe is different from ADOBE and 어도비. A standalone Adobe inside Adobe15 or AdobePro is rejected.

| Area | Current contract | Evidence or limit |
| :---: | :--- | :--- |
| **Package** | 2.9.0/code 29, same ID/certificate | APK and two ZIPs delivered locally |
| **Recognition** | One original OCR / exact accessibility text | Image emoji and arbitrary OCR errors not universally supported |
| **Controls** | Pause/resume/stop in app/top; editable compact bottom widget | Existing saved macros and favorites retained |
| **Fresh checks** | 112 unit/lint 0/55device/four UI configurations | Controlled fixtures, not user-game or long-run claims |

The watch flow checks configured areas in order, enters the match, repeats the selected macro, goes back and resumes detection.

Reappearance locks prevent duplicates according to the saved rule. An unreadable screen is not treated as confirmed absence.

Conditional/back/retry actions and waiting for text remain available.

[Same level Korean](../../docs/versions/29차.md#user-content-reading-level-2) · [Same level revision 28](round28.md#user-content-reading-level-2) · [Current verification](../../29차/검증_결과.md) · [Package hashes](../../29차/파일정보.json)

</details>

<a name="reading-level-3"></a>
<details>
<summary><strong>LEVEL 3 - Practitioner · Configure and check</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 3 · Configure and check

Recording,22 step types, tap/swipe/curve/multitouch/wait/back/branch/loops, action-level repeat and whole-sequence repeat retain their prior meanings.

Import/export and the saved schema are unchanged.

Favorites allow up to 30 unique targets, shared by text/watch tabs and the expanded bottom widget; they do not replace every text action in a macro.

| Area | Current contract | Evidence or limit |
| :---: | :--- | :--- |
| **Package** | 2.9.0/code 29, same ID/certificate | APK and two ZIPs delivered locally |
| **Recognition** | One original OCR / exact accessibility text | Image emoji and arbitrary OCR errors not universally supported |
| **Controls** | Pause/resume/stop in app/top; editable compact bottom widget | Existing saved macros and favorites retained |
| **Fresh checks** | 112 unit/lint 0/55device/four UI configurations | Controlled fixtures, not user-game or long-run claims |

Automatic downward movement remains22.5% of screen height in 0.9 seconds; pull-to-refresh keeps 45% in 0.9 seconds.

Recorded gestures keep saved coordinates/timing. Read the current package fingerprints and revision 29 verification report.

User BlueStacks, games and default ADB 5037 were not operated.

[Same level Korean](../../docs/versions/29차.md#user-content-reading-level-3) · [Same level revision 28](round28.md#user-content-reading-level-3) · [Current verification](../../29차/검증_결과.md) · [Package hashes](../../29차/파일정보.json)

</details>

<a name="reading-level-4"></a>
<details>
<summary><strong>LEVEL 4 - Advanced · Inspect implementation boundaries</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 4 · Inspect implementation boundaries

**All 63 app/src/main files,4,945,491 bytes, are byte-identical to revision 28.**

MacroService keeps one pending recognition query, generation checks, stale-result rejection and cancellable waits.

TextRules and OcrWordGeometry preserve exact candidates and fall back on uncertain mapping.

Ui/MainActivity/RunHud/FloatingController keep shared fonts, minimum touch targets, scrollable dialogs, measured action rows, compact progress and top controls.

| Area | Current contract | Evidence or limit |
| :---: | :--- | :--- |
| **Package** | 2.9.0/code 29, same ID/certificate | APK and two ZIPs delivered locally |
| **Recognition** | One original OCR / exact accessibility text | Image emoji and arbitrary OCR errors not universally supported |
| **Controls** | Pause/resume/stop in app/top; editable compact bottom widget | Existing saved macros and favorites retained |
| **Fresh checks** | 112 unit/lint 0/55device/four UI configurations | Controlled fixtures, not user-game or long-run claims |

The canonical source is29차/source and the actual build copy iswork/build29/source. Source synchronization compares every selected byte/hash and creates no folder links.

The same v2 signing certificate and29 model/native entries are preserved.

Graphify locally extracts selected code only; the graph is structural evidence, not proof of recognition or speed.

[Same level Korean](../../docs/versions/29차.md#user-content-reading-level-4) · [Same level revision 28](round28.md#user-content-reading-level-4) · [Current verification](../../29차/검증_결과.md) · [Package hashes](../../29차/파일정보.json)

</details>

<a name="reading-level-5"></a>
<details>
<summary><strong>LEVEL 5 - Expert · Read fresh evidence and limits</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 5 · Read fresh evidence and limits

The new29APK passed112 unit tests with0 failures/errors/skips, lint 0, and55 unique device methods on the isolated Android12/API31 x86_64 AVD/ADB 5047.

UI verification covered411 dp default,320 dp/font 1.3,853 dp landscape/font 1.0 and800 dp/font 1.3, both themes and22 editors.

The original corpus has12 images/84 verdicts, context corpus16 images/128 verdicts(including8 diagnostic enlarged images), and single-original corpus6 images/66 strict verdicts.

Enlargement is test-only, not production.

| Area | Current contract | Evidence or limit |
| :---: | :--- | :--- |
| **Package** | 2.9.0/code 29, same ID/certificate | APK and two ZIPs delivered locally |
| **Recognition** | One original OCR / exact accessibility text | Image emoji and arbitrary OCR errors not universally supported |
| **Controls** | Pause/resume/stop in app/top; editable compact bottom widget | Existing saved macros and favorites retained |
| **Fresh checks** | 112 unit/lint 0/55device/four UI configurations | Controlled fixtures, not user-game or long-run claims |

Accessibility Unicode tests covered17 positive/34 negative conditions with0 OCR/0 capture, including combining forms, full-width digits, VS, ZWJ and flags.

One fixture checked 100 literal conditions and 10 actual taps; another performed 15 repeats × 5 entry/back/refresh cycles.

Fault-injection tests exercised capture/OCR delays, cancellation and lifecycle changes. Image-only emoji 12 observations were missed and excluded from successes.

Extreme kerning remains ambiguous. No game cycle duration, universal 99% accuracy, every resolution or years of uninterrupted operation is established.

Initial boot-offline evidence is preserved separately from product tests.

[Same level Korean](../../docs/versions/29차.md#user-content-reading-level-5) · [Same level revision 28](round28.md#user-content-reading-level-5) · [Current verification](../../29차/검증_결과.md) · [Package hashes](../../29차/파일정보.json)

</details>

