<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="../../33%EC%B0%A8/docs/%EC%B0%A8%EC%88%98%EC%84%A4%EB%AA%85.md">한국어</a> &nbsp; · &nbsp; <a href="pxe33.md">English</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=en#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=en%2Fdocs%2Fpxe33.md"><strong>Open explorer ↗</strong></a></p>
<p align="center"><a href="#reading-level-1"><img src="../../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="#reading-level-2"><img src="../../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="#reading-level-3"><img src="../../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="#reading-level-4"><img src="../../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="#reading-level-5"><img src="../../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE round 33 · Multiple-term detection

[한국어](../../33차/docs/차수설명.md)

<a id="reading-level-1"></a>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 1 - Beginner

### Setup and purpose

| Step | Action |
| :---: | :--- |
| **1** | Choose the target app and detection regions. |
| **2** | Enter the term, or enable the list mode and enter one term per line. |
| **3** | Connect an existing macro, set repeat/wait values, then start. |
| **4** | Use the logo to expand controls before pausing or stopping. |

This is a configured touch macro, not a general-purpose AI agent.

<a id="reading-level-2"></a>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 2 - Explorer

### Detection order

| Component | Behavior |
| :---: | :--- |
| **Input** | Multiple terms, one per line; single-term mode remains available. |
| **Priority** | Regions 1–6 first; registration order breaks ties within one region. |
| **Capture** | The region union shares one screen capture and OCR result.<br>Optional reconfirmation takes a fresh frame. |

Text normalization handles layout whitespace and case. It does not translate between languages.

<a id="reading-level-3"></a>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 3 - Practitioner

### Saved settings and operation

| Setting | Contract |
| :--- | :--- |
| **Duplicate control** | A gate is associated with each region and term; disappearance can re-arm the term. |
| **Cancellation** | generation and pauseRevision invalidate stale work; an OS gesture already sent cannot be undone. |

[Build instructions](../../33차/source/빌드방법.txt). Android 11+ (minSdk 30), Java 17 and compileSdk 35. The release signing key is not included. Korean ML Kit text recognition 16.0.1 is declared in Gradle. Existing packages and signatures must be respected for updates.

<a id="reading-level-4"></a>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 4 - Advanced

### Implementation boundaries

| Implementation | Responsibility |
| :--- | :--- |
| **WatchConfig** | Persists single/list mode and ordered target terms. |
| **MacroService.runWatch** | Checks region priority and shares a ScanFrame over region union. |
| **TextRules** | Maps normalized matches back to the original text and OCR coordinates. |
| **WatchGate** | Controls duplicate handling and disappearance/re-arm behavior. |

A selected hit can be reconfirmed on a new frame. Cancellation and target-app checks are retained; this is not a hard real-time guarantee.

<a id="reading-level-5"></a>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 5 - Expert

### Evidence and limits

| Artifact | Scope |
| :--- | :--- |
| **Round 32** | The original delivery and test report is preserved separately. |
| **Round 33 M** | 74 Android methods; repetition 8, overlap 8 and priority 3 are separate runs. |
| **Round 33 N** | 128 unit tests, 21 affected Android methods and 78 screenshots across 6 configurations. |
| **Not established** | User-game success, BlueStacks operation, all-image accuracy and long-duration reliability. |

[Original test report](../../33차/검증_결과.md). M and N are different APK candidates; never report their Android method counts as 95 tests on one final APK. No device test, app installation or training is rerun by this publication. APK/install ZIP binaries stay outside this source-only release.
