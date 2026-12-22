---
navigation:
  parent: circuit_etcher.md
  title: Resonating Circuit Etcher Factory
  icon: ae2cs:resonating_circuit_etcher_factory
  position: 10
item_ids:
  - ae2cs:resonating_circuit_etcher_factory
---

# Resonating Circuit Etcher Factory

<Row gap="16">
  <BlockImage id="ae2cs:resonating_circuit_etcher_factory" scale="8" />
</Row>

The **Resonating Circuit Etcher Factory** is the expanded-inventory variant of the [Circuit Etcher](circuit_etcher.md). It uses the same recipes to turn block materials into finished processors.

## Inventory and processing

- **9 input slots** arranged in a 3×3 grid and **3 output slots**.
- Recipe ingredients may occupy any matching input slots; they do not have to be in the first three slots.
- Output slots accept machine results only.
- With 0 to 4 Meteorite Overclock Cards, each batch can process up to **8, 16, 64, 128 or 256** recipes. Each craft pays the full material cost; batch energy includes the parallel and overclock multipliers, as described in [Machine Energy Formulas](energy_formula.md).
- Click the progress arrow to view circuit-etching recipes.

Resonating Stacking Cards increase the storage limit of both input and output slots.

---

## Upgrade cards and storage

- All six slots accept either card type, with up to **4 <ItemLink id="ae2cs:overload_card" />**.
- The factory accepts up to **2 <ItemLink id="ae2cs:resonating_stacking_card" />**.
- Each slot holds one card. Standard Speed Cards are not accepted.
- Hover over the upgrade panel to see **Compatible Upgrades** and the machine-wide card limits.

For items that normally stack to 64, installing 0, 1 or 2 Stacking Cards gives **64, 256 or 1024 items per slot**. Items with smaller stack limits scale proportionally; unstackable items remain limited to one. A Stacking Card cannot be removed while any stored stack would exceed the reduced limit.

## Controls and automation

Use the left **?** button to open this factory's guide. The adjacent button opens [Side Configuration](side_config.md). Configure per-side insertion/extraction and automatic import/export there.
