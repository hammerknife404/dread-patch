---
name: new-spell
description: The steps every Dread Patch spell needs (school, crafting, loot lists, death message, item models). Use when adding a spell or changing how one is registered.
---

# Adding a spell of hers

Details of each spell are in `docs/dev/spells.md`.

- They're of our **Rimefrost** school, a subtype of Ice. Iron's per-world spell config stores each spell's school, so each spell of hers extends `spell/RimefrostSpell`, whose `getSchoolType` returns Rimefrost (it holds the spell's id and default config too).
- They stay out of random loot (`allowLooting()` false), and all are made at the Scroll Forge (`setAllowCrafting(true)`, dread shard focus, from their `setMinRarity` ink; since 1.0.35): give a new one the same. **Add each new one to her loot table's `spell_filter` list** (`data/dreadpatch/loot_table/entities/dread_queen.json`), and a lesser one (not a storm, court or dragon) to the spire summit chest's (`chests/spire_summit`).
- A spell that deals damage under its own id needs a death message: lang `death.attack.<spell id>`, plus the `.item` form Iron's own spells carry.
- Iron's wants item models for every school (`<ns>:item/scroll_<school>`, `affinity_ring_<school>`); after a client run, grep its log for `Unable to load model: 'dreadpatch:`.
