---
navigation:
  parent: index.md
  title: Machine Energy Formulas
  position: 135
---

# Machine Energy Formulas

This page describes recipe energy, upgrade-card time and energy multipliers, and AE buffer rules for AECS machines.
The base total energy `E0` of a recipe is defined by recipe data or the in-game display.

## Variables

| Symbol | Meaning |
| --- | --- |
| `E0` | Base total energy of one recipe (AE) |
| `Etotal` | Actual total energy paid for one operation or batch (AE) |
| `T` | Target duration (ticks) |
| `P` | Number of recipes processed in the current batch |
| `s` | Number of Speed Cards |
| `c` | Number of Meteorite Overclock Cards |

> **Base rate**: `200 AE` per tick, with base duration `T0 = E0 / 200`.
>
> The final tick pays only the remaining energy, so the actual total paid always equals the total given by the formulas.

## Standard machines

### Speed Cards

With `0` to `4` Speed Cards installed:

> **Speed multiplier `kspeed`**: `1 / 2 / 3 / 5 / 10`
>
> **Total energy multiplier `kenergy`**: `1 / 1.25 / 1.5 / 2 / 3`
>
> **Target duration**: `T = ceil(E0 / (200 × kspeed))`
>
> **Energy per tick**: `E/t = 200 × kenergy × kspeed`
>
> **Total energy per operation**: `Etotal = E0 × kenergy`

| Speed Cards | 0 | 1 | 2 | 3 | 4 |
| --- | --- | --- | --- | --- | --- |
| Speed multiplier `kspeed` | 1 | 2 | 3 | 5 | 10 |
| Total energy multiplier `kenergy` | 1 | 1.25 | 1.5 | 2 | 3 |
| Energy per tick from 200 AE/t base | 200 | 500 | 900 | 2000 | 6000 |

### Meteorite Overclock Cards

Standard machines accept up to `2` Meteorite Overclock Cards:

| Overclock Cards | Target duration | Total energy multiplier |
| --- | --- | --- |
| 0 | Speed Card duration applies | Determined by Speed Cards |
| 1 | 4 ticks | 2 |
| 2 | 1 tick | 4 |

> **Energy per tick**: `E/t = Etotal / T`
>
> While any Meteorite Overclock Card is installed, Speed Cards provide no additional acceleration.

## Resonating factories

Resonating factories accept up to `4` Meteorite Overclock Cards and do not accept standard Speed Cards.
For a batch containing `P` actually processed recipes:

> **Batch total energy**: `Ebatch = E0 × P × [1 + 0.01 × (P - 1)] × kfactory`
>
> **Target duration `T`**: `ceil(E0 / 200)` with 0 cards; `20 / 10 / 4 / 1` ticks with 1 to 4 cards
>
> **Energy per tick**: `E/t = Ebatch / T`

| Overclock Cards | Maximum batch | Target duration | Overclock multiplier `kfactory` |
| --- | --- | --- | --- |
| 0 | 8 | Base recipe duration | 1 |
| 1 | 16 | 20 ticks | 1.25 |
| 2 | 64 | 10 ticks | 1.5 |
| 3 | 128 | 4 ticks | 2 |
| 4 | 256 | 1 tick | 3 |

The parallel multiplier uses the actual batch size `P`. If fewer recipes than the cap are processed, only those recipes pay the parallel surcharge.

## AE buffer

With `n` Resonating Stacking Cards installed in a resonating factory:

> **AE buffer limit**: `C = Cbase × 4^n`

Stacking Cards increase AE buffer along with storage capacity. Energy per tick cannot exceed the machine's current AE buffer; if the base buffer is insufficient, increase the buffer or reduce the batch size.