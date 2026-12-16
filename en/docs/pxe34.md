# PXE round 34 · Recovery and OCR input improvements

[한국어](../../34차/docs/차수설명.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Purpose and controls

| Goal | Behavior | Setup |
|---|---|---|
| Find text | Detect visible text and run the linked macro | Term, region and macro |
| Several terms | Region rank then term registration order | List mode, one term per line |
| Watch progress | Compact counter, expandable HUD | Drag and opacity controls |

Transient screen-information delays wait for recovery in continuous detection. Revoked permissions and secure-screen restrictions remain errors; this is not an autonomous LLM agent.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Capture and observation

| Condition | Handling | Boundary |
|---|---|---|
| Regions 1–6 | One capture with balanced OCR tiles | Configured priority stays intact |
| Small text | Up to 3× enlargement and solid outer-margin cropping | Missing source strokes cannot be recovered |
| HUD overlaps | Mask the app-owned overlay | Covered pixels are unobserved; not an absence signal |

One term can share an OCR frame with other terms. If no empty HUD position remains, move the HUD or narrow the detection region. Full-screen absence/re-arm cannot be confirmed while pixels are covered.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Setup and execution

| Component | Current contract |
|---|---|
| Android | Android 11+; dedicated Android 12 AVD used for validation |
| Build | Follow the source build instructions; signing keys and APK/install ZIPs are excluded |
| OCR | Existing ML Kit Korean OCR; no new LLM or adaptive model |
| Resource bounds | At most two capture requests and one recognition job; stale outputs discarded |
| Stop and pause | Execution generation and pause boundary are checked; an already-dispatched gesture is not resent because of a delayed reply |

Explicit finite waits retain an absolute deadline. Continuous observation and finite waits are separate behaviors. [Build instructions](../../34차/source/빌드방법.txt).

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Implementation and failure boundaries

| Code | Change | Safety boundary |
|---|---|---|
| OverlaySnapshot | App-window geometry, generation checks and white mask | Discard a frame if overlay geometry changes across capture |
| OcrInput | Up to three tile-column candidates; scale-first balanced layout with 32px spacing | Generated input uses a 4MP budget; reject cross-tile hits |
| Margin crop | Remove exactly equal-color outer rows; retain 96px context | Any differing pixel preserves the edge |
| OcrSearchIndex | Frame-local normalization, source spans and coordinate reuse | Never share cached hits between frames |
| TextRules | Hangul jamo recomposition, case and whitespace normalization | No translation, phonetic replacement or fuzzy spelling |
| Window notification | 100 → 30ms timeout | Window-generation safety remains enabled |

Original/fallback images may exceed 4MP when the original does. Observed geometry is tracked separately from cropped OCR input, preserving absence and duplicate-gate semantics.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Evidence and interpretation

| Check | Observed result | Scope |
|---|---|---|
| Unit | 136 passed, zero failure/error/skip | Final source/build evidence from producer |
| Device | 112 unique methods: reused L89 plus M23 | Same APK bytes; not 112 rerun at M |
| HUD | 154 frames, zero hiding events, five OCR runs | Controlled app-owned overlay |
| Repeated actions | 75 touches, five Back actions | Five controlled loops, not long-term reliability |
| Small-text fixture | 59/60 before and after; 36/36 at 10–14px | Six phrases × five sizes × two themes |
| Timing | 10 pairs, median preparation+OCR 377 → 226ms | Fixed model/screen; capture, gestures and game/network waits excluded |
| Layouts | Six configurations and 78 screenshots | 320–1080px, rotation, font scaling and two themes |

The timed pairs always ran the old input preparation before the new method; warm-up, host load and order can affect results. No broad accuracy improvement is established. A fixture expectation was corrected from the old union width to the actual individual tile layout without widening tolerances. The product APK was unchanged. This publication does not rerun device tests or touch the user’s BlueStacks, games, or default ADB server. [Original verification report](../../34차/검증_결과.md).
