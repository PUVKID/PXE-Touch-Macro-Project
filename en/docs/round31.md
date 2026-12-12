<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="../../README.md">한국어 홈</a> &nbsp; · &nbsp; <a href="round31.md">English</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=en#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=en%2Fdocs%2Fround31.md"><strong>Open explorer ↗</strong></a></p>
<p align="center"><a href="#reading-level-1"><img src="../../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="#reading-level-2"><img src="../../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="#reading-level-3"><img src="../../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="#reading-level-4"><img src="../../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="#reading-level-5"><img src="../../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE revision 31 · 3.1.0

**Small-text input preparation now crops with context, scales up to 2×, corrects dark backgrounds and maps hits back to screen coordinates.**

Revision 30 design, macro controls, exact-text rules and OCR models are retained.

<a name="reading-level-1"></a>
<details>
<summary><strong>LEVEL 1 - Beginner</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 1 · Beginner

**Enter the exact visible text, choose its region and preview before starting.**

Korean, English and numbers use their original spelling and case. Existing macros and the movable 1/15 status remain available.

| Evidence | Current result | Limit |
| :--- | :--- | :--- |
| **Unit / lint** | 112 / 0 issues | Current release source |
| **Device tests** | 72 methods, 23 groups | Own Android 12 emulator |
| **Small text** | Focused 18/18, full 18/18 | Controlled fonts and images |
| **Sequential check** | 60 sequential frames | No long-run guarantee |

[Korean same level](../../31차/상세설명.md#user-content-reading-level-1) · [Previous same level](round30.md#user-content-reading-level-1) · [Checks](../../31차/검증_결과.md) · [Comparison](../../31차/변경기록.md)

</details>

<a name="reading-level-2"></a>
<details>
<summary><strong>LEVEL 2 - Explorer</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 2 · Explorer

**One capture produces one OCR input.**

Context padding avoids tight word cuts; dark regions are inverted during the same rendering pass.

No extra recognition model or server is called.

| Evidence | Current result | Limit |
| :--- | :--- | :--- |
| **Unit / lint** | 112 / 0 issues | Current release source |
| **Device tests** | 72 methods, 23 groups | Own Android 12 emulator |
| **Small text** | Focused 18/18, full 18/18 | Controlled fonts and images |
| **Sequential check** | 60 sequential frames | No long-run guarantee |

[Korean same level](../../31차/상세설명.md#user-content-reading-level-2) · [Previous same level](round30.md#user-content-reading-level-2) · [Checks](../../31차/검증_결과.md) · [Comparison](../../31차/변경기록.md)

</details>

<a name="reading-level-3"></a>
<details>
<summary><strong>LEVEL 3 - Practitioner</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 3 · Practitioner

**A focused region reduces processed pixels.**

Keep manual waits only where needed. Immediate-entry and no-extra-delay controls remain explicit settings.

Back/retry, duplicate prevention, 15 repetitions, pause/resume and saved target shortcuts retain their previous behavior.

| Evidence | Current result | Limit |
| :--- | :--- | :--- |
| **Unit / lint** | 112 / 0 issues | Current release source |
| **Device tests** | 72 methods, 23 groups | Own Android 12 emulator |
| **Small text** | Focused 18/18, full 18/18 | Controlled fonts and images |
| **Sequential check** | 60 sequential frames | No long-run guarantee |

[Korean same level](../../31차/상세설명.md#user-content-reading-level-3) · [Previous same level](round30.md#user-content-reading-level-3) · [Checks](../../31차/검증_결과.md) · [Comparison](../../31차/변경기록.md)

</details>

<a name="reading-level-4"></a>
<details>
<summary><strong>LEVEL 4 - Advanced</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 4 · Advanced

**OcrInput owns the transformed bitmap until the actual task completes.**

It retains immutable coordinate metadata after recycling. Priority areas share a union frame; absence from a cropped frame cannot skip a leading wait.

Allocation failure reuses the same live original, without enqueueing another capture.

| Evidence | Current result | Limit |
| :--- | :--- | :--- |
| **Unit / lint** | 112 / 0 issues | Current release source |
| **Device tests** | 72 methods, 23 groups | Own Android 12 emulator |
| **Small text** | Focused 18/18, full 18/18 | Controlled fonts and images |
| **Sequential check** | 60 sequential frames | No long-run guarantee |

[Korean same level](../../31차/상세설명.md#user-content-reading-level-4) · [Previous same level](round30.md#user-content-reading-level-4) · [Checks](../../31차/검증_결과.md) · [Comparison](../../31차/변경기록.md)

</details>

<a name="reading-level-5"></a>
<details>
<summary><strong>LEVEL 5 - Expert</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 5 · Expert

**On controlled 12/14/16 px fixtures in two themes, original inputs matched 3/18 labels, while focused and full prepared inputs each matched 18/18.**

Six real capture-and-touch cases and 60 sequential inference frames passed.

These are finite fixtures, not universal accuracy, OS pressure or multi-year reliability evidence.

| Evidence | Current result | Limit |
| :--- | :--- | :--- |
| **Unit / lint** | 112 / 0 issues | Current release source |
| **Device tests** | 72 methods, 23 groups | Own Android 12 emulator |
| **Small text** | Focused 18/18, full 18/18 | Controlled fonts and images |
| **Sequential check** | 60 sequential frames | No long-run guarantee |

[Korean same level](../../31차/상세설명.md#user-content-reading-level-5) · [Previous same level](round30.md#user-content-reading-level-5) · [Checks](../../31차/검증_결과.md) · [Comparison](../../31차/변경기록.md)

</details>

