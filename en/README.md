<!-- ky-reader:start -->
<p><picture><source media="(prefers-reduced-motion: reduce)" srcset="../assets/ky/mark-static.svg"><img src="../assets/ky/mark.svg" width="34" alt="" /></picture></p>
<p><a href="../README.md">한국어</a> &nbsp;·&nbsp; <a href="README.md">English</a> &nbsp;·&nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=en#project=PXE-Touch-Macro-Project">Open explorer ↗</a></p>
<p><a href="docs/levels/level1.md">LEVEL 1 · Beginner</a> &nbsp;·&nbsp; <a href="docs/levels/level2.md">LEVEL 2 · Explorer</a> &nbsp;·&nbsp; <a href="docs/levels/level3.md">LEVEL 3 · Practitioner</a> &nbsp;·&nbsp; <a href="docs/levels/level4.md">LEVEL 4 · Advanced</a> &nbsp;·&nbsp; <a href="docs/levels/level5.md">LEVEL 5 · Expert</a></p>
<!-- ky-reader:end -->

**New public source: rounds32–33.** Round32 adds substring detection;round33 adds multiple terms and region priority. [Round32](docs/pxe32.md) · [Round33](docs/pxe33.md). The earlier round31/3.1.0 package and its historical checks are preserved.

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 34 · screen-delay recovery and OCR input

| Revision | Files | Details | Comparison |
| :---: | :---: | :---: | :---: |
| **34차** | [Source](../34차/) | [LEVEL 1–5](docs/pxe34.md) | [Compare](../34차/docs/차수비교.md) |



<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Rounds32–33 · substring and multiple-term detection

| Revision | Files | Details | Comparison |
| :---: | :---: | :---: | :---: |
| **32차** | [Source](../32차/) | [LEVEL 1–5](docs/pxe32.md) | [Compare](../32차/docs/차수비교.md) |
| **33차** | [Source](../33차/) | [LEVEL 1–5](docs/pxe33.md) | [Compare](../33차/docs/차수비교.md) |



<a name="-pxe-project"></a>

<a id="pxe-project"></a>
<!-- readme-header32:start -->
<p align="center"><img src="../assets/readme/icon.svg" alt="" width="72" height="72" /></p>
<h1 align="center" id="project-title">PXE Project</h1>
<p align="center">An Android tool that reads screens and acts on conditions</p>
<p align="center">
  <a href="../README.md"><img src="../assets/readme/language-ko-link.svg" alt="한국어" width="126" height="32" /></a>
  <a href="README.md"><img src="../assets/readme/language-en-active.svg" alt="English · current language" width="126" height="32" /></a>
</p>
<p align="center">
  <a href="docs/levels/level1.md"><img src="../assets/readme/level-1.svg" alt="LEVEL 1 - Beginner" width="92" height="32" /></a>
  <a href="docs/levels/level2.md"><img src="../assets/readme/level-2.svg" alt="LEVEL 2 - Explorer" width="92" height="32" /></a>
  <a href="docs/levels/level3.md"><img src="../assets/readme/level-3.svg" alt="LEVEL 3 - Practitioner" width="92" height="32" /></a>
  <a href="docs/levels/level4.md"><img src="../assets/readme/level-4.svg" alt="LEVEL 4 - Advanced" width="92" height="32" /></a>
  <a href="docs/levels/level5.md"><img src="../assets/readme/level-5.svg" alt="LEVEL 5 - Expert" width="92" height="32" /></a>
</p>
<p align="center"><small>LEVEL links open the English explanation at the selected reading level.</small></p>
<picture>
  <source media="(max-width: 600px) and (prefers-color-scheme: dark)" srcset="../assets/readme/flow-en-dark-mobile.svg" />
  <source media="(max-width: 600px)" srcset="../assets/readme/flow-en-light-mobile.svg" />
  <source media="(prefers-color-scheme: dark)" srcset="../assets/readme/flow-en-dark.svg" />
  <source media="(prefers-color-scheme: light)" srcset="../assets/readme/flow-en-light.svg" />
  <img src="../assets/readme/flow-en-light.svg" alt="Screen text · regions: User-defined text and screen regions → OCR · condition checks: Check conditions with offline Korean OCR → Touch · macro execution: Run touch, scroll and back actions" width="100%" />
</picture>
<!-- readme-header32:end -->

<a id="overview"></a>

<a id="introduction"></a>

<a id="-프로젝트-소개"></a>

An Android tool that checks text and regions, then runs touches, gestures, waits and back navigation.

**Latest revision: 31 · 3.1.0 · Android 11+ · ARM64/x86_64.** Small-text preparation is improved; previous design and macro behavior are retained.

<a id="읽는-수준-선택"></a>

| Reading level | Start in English |
| :--- | :--- |
| **LEVEL 1 - Beginner** | [Recognize text and use the controls](docs/round31.md#user-content-reading-level-1) |
| **LEVEL 2 - Explorer** | [Follow recognition and execution](docs/round31.md#user-content-reading-level-2) |
| **LEVEL 3 - Practitioner** | [Install, configure and build](docs/round31.md#user-content-reading-level-3) |
| **LEVEL 4 - Advanced** | [Inspect matching, state and cancellation](docs/round31.md#user-content-reading-level-4) |
| **LEVEL 5 - Expert** | [Read regression evidence and limits](docs/round31.md#user-content-reading-level-5) |

<a id="확인한-결과"></a>

<a id="-23차--선택형-오프라인-시범-학습"></a>

<a id="implementation-details"></a>

<a id="-편집인식제스처저장-모듈"></a>

<a id="latest-changes"></a>

<a id="preview"></a>

<a id="-입력처리출력"></a>

<a id="-저장소-구성"></a>

<a id="implementation"></a>

<a id="-주요-기술과-실행-흐름"></a>

<a id="-저장인식-요청의-경계"></a>

<a id="-기록에-남는-정보"></a>

<a id="-데이터와-동작-구성"></a>

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Revision 28 · Word and Phrase Recovery

The OCR path previously compared only a complete line, so `Adobe` could be missed in `Adobe 15`. Version 2.8.6 restores candidates for exact independent words and multi-element phrases. It still rejects the `Adobe` substring of `AdobePro` or `Adobe15`, and does not translate `어도비` or ignore the case difference in `ADOBE`.

| Material | What it establishes | Limit |
| :--- | :--- | :--- |
| **[Revision 28 English](docs/round28.md)** | Matching rules, controls, settings, implementation and five reading levels | OCR can still misread text |
| **[Current Korean verification](../31차/검증_결과.md)** | 112 unit tests, lint 0, 72 unique device methods on the current configuration | Controlled fixtures, not universal accuracy or long-run guarantees |
| **[Package fingerprints](../31차/파일정보.json)** | Local APK and ZIP sizes, SHA-256 and existing signing certificate | APK/ZIP delivery remains local; no new GitHub release assets |
| **[Revision 31 source](../31차/source/)** | Actual Android and PC build-time Rust sources | Build dependencies and signing material are separate |

<a id="빠른-시작"></a>

<a id="-빠른-시작"></a>

<a id="data-settings"></a>

<a id="troubleshooting"></a>

<a id="️-문제-해결"></a>

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Quick Start

1.

Export important macros, then install the local universal APK as an update using the existing package/signature.
2. Enable accessibility and display-over-other-apps permissions; follow the app's screen-capture permission flow for OCR.
3. Set the target text, up to six priority regions, macro, repetitions and timing.
4. Check the actual screen in preview before starting. Change text from the lower arrow panel or a saved shortcut.
5. Use the app or upper control window to pause, resume or stop. The lower progress widget has no pause/stop buttons.

Cancelling text editing preserves the current settings and execution.

Opening the app may pause execution; resume continues the existing task, while starting a new target replaces the applicable execution generation.

<a id="27차-준비본--속도와-화면-정리"></a>

<a id="26차--16차-기반-경량-인식"></a>

<a id="current-24-final"></a>

<a id="전체-차수"></a>

<a id="-이전-14차의-변화와-차수-탐색"></a>

<a id="-차수-바로가기"></a>

<a id="️-차수별로-달라진-동작"></a>

<a id="-모든-차수보관본과-전체-차이"></a>

<a id="️-차수별-화면과-검증-이미지"></a>

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Revisions and Evidence

| Revision | Read | Interpretation |
| :---: | :--- | :--- |
| **26 · existing default final** | [Original English overview and full history](README-revision26.md) · [Korean details](../docs/versions/26차.md) | Historical 106 unit tests and 89 device checks belong to revision 26 |
| **27 · preparation build** | [Korean details](../docs/versions/27차.md) · [Verification](../27차/검증_결과.md) | Earlier 15-operation × five-segment timing is not a 2.8.6 speed result; the 60-minute ending was not established |
| **28 · 2.8.6** | [English, five levels](docs/round28.md) · [Korean details](../28차/상세설명.md) · [Full comparison](../28차/전체변경_분할/변경_1.md) | Word/phrase regression recovery; existing UI and macro control preserved |
| **29 · 2.9.0** | [English, five levels](docs/round29.md) · [Korean details](../29차/상세설명.md) · [Full comparison](../29차/28차대비_전체변경.diff) | Existing runtime preserved; new APK and fresh regression checks |
| **30 · 3.0.0** | [English, five levels](docs/round30.md) · [Korean details](../30차/상세설명.md) · [Full comparison](../30차/29차대비_전체변경.diff) | Text spacing and responsive alignment repaired; core retained |
| **31 · latest 3.1.0** | [English, five levels](docs/round31.md) · [Korean details](../31차/상세설명.md) · [Full comparison](../31차/30차대비_전체변경.diff) | Small-text input, contrast and coordinate mapping |

[Complete revision index · Korean](../docs/REVISION_INDEX.md) · [Korean project overview](../README.md) · [Current user guide · Korean](../31차/사용안내.md)

The latest tests used a dedicated Android 12/API31 x86_64 AVD and isolated ADB port 5047.

User BlueStacks, games and the default ADB server were not operated.

Long-running stability, the user's 15-repeat game completion time and a 99% recognition rate remain unverified.

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 35

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **35** | [Source](../35차/) | [LEVEL 1–5](docs/pxe35.md) | [Compare](../35차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 36

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **36** | [Source](../36차/) | [LEVEL 1–5](docs/pxe36.md) | [Compare](../36차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 37

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **37** | [Source](../37차/) | [LEVEL 1–5](docs/pxe37.md) | [Compare](../37차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 38

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **38** | [Source](../38차/) | [LEVEL 1–5](docs/pxe38.md) | [Compare](../38차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 39

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **39** | [Source](../39차/) | [LEVEL 1–5](docs/pxe39.md) | [Compare](../39차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 40

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **40** | [Source](../40차/) | [LEVEL 1–5](docs/pxe40.md) | [Compare](../40차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 41

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **41** | [Source](../41차/) | [LEVEL 1–5](docs/pxe41.md) | [Compare](../41차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 42

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **42** | [Source](../42차/) | [LEVEL 1–5](docs/pxe42.md) | [Compare](../42차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 43

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **43** | [Source](../43차/) | [LEVEL 1–5](docs/pxe43.md) | [Compare](../43차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 44

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **44** | [Source](../44차/) | [LEVEL 1–5](docs/pxe44.md) | [Compare](../44차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 45

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **45** | [Source](../45차/) | [LEVEL 1–5](docs/pxe45.md) | [Compare](../45차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 46

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **46** | [Source](../46차/) | [LEVEL 1–5](docs/pxe46.md) | [Compare](../46차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 47

| Revision | Files | LEVEL 1–5 | Comparison |
| :---: | :---: | :---: | :---: |
| **47** | [Source](../47차/) | [LEVEL 1–5](docs/pxe47.md) | [Compare](../47차/docs/차수비교.md) |

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## Round 48 · Full-screen controls and capture recovery

| Revision | Source | Details | Comparison |
| :---: | :---: | :---: | :---: |
| **48** | [Source](../48차/) | [LEVEL 1–5](docs/pxe48.md) | [Compare](../48차/docs/차수비교.md) |
