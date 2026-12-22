---
navigation:
  parent: index.md
  title: ME Quantum Interface
  icon: ae2cs:quantum_interface
  position: 215
item_ids:
  - ae2cs:quantum_interface
---

# ME Quantum Interface

<BlockImage id="ae2cs:quantum_interface" scale="8" />

The ME Quantum Interface works like a small chest that keeps itself stocked. Set the amount you want to keep in its configuration slots, and it pulls items from or returns items to your ME network storage, trying to finish stocking in a single game tick. It can maintain up to 9 different stocks at once.

It keeps the normal <ItemLink id="ae2:interface" /> behavior, but raises both the stock amount and the capacity of each slot to a 64-bit integer, so a single target can go far beyond a stack or even billions.

## How It Works

- The GUI has **configuration slots** on top and **storage slots** below, one storage slot per configuration slot.
- Place an item in a configuration slot or drag it in from JEI/REI, then click the wrench icon to set the stock amount.
- The amount screen accepts plain numbers and the suffixes `K`, `M`, `G`, `T`, `P`, and `E` for thousand, million, billion, trillion, quadrillion, and quintillion. `B` (billion) and `Q` (quadrillion) are also accepted.
- When the target is above the item's stack limit, the storage slot keeps the full amount. The GUI shows it with a letter suffix and tries to use the Reliable Recount number font when that mod is installed.

## Special Interactions

A <ItemLink id="ae2:storage_bus" /> on an unconfigured quantum interface presents the entire ME network storage as one large container, just like a normal interface. Setting any stock in the configuration slots disables this behavior.

## Removing the Block

When you break the ME Quantum Interface, items in its storage slots are first returned to the connected ME network. Anything that cannot be returned is dropped on the ground. Installed upgrade cards are also dropped.

## Upgrades

The interface supports these upgrades:

- <ItemLink id="ae2:fuzzy_card" />: filter by damage value and/or ignore item NBT.
- <ItemLink id="ae2:crafting_card" />: request missing stock from your autocrafting system.

Click the wrench in the top-right of the GUI to set priority. Interfaces with higher priority receive items first.

## Recipe

<RecipeFor id="ae2cs:quantum_interface" />