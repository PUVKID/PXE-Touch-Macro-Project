<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="../../README.md">한국어 홈</a> &nbsp; · &nbsp; <a href="round30.md">English</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=en#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=en%2Fdocs%2Fround30.md"><strong>Open explorer ↗</strong></a></p>
<p align="center"><a href="#reading-level-1"><img src="../../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="#reading-level-2"><img src="../../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="#reading-level-3"><img src="../../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="#reading-level-4"><img src="../../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="#reading-level-5"><img src="../../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE Revision 30 · 3.0.0

[한국어](../../docs/versions/30차.md) · [Project](../README.md) · [Source](../../30차/source) · [Full comparison](../../30차/29차대비_전체변경.diff)

Revision 30 repairs text spacing and alignment while keeping the previous colors, Nanum Gothic 700, macro behavior, recognition core and saved schema.

The universal APK supports Android 11+ ARM64 and x86_64 with the same package ID and signing certificate.

<a name="reading-level-1"></a>
<details>
<summary><strong>LEVEL 1 - Beginner · Use the same controls with clearer text</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 1 · Use the same controls with clearer text

**Install the APK over the existing app.**

Select the target text, up to six areas and a recorded macro. Set whole-macro repeats separately from action-level repeats.

Preview recognition before starting. Short titles now use one natural line instead of reserving two lines.

| Area | Current behavior | Evidence or limit |
| :---: | :--- | :--- |
| **Typography** | Proportional spacing, natural heights, eight-dp gaps | Real geometry, ink samples and screenshots |
| **Core** | Existing recognition and macro behavior | Unchanged source and bundled model bytes |
| **Verification** | 112 unit, lint 0, 61 unique device methods | Five UI configurations, both themes |
| **Delivery** | Same certificate, Android 11+, ARM64/x86_64 | APK and two ZIPs delivered locally |

The bottom widget still shows 1/15: drag it, expand the arrow, edit the target or pick a horizontal favorite.

Pause, resume and stop stay in the app and top controls. A valid new target restarts detection; invalid input and cancellation preserve the old target.

[Same-level Korean](../../docs/versions/30차.md#user-content-reading-level-1) · [Previous revision comparison](../../docs/revision-audit/30차.md) · [Current verification](../../30차/검증_결과.md) · [Package fingerprints](../../30차/파일정보.json)

</details>

<a name="reading-level-2"></a>
<details>
<summary><strong>LEVEL 2 - Explorer · Separate text height from outside spacing</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 2 · Separate text height from outside spacing

**Text uses proportional 1.2 line spacing, zero added letter spacing and balanced line breaks.**

Captions no longer use hidden top/bottom padding. Their gap to an input is eight dp. The macro heading has a separate eight-dp gap before its summary.

| Area | Current behavior | Evidence or limit |
| :---: | :--- | :--- |
| **Typography** | Proportional spacing, natural heights, eight-dp gaps | Real geometry, ink samples and screenshots |
| **Core** | Existing recognition and macro behavior | Unchanged source and bundled model bytes |
| **Verification** | 112 unit, lint 0, 61 unique device methods | Five UI configurations, both themes |
| **Delivery** | Same certificate, Android 11+, ARM64/x86_64 | APK and two ZIPs delivered locally |

Recognition remains literal: Adobe differs from ADOBE and 어도비; a standalone word differs from the substring of AdobePro.

Accessibility reads actual node text, while automatic mode tries one original-frame Korean OCR pass when accessibility finds nothing.

No AI model or extra OCR pass was added.

[Same-level Korean](../../docs/versions/30차.md#user-content-reading-level-2) · [Previous revision comparison](../../docs/revision-audit/30차.md) · [Current verification](../../30차/검증_결과.md) · [Package fingerprints](../../30차/파일정보.json)

</details>

<a name="reading-level-3"></a>
<details>
<summary><strong>LEVEL 3 - Practitioner · Check settings at larger font sizes</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 3 · Check settings at larger font sizes

**The five-stage setup uses minimum heights rather than fixed input, spinner and button heights.**

Minute/second inputs stack below 400 dp or above font scale 1.15. Step cards place title and description together, with a naturally sized More button on the right.

Scrollable editors preserve apply/cancel controls.

| Area | Current behavior | Evidence or limit |
| :---: | :--- | :--- |
| **Typography** | Proportional spacing, natural heights, eight-dp gaps | Real geometry, ink samples and screenshots |
| **Core** | Existing recognition and macro behavior | Unchanged source and bundled model bytes |
| **Verification** | 112 unit, lint 0, 61 unique device methods | Five UI configurations, both themes |
| **Delivery** | Same certificate, Android 11+, ARM64/x86_64 | APK and two ZIPs delivered locally |

All 22 actions, recording, import/export, text branches, back/retry, repeat counts, six priority areas, thirty favorite targets, timing, opacity and draggable HUD behavior remain available.

The same disappearance/reappearance duplicate rules and generation-aware target changes are retained.

User BlueStacks and games were not operated.

[Same-level Korean](../../docs/versions/30차.md#user-content-reading-level-3) · [Previous revision comparison](../../docs/revision-audit/30차.md) · [Current verification](../../30차/검증_결과.md) · [Package fingerprints](../../30차/파일정보.json)

</details>

<a name="reading-level-4"></a>
<details>
<summary><strong>LEVEL 4 - Advanced · Inspect the implementation boundary</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 4 · Inspect the implementation boundary

**Changes to app/src/main are limited to Ui, MainActivity, SetupWizard, SetupCoach and RunHud.**

The recognition/service code, other main resources, palette, logo and font are byte-identical to revision 29.

The bundled model and 29 native/model entries are unchanged. Ui.font keeps larger explicit input padding/minimum height and fallback glyph line spacing.

| Area | Current behavior | Evidence or limit |
| :---: | :--- | :--- |
| **Typography** | Proportional spacing, natural heights, eight-dp gaps | Real geometry, ink samples and screenshots |
| **Core** | Existing recognition and macro behavior | Unchanged source and bundled model bytes |
| **Verification** | 112 unit, lint 0, 61 unique device methods | Five UI configurations, both themes |
| **Delivery** | Same certificate, Android 11+, ARM64/x86_64 | APK and two ZIPs delivered locally |

The canonical source is 30차/source.

The default copy is work/build30/source; this local run explicitly reused a private build29 cache through PXE_BUILD_DIR and compared selected source bytes.

Build-time Rust generates palette resources and is not an Android runtime dependency.

Local Graphify extraction records structure only and is not recognition or performance evidence.

[Same-level Korean](../../docs/versions/30차.md#user-content-reading-level-4) · [Previous revision comparison](../../docs/revision-audit/30차.md) · [Current verification](../../30차/검증_결과.md) · [Package fingerprints](../../30차/파일정보.json)

</details>

<a name="reading-level-5"></a>
<details>
<summary><strong>LEVEL 5 - Expert · Interpret fresh verification without extrapolation</strong></summary>

<img src="../../assets/ky/section.svg" width="46" height="5" alt=""/>

## LEVEL 5 · Interpret fresh verification without extrapolation

**The original revision-29 APK failed three of four new typography tests.**

The new glyph and alignment checks were added later, so they are not claimed as earlier failing tests.

The final revision-30 APK passed 112 unit tests, lint zero, six unique typography methods and 55 existing device methods: 61 unique methods, not repeated runs added together.

| Area | Current behavior | Evidence or limit |
| :---: | :--- | :--- |
| **Typography** | Proportional spacing, natural heights, eight-dp gaps | Real geometry, ink samples and screenshots |
| **Core** | Existing recognition and macro behavior | Unchanged source and bundled model bytes |
| **Verification** | 112 unit, lint 0, 61 unique device methods | Five UI configurations, both themes |
| **Delivery** | Same certificate, Android 11+, ARM64/x86_64 | APK and two ZIPs delivered locally |

Five configurations cover 411 dp/font 1.0, 320 dp/1.3, landscape 853 dp/1.0, tablet 800 dp/1.3 and 320 dp/2.0.

Both themes and 22 editors were checked. Ink tests use Korean, Latin, numbers, accents, combining marks and emoji samples; they do not prove every glyph.

Setup body instrumentation is distinguished from app-shell and popup screenshots.

Fault injection and 15 repeats over five entry/back/refresh cycles are controlled fixtures, not game speed or multi-year stability guarantees.

[Same-level Korean](../../docs/versions/30차.md#user-content-reading-level-5) · [Previous revision comparison](../../docs/revision-audit/30차.md) · [Current verification](../../30차/검증_결과.md) · [Package fingerprints](../../30차/파일정보.json)

</details>

