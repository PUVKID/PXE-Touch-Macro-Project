# PXE round 35 · Earlier first text after entry

[한국어](../../35차/상세설명.md) · [Source](../../35차/source/) · [Comparison](../../35차/docs/차수비교.md)

<a id="reading-level-1"></a>

## LEVEL 1 - Beginner

### What starts earlier

| Topic | Behavior |
|---|---|
| Find and tap text | Search for the first target immediately after entering, when the action qualifies. |
| Tap a coordinate | Keep the configured entry delay. |

The change applies to the first text action after entry.

<a id="reading-level-2"></a>

## LEVEL 2 - Explorer

### Conditions for the fast path

| Topic | Behavior |
|---|---|
| Wait for text, finite or continuous | Skip the extra entry delay and the second recognition pass immediately before the first touch. |
| Same entry text in the first region, or a one-time immediate check | Use the configured screen delay. |
| After the first action | Keep action-specific and repeat delays. |

The target app is still checked.

<a id="reading-level-3"></a>

## LEVEL 3 - Practitioner

### Measured Android 12 scenario

| Topic | Behavior |
|---|---|
| Text display to first tap | 0.42–0.80 s. |
| Entry to tap 15 | 21.63–27.59 s. |
| Detection start to tap 15 | 22.46–28.51 s. |

The next text appeared after roughly 0.9 s in the fixture. Entry delay was configured to 5 s and inter-repeat delay to 0 s.

<a id="reading-level-4"></a>

## LEVEL 4 - Advanced

### Where the decision is made

| Topic | Behavior |
|---|---|
| MacroService | Compare the first action and entry text with its region. |
| Before touch | Retain foreground-app, generation, pause and coordinate checks. |
| Wait policy | Apply the existing first-text timeout. |

Keep finite and continuous waits as distinct user settings.

<a id="reading-level-5"></a>

## LEVEL 5 - Expert

### Verification scope

| Topic | Behavior |
|---|---|
| Regression | 136 unit tests and 19 Android 12 device regression checks. |
| Repeat trial | Three dedicated runs, each with one entry, 15 OCR taps and one Back action. |
| Limit | Other apps, devices and action combinations can take different amounts of time. |

Review the [producer test report](../../35차/검증_결과.md) for the per-run measurements.
