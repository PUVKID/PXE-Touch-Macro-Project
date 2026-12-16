# PXE revision 67 · 6.7.0

[Korean](../../67%EC%B0%A8/README.md) · [Source](../../67%EC%B0%A8/source/)

| Level | Topic |
| --- | --- |
| [LEVEL 1 · Beginner](#user-content-reading-level-1) | Scanning priorities 1–6 |
| [LEVEL 2 · Novice](#user-content-reading-level-2) | Handling saved products |
| [LEVEL 3 · Intermediate](#user-content-reading-level-3) | How revision 67 continues scanning |
| [LEVEL 4 · Advanced](#user-content-reading-level-4) | OCR and photo retries |
| [LEVEL 5 · Expert](#user-content-reading-level-5) | Test scope and timings |

<a name="reading-level-1"></a>

## LEVEL 1 · Beginner

Configure up to six detection regions. Select a priority in the text preview to check that region. With multiple search terms, the preview uses the first term. A normal watch scans all registered terms.

<a name="reading-level-2"></a>

## LEVEL 2 · Novice

| List state | Behavior |
| --- | --- |
| Product already saved | Leave its heart unchanged and continue scanning |
| Macro complete on a product | Return, check the same card, and tap an outlined heart once |
| More candidates on the same list | Resume checking the configured priorities before waiting |
| All configured priorities checked | Apply the configured refresh interval and cooldown |

<a name="reading-level-3"></a>

## LEVEL 3 · Intermediate

Revision 66 entered the refresh cooldown after the first completed product in text-only mode. Revision 67 continues scanning while candidates remain when wishlist skipping is enabled and multiple regions are configured.

<a name="reading-level-4"></a>

## LEVEL 4 · Advanced

| Path | Behavior |
| --- | --- |
| Text detection | Preserve progress through small-text OCR profiles when skipping an earlier match or refreshing the list |
| OCR atlas | Compute scale and column layout for two to six detection regions in Rust with the existing pixel limit and ordering |
| Photo detection | Recheck the current priority using a fresh capture when the previous capture ages out |

<a name="reading-level-5"></a>

## LEVEL 5 · Expert

The Android 11 synthetic list confirmed two 15-repeat macros, two intended wishlist taps, and zero refreshes between priorities 1 and 6. It also confirmed a full pass through six already-saved cards without opening one or tapping a heart.

On Android 12, the test cycled through all six text priorities and passed six photo regression tests. The small-text corpus matched 128 of 130 samples. Java and Rust selected exactly the same scale bits and column count for all 441 feasible atlas samples, and both rejected the other 159 under the same pixel budget. One timing comparison for priority 6 on Android 11 measured 21.206 seconds on revision 66 and 20.691 seconds on revision 67 through all 15 repetitions, return, and the wishlist tap.

The checks used isolated emulators and synthetic screens. Results on physical Galaxy devices and the live target app in BlueStacks are unverified. Visually identical cards cannot always be distinguished safely.
