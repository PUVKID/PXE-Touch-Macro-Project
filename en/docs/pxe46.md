# PXE round 46 · Scroll after three valid misses

[한국어](../../46차/상세설명.md) · [Source](../../46차/source/) · [Comparison](../../46차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### Wait for the next text

| Topic | Behavior |
|---|---|
| First text | Tap the first match to enter from the list. |
| Next text visible | Tap it when it appears. |
| Three valid misses | Scroll once using the existing gesture. |

The new condition applies to Continue waiting after the first tap.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### What counts toward three

| Topic | Behavior |
|---|---|
| Valid OCR read without a match | Count the result toward the next scroll. |
| Read failure or pause-invalidated result | Wait for a valid observation. The failed result does not count. |
| After a scroll | Start counting again. |

The counter tracks valid observations, not elapsed time.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Before and after entry

| Topic | Behavior |
|---|---|
| Initial list | Use the configured list-refresh path. |
| After entry | Count misses on the next text in the same target app. |
| Different failure action selected | Use the existing behavior for that action. |

Full-screen OCR can see the exposed area. Pixels covered by the control widget remain unobserved.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Shared gesture boundary

| Topic | Behavior |
|---|---|
| Adaptive and conventional waits | Update the miss count after processing a valid observation. |
| ScrollMotion | Reuse the round-45 path and speed. |
| Run scope | Apply only after first-text entry in the same target app. |

The 45 controls and existing OCR implementation remain in use.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Evidence from the two wait modes

| Topic | Behavior |
|---|---|
| Before entry | Zero extra scrolls and one actual entry tap in each mode. |
| Each post-entry scroll | Three valid OCR misses before each of two recorded scrolls. |
| Next text | One actual OCR-triggered tap in each mode. |
| Regression | 136 unit tests, 42 Android 12 checks and Android lint passed in the producer record. |

The observation was made in a dedicated Android 12 test environment. [Original report](../../46차/검증_결과.md).
