---
navigation:
  parent: crystal_pulverizer.md
  title: Resonating Pulverizer Factory
  icon: ae2cs:resonating_pulverizer_factory
  position: 10
item_ids:
  - ae2cs:resonating_pulverizer_factory
---

# Resonating Pulverizer Factory

<Row gap="16">
  <BlockImage id="ae2cs:resonating_pulverizer_factory" scale="8" />
</Row>

The **Resonating Pulverizer Factory** is the batch-processing variant of the [Crystal Pulverizer](crystal_pulverizer.md). It shares the same pulverizing recipes and requires power.

## Inventory and processing

- **9 input slots** and **9 output slots**, arranged in two 3×3 grids.
- Separate fluid input and output tanks, each holding **16,000 mB**, for recipes that use fluids.
- The central arrow shows the current batch progress. Click it to view pulverizing recipes.
- With 0 to 4 Meteorite Overclock Cards, each batch can process up to **8, 16, 64, 128 or 256** recipes.
- Batch processing scales materials and fluids by the number of recipes actually processed. Batch energy includes the parallel and overclock multipliers; see [Machine Energy Formulas](energy_formula.md).

Resonating Stacking Cards enlarge storage capacity independently of the processing limit.

---

## Upgrade cards and storage

- All six slots accept either card type, with up to **4 <ItemLink id="ae2cs:overload_card" />**.
- The factory accepts up to **2 <ItemLink id="ae2cs:resonating_stacking_card" />**.
- Each slot holds one card. Standard Speed Cards are not accepted.
- Hover over the upgrade panel to see **Compatible Upgrades** and the machine-wide card limits.

For items that normally stack to 64, installing 0, 1 or 2 Stacking Cards gives **64, 256 or 1024 items per slot**. Items with smaller stack limits scale proportionally; unstackable items remain limited to one. A Stacking Card cannot be removed while any stored stack would exceed the reduced limit.

## Controls and automation

Use the left **?** button to open this factory's guide. The adjacent button opens [Side Configuration](side_config.md). Configure per-side insertion/extraction and automatic import/export there.
