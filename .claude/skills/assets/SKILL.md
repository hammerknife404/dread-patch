---
name: assets
description: Where Dread Patch's textures, models, icons, sounds, music and generated block JSON come from, and the script that makes each. Use before adding or changing any asset.
---

# Dread Patch's assets

Nothing of Ice and Fire's, Iron's or vanilla's ships.

- Item and block sprites are recoloured as they load by our sprite source `dreadpatch:dread_recolor` (listed in `assets/minecraft/atlases/blocks.json`; the colours in the game-free `magic/DreadRecolor`). Entity, armour and screen textures are `DynamicTexture`s made the first time they're drawn and remade on a resource reload.
- Every sound event points at vanilla's or Ice and Fire's files, but the Dreadlands' music: the owner's own track, made by `tools/music/make_music.py` (edit and re-run it as the icons' script).
- Block JSON copied from vanilla's (dreadwood's set) comes from `tools/datagen/make_dreadwood.py`: edit and re-run it.
- The Dread Fish's model (the Rime Eel's until 0.86.0) (`client/DreadFishGeometry`, generated) and its textures come from `tools/models/make_dread_fish.py`; `--preview DIR` renders it, to check its look without a client. Edit and re-run it.
- The hoard's iron pile (0.84.0) comes from `tools/datagen/make_hoard.py`, and dread dragonsteel's block and dragon armour (0.84.4) from `tools/datagen/make_dread_dragonsteel.py`: edit and re-run them.
- Her regalia (armour, wings, sword and staff; 0.81.0) comes from `tools/models/make_regalia.py` (with `regalia_armour.py` and, since 0.82.0, `regalia_wings.py`); `--preview DIR` renders it. Edit and re-run it.
- Spell icons, effect icons, Syndrigossa's egg, the dread fire and the gate's texture come from `tools/sprites/make_icons.py` (deterministic; needs Pillow). Edit and re-run it rather than editing the PNGs.
- Our Bestiary entries' text and drawings (1.0.36) come from `tools/sprites/make_bestiary.py`, from the templates in `tools/bestiary/`: edit those and re-run it. They're the one thing we ship under Ice and Fire's namespace (its screen reads only there), every file named `dreadpatch_*`. The queen's drawing (1.0.37) is Ice and Fire's art, so the game draws it (`client/BestiarySketches`).
