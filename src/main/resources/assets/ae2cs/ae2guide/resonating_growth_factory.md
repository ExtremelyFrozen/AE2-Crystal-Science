---
navigation:
  parent: crystal_growth_chamber.md
  title: Resonating Crystal Growth Factory
  icon: ae2cs:resonating_growth_factory
  position: 10
item_ids:
  - ae2cs:resonating_growth_factory
---

# Resonating Crystal Growth Factory

<Row gap="16">
  <BlockImage id="ae2cs:resonating_growth_factory" scale="8" />
</Row>

The **Resonating Crystal Growth Factory** is the resonating variant of the [Crystal Growth Chamber](crystal_growth_chamber.md).

## Mother rock growth

- Place mother rocks in rows 2, 4 and 6. Products go into the slot directly above each input in rows 1, 3 and 5.
- Use the toolbar button to choose small buds, medium buds, large buds, clusters, dust or crystals. Clusters are selected by default. Mother rocks without a matching item for the selected target are skipped.
- Mother rocks follow the accelerator's decay rules. Decayed rocks and final blocks remain in the mother rock rows. When part of a stack decays, the changed blocks use a matching or empty mother rock slot.
- With 0, 1 or 2 Resonating Stacking Cards, each input slot holds 1, 32 or 64 mother rocks.

| Meteorite Overclock Cards | Maximum rocks per cycle | Yield per rock | Cycle |
| --- | --- | --- | --- |
| 0 | 8 | 1 | 80 ticks |
| 1 | 16 | 2 | 20 ticks |
| 2 | 64 | 3 | 10 ticks |
| 3 | 128 | 4 | 4 ticks |
| 4 | 256 | 6 | 1 tick |

Each mother rock has a base energy cost of 100 AE. Actual batch energy also applies the parallel and overclock multipliers; see [Machine Energy Formulas](energy_formula.md).

## Controls and automation

Use the left **?** button to open this factory's guide. The adjacent button opens [Side Configuration](side_config.md). Configure per-side insertion/extraction and automatic import/export there.
