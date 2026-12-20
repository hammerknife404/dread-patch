# Her spells and the Rimefrost school

Part of the notes for agents working here: [CLAUDE.md](../../CLAUDE.md) has the rules and the index.

Her spells (levels 1–5; Create Rimefrost Dragon and Summon Dread Phantoms have one; Rimefire Blast, 1–10) are of the **Rimefrost** school since 0.51.0 (Ice before; below). They're kept out of random loot (`allowLooting()` false); her loot drops them all, named with `"force": true`. Since 1.0.35 every one is made at Iron's Scroll Forge (`setAllowCrafting(true)`, the owner: "make all spells craftable"), with a dread shard as the focus and ink of at least its `setMinRarity`: common for Rimefire Blast, Summon Dread Fish, Summon Dread Beast and Lich Skull; rare for Shatter-Spine; epic for Sublimate, Withering Rime-Bolt, Rimefire Crown, Barrow-Step, Summon Court, Summon Dread Phantoms and Whiteout Dominion; legendary for Create Rimefrost Dragon. Until then only Rimefire Blast (0.51.0), Summon Dread Fish, Summon Dread Beast, Lich Skull and Sublimate were. Iron's 3.16 spell config is datapack-driven over each spell's `DefaultConfig`, so the change reaches worlds already made.

**The Rimefrost school** (`spell/RimefrostSchool`, `spell/DreadSpells`; 0.51.0, the owner: "a new spell school, subtype of ice")
- An Iron's `SchoolType` registered in `SchoolRegistry.SCHOOL_REGISTRY_KEY` as `dreadpatch:rimefrost`: our attributes `dreadpatch:rimefrost_spell_power` / `_magic_resist` (Iron's `MagicPercentAttribute`, 1.0 = none, synced; added to every entity type on `EntityAttributeModificationEvent`, as Iron's adds its own), Iron's Ice cast sound, its focus `#dreadpatch:rimefrost_focus` (a dread shard), its damage type `dreadpatch:rimefrost_magic` (in `#neoforge:is_magic`, so the sword's guard stops it), her cyan.
- **A subtype of Ice:** its `getPowerFor` and `getResistanceFor` multiply Rimefrost's attribute by Ice's, so Ice gear helps; `RimefrostSchool.isIce` (Ice or Rimefrost) is what the Permafrost Conduit and the regalia's mana discount check.
- **Iron's per-world spell config stores each spell's school** (`ServerConfigs`: a `School` entry per spell, defaulting to its `DefaultConfig`), so worlds made before 0.51.0 hold "ice" for her old spells. Each of her spells therefore extends `RimefrostSpell`, whose `getSchoolType` returns Rimefrost whatever the config says.
- **The Scroll Forge's focus slot takes only `#irons_spellbooks:school_focus`** (Iron's lists its schools' focus tags in it): 0.51.0 left Rimefrost's out and the owner's dread shard wouldn't go in; since 0.51.1 `data/irons_spellbooks/tags/item/school_focus.json` adds `#dreadpatch:rimefrost_focus`.
- **Iron's wants item models for every school** (0.51.1): `<ns>:item/scroll_<school>` and `<ns>:item/affinity_ring_<school>`. Missing, 0.51.0's Rimefrost scrolls (and any Rimefrost affinity ring) drew as the missing texture; the client log said `Unable to load model: 'dreadpatch:item/scroll_rimefrost'`. Ours are Iron's Ice ones recoloured by the `dreadpatch:dread_recolor` sprite source (`assets/minecraft/atlases/blocks.json`), nothing of Iron's copied. After a client run, grep its log for `Unable to load model: 'dreadpatch:`.
- **Iron's `/cast` on a mob doesn't fire a continuous spell** (its own Cone of Cold neither): the smoke test summons Rimefire Blast's cone with an `Owner` instead.

**Rimefire Blast** (`spell/RimefireBlastSpell`, `entity/RimefireBlastProjectile`; 0.51.0): Iron's Cone of Cold remade: continuous, levels 1–10, 12 s cooldown, mana 5 + 1/level, its cone an `AbstractConeProjectile` (Iron's: follows the caster's look, four parts to about 7 blocks; each later cast tick sets `dealDamageActive`). Damage 0.5 + 0.4 × spell power (Cone of Cold's 1 + 0.75: "low"), and every hit renews 60 ticks of Withering Rime (its owner the caster, so only a queen's feeds). Particles: our small rime flame and soot, snowflakes. Death message `death.attack.dreadpatch.rimefire_blast`. The one spell of hers the Scroll Forge makes (dread shard focus, any ink from common); also in her loot. Its cone draws nothing (`NoopRenderer`).

**Sublimate** (`spell/SublimateSpell`, `magic/SublimateRules`; 0.74.0)
- **The owner:** the dump's "Whiteout" spell, "Mid-range cone or piercing beam (a few blocks wide) ... suitable for PvP, mini-bosses, and Dread Liches ... Craftable at Epic and up, and obtainable from Dread Liches and spire chests ... Inflicts 1 stack of frost or freezing"; named by them "Sublimate", "a brief near instant cast piercing cone".
- **The spell:** instant, levels 1-5, `setMinRarity(EPIC)` (Iron's Scroll Forge makes it from Epic ink up, dread shard focus), 8 s cooldown, mana 30 + 5/level, spell power 4 + 1/level as its damage (`applyDamage`, the spell's damage source: Rimefrost magic). `allowLooting()` false; in her loot and the summit chest's lists.
- **The cone** (`blast`): from the caster's eyes along its look, `range` 8 + 1/level, half-angle 20° padded by each target's half-width (`inCone`), every living thing in it the caster may harm (`RimefireCrown.canHarm`, now public) with a clear line from the eyes to its middle (`ClipContext.Block.COLLIDER`): so it pierces bodies, not walls. Each is struck and given Rimefrost I (amplifier 0, the mild slow) for 60 + 20/level ticks, its source the caster (so a player's falls under the one-source cap), and (0.74.1) Whiteout for 20 + 5/level ticks (1 to 2 s). Snowflakes and a few clouds down the cone, server-sent.
- **Dread Liches:** a NeoForge `add_table` loot modifier (`loot_modifiers/dread_lich_sublimate`, listed in `data/neoforge/loot_modifiers/global_loot_modifiers.json`) on `iceandfire:entities/dread_lich`, when killed by a player, rolls `entities/dread_lich_sublimate`: a scroll of it at 10%, quality 0.2-0.7. Liches don't cast it (Ice and Fire's AI); left for later.
- Icon: `make_icons.py`'s `sublimate()`. Death message `death.attack.dreadpatch.sublimate` (and `.item`); tooltip line `ui.dreadpatch.rimefrost_seconds`.

**Summon Dread Fish** (`spell/SummonDreadFishSpell`, `magic/SummonRules`, `SummonedCourt.raiseFishSpell`; 0.93.0)
- **The owner:** "create a summon dread fish/alpha scroll & spell. Craftable, summons 1 - 5 pending rank. Lantern variants and spawn rate are kapt the same."
- **The spell:** instant, levels 1-5, one fish a level, 60 s cooldown, mana 30 + 10/level, lasting a minute (`SummonRules.FISH_SPELL_SECONDS`). `setMinRarity(COMMON)` and `setAllowCrafting(true)`: Iron's Scroll Forge makes it (dread shard focus, from common ink); `allowLooting()` false; in her loot's and the summit chest's lists. Icon from `make_icons.py` (`summon_dread_fish`).
- **The fish:** each rises (`SummonedCourt.raiseFish`) in water within 6 across and 3 up or down of the caster if there's any it fits (`findWater`: every block in reach looked at, a random one of them taken; 24 random tries until 0.97.5, which missed the smoke test's small pool more often than not, and would a real one), else on the ground as a court does (`DreadCourt.findSpot`); through `EventHooks.finalizeMobSpawn`, so `DreadFish.finalizeSpawn` rolls its size (alphas, Rime Wyrms) and lantern as a wild one's. Marked `dreadpatch:risen_by` (the caster) and `court_expires`, kept till then. A recast dismisses the caster's last ones.
- **A summoned court's** (`SummonedCourt.isMember` counts a Dread Fish since 0.93.0, its commander its `risen_by`): the court's terms, protection and expiry; on joining, its own targeting replaced by Iron's owner goals (what hurts its caster, what its caster hurts, its caster's target, revenge, protection) and Iron's follow goal (at 3, 15 out to 5, never teleported).

**Summon Dread Beast** (`spell/SummonDreadBeastSpell`, `magic/SummonRules`, `SummonedCourt.raiseBeastSpell`; 0.98.2)
- **The handoff:** "Add Summon Dread Beast spell: Rank 1 summons 2 Dread Beasts capable of entering 1x1 spaces."
- **The spell:** as Summon Dread Fish (instant, levels 1-5, 60 s cooldown, a minute, common and craftable at the Scroll Forge, in her loot's and the summit chest's lists, icon `summon_dread_beast` from `make_icons.py`), mana 40 + 10/level; `SummonRules.beastCount`: level + 1 (2 to 6, ours past the first).
- **The beasts:** Ice and Fire's dread beasts through `finalizeMobSpawn` (its spawn rolls size 0.85-1.35), then `setSize(0.75)` (`BEAST_SPELL_SIZE`): its box, 1.2 by 0.9 at size 1, scales with it, so 0.9 by 0.675, through a 1 by 1 hole. Placed by `DreadCourt.findSpot`, `CommanderUUID` the caster, `court_expires`, and `dreadpatch:beast_spell`: a recast dismisses only those (`dismiss` with a filter), and Summon Court's recast leaves them (it dismissed every dread mob of the caster's before). Probed: 2 at 1, 6 at 5, Summon Court leaving them, gone when their time's up; out of a sealed room through a 1 by 1 hole at a husk that hurt their caster every time they rose (5-20 s).

- **Large ones** (1.0.23, the owner, asked whether some should rise large enough to ride: "keep it random"): each beast is large one time in 4 (`RideRules.summonedBeastSize`: 1.2-1.35, rideable), else 0.75. Probed: 4 casts at level 5 gave only 0.75s and 1.2-1.35s, some large.

**Lich Skull** (`spell/LichSkullSpell`, `entity/LichSkull`, `magic/SkullRules`; 0.98.5)
- **The owner:** "Turn the innate spell ability of the dread lich staff into its own spell. At higher levels it fires up to 5 total projectiles that first try to seek different targets."
- **The spell:** instant, levels 1-5, one skull a level (`skulls`), 3 s cooldown, mana 15 + 5/level, 6 damage (Ice and Fire's skull's) as its spell power, common, craftable, in her loot's and the summit chest's lists, icon `lich_skull`. Its foes (`targets`): living things in sight within 24, against the caster (a monster, a mob targeting them, their last hurt or hurt-by, a mob caster's target), never their court, allies, pets or Iron's friendly fire; nearest the aim first. Skull i takes foe `i % foes` (`targetFor`), so different ones first. Fanned ±20° ahead at 1.2 a tick.
- **The skull:** Ice and Fire's `DreadLichSkullEntity` subclassed (its renderer drawn on our type), but with no owner: its own `tick` steers at its owner's target, the same for every skull. Ours keeps its caster, steers at its own foe (a 0.35 blend of flight and the way there a tick, straight at it within 3: a looser 0.2 circled its target without closing), deals the spell's damage through Iron's `DamageSources.applyDamage` at the caster's credit (death message `death.attack.dreadpatch.lich_skull`), passes the caster's side, and goes on a hit or after 100 ticks; not saved. Probed: at 5, three husks across a villager's front all struck, no skull left in 3 s. Since 0.98.24 (the owner: "additional lich skulls projectiles hitting the same target each apply damage") a skull clears its foe's hurt cooldown before it strikes and leaves none (`setIFrames(0)`), so every skull of a volley on one foe lands in full, as do skulls on a foe a lich's thralls are hitting. Probed: 5 on one 100-health husk, 76 left (4 hit, the fifth caught by a scuttler in the way; logged: every one that reached the husk took).
- **A Dread Lich casts it** (`entity/DreadLichCasting`; 0.98.24, the owner: "Dread lich also gets this spell baked into the dread lich staff. Makes sure the dread lich can use its own spell, currently it does not"): Ice and Fire's lich looses its own `DreadLichSkullEntity` every 100 ticks from `performRangedAttack` (its strafing goal, staff in hand), steered at the lich's target, outside the spell. That skull (exact class, owner a lich holding the staff) is cancelled on `EntityJoinLevelEvent`, and on the lich's next tick `LichSkullSpell.volley` casts `SkullRules.lichLevel` skulls: the staff's Lich Skull level or the difficulty's id, whichever is more, at the spell's power for that level. `targets` puts a mob caster's own target first. Ice and Fire's cooldown, swing, sound and minion summoning stand. Probed on Hard: 3 skulls at once, none of Ice and Fire's. A lich summoned with NBT has no staff (no `finalizeSpawn`) and only claws, as before.

**Shatter-Spine** (`spell/ShatterSpineSpell`, `entity/ShatterSpineGrenade`, `magic/ShatterSpineRules`; 1.0.19)
- **1.0.25** (the owner: "impact on the ground should explode sending the smaller shards up and outward to rain them down in the immediate area - think shrapnel grenade", and "should either go further or have a shorter 'fuse'"): a faster, shorter-fused throw and shards as shrapnel (the numbers below). Until then: 1 a tick under gravity 0.05 (about 20 blocks), a 40-tick fuse, and shards flung uniformly over the sphere at 0.12-0.26 a tick (most landing 1-3.5 off).
- **The owner:** asked "thoughts on having a shatter-spine spell for the player?", then: "Direct contact of the main projectile would cause it to detonate into the smaller shards phase in random directions? Strength yes, starts at say 3-4 dmg per projectile up to 8-9 at max and scales with spell powers. This still remains the player only version. Im picturing it acting like a mid range icy grenade"; the scroll from Syndrigossa and wild Rimefrost dragons, with the per-victim cap ("a with the cap").
- **The spell:** instant, levels 1-5, 7 s cooldown, mana 30 + 5/level, rare up, craftable since 1.0.35, no mob casts it, icon `shatter_spine` from `make_icons.py`. Spell power is a pure multiplier (`baseSpellPower` 1, none per level): a shard's damage is `ShatterSpineRules.shardDamage` (3.5 + 1.25 a level, 8.5 at 5) times it.
- **The throw:** `ShatterSpineGrenade`, a `ThrowableProjectile` (its own type, `shatter_spine_grenade`, drawn as the dragons' core at half size): from the eyes at 1.3 a tick, gravity 0.06 (`THROW_SPEED`, `GRAVITY`: about 24 blocks at 45 degrees, landing in about 31 ticks). It bursts on any block or anyone the caster may harm (`RimefireCrown.canHarm`), at the point it struck (backed 0.3 off a block's face), or after 28 ticks (`FUSE_TICKS`), so a long throw bursts just over the ground; not saved. Indoors it bursts where it lands, ceiling included: that's the grenade, unlike the dragons' core aimed 9 blocks over its target.
- **The burst:** 4-5 shards at levels 1-2, 5-6 at 3-4, 6-7 at 5, each the dragons' `ShatterSpineShard` thrown as shrapnel (`ShatterSpineRules.shard`): spread evenly round the burst (each turned a little at random), rising steeply (the sine of its angle 0.55-0.95) at 0.3-0.45 a tick, so up 1-2.5 blocks and landing 1-5 out; off a ceiling (a block's DOWN face) the same, downward. Each cuts everyone within 1.5 of where it lands that the caster may harm, with 60 ticks of Withering Rime. A player's shard (`thrownBy`) strikes as the spell's damage source through Iron's `DamageSources.applyDamage` (friendly fire, spell resistance), death message `death.attack.dreadpatch.shatter_spine` (already the dragons'). A throw's shards share a `Volley`: a victim takes its first 3 in full and the rest at a quarter (`capped`), so at level 5 at most 34 before spell power where all 7 would be 59.5. The dragons' shards keep their stage damage and no cap.
- **Its scroll:** `dreadpatch:untamed` (`loot/UntamedCondition`, a loot condition: fails for a tame `TamableAnimal`) on a pool in each heart table: a wild Rimefrost dragon's at 25%, quality 0-0.6; Syndrigossa's always, 0.5-1.0 (`entities/rimefrost_dragon/heart`, `entities/syndrigossa/heart`). So a player's own raised or hatched dragon gives none. Also in the queen's `spell_filter`; not the summit chest's (the owner picked the dragons over it).
 a spell's damage source (`getDamageSource`) dies as `death.attack.<spell id>` (Iron's `SpellDamageSource`: victim, then caster). The bolt's (also used by Beater's Decree) and the crown's (its shards) are in our lang, from 0.33.1; until then a death showed the raw key.

**Withering Rime-Bolt** (`entity/WitheringRimeBolt`, `spell/WitheringRimeBoltSpell`)
- **What it is:** an Iron's `AbstractMagicProjectile`. Flat damage plus a share of the target's missing health go through Iron's `DamageSources.applyDamage`, so Ice resistance counts; then it applies Withering Rime.
- **An execute** (1.0.3, the owner: "Consider changing withing rimebolts percentage of remaining health as bonus damage instead, or invert it as an execute type spell?"; asked: the execute): its bonus is `RimeBoltRules.EXECUTE_FACTOR` (3) times its share, of what the target has lost (`RimeBoltRules.bonus`), capped at 20; nothing on a fresh target, its old max-health bonus at a third lost, twice it at two thirds. Every bolt (hers, the spell's, the scuttlers'). The tooltip shows the missing-health share (`ui.dreadpatch.missing_health_share`). Until 1.0.3 a share of max health.
- **Numbers** (its share; the execute's is 3 times it):
  - hers: 8 + 5% (8% on Hard), and 4.5 s of rime (15% until 0.51.0);
  - the spell: (6 + 2/level) + (2 + level)% (`RimeBoltRules`: 3% at level 1, 7% at 5; 8% flat until 0.51.0).
- **Pass-through:** a queen's bolt passes through the Dread, and anyone's passes through its caster's own husk.
- **Its splash** (1.0.30, the owner: "Withering rime bolt should have a small aoe like 1.5 blocks so it could actually hit more than one mob"): where it strikes, a mob or a block, every other living thing within `RimeBoltRules.SPLASH_RADIUS` (1.5, to the nearest point of its box) takes the same hit (`strike`: damage, execute, Withering Rime through the siphon), if the bolt could hit it (`canHitEntity`: the Dread for a Dread's bolt, the husk, a court's terms) and its shooter may harm it (`RimefireCrown.canHarm`, Iron's `isFriendlyFireBetween`); `invulnerableTime` reset first. Every bolt (hers, the spell's, the scuttlers', the liches'). Its shooter heals once a bolt (`healed`), off the first hit that hurts; only the struck target breaks a crown. Smoke: a golem beside the struck one takes the 14 and withers; one 4 along, nothing.
- **It heals its shooter** (0.99.1, the owner: "Withering Rime-Bolt heals the caster for half of the percentage of heath damage bonus"; asked: everyone who fires it; 0.99.3, the owner: "Wither rime-bolts initial heal is based on the percentage bonus itself. So the players version has 5% bonus, so the player is healed for 5% of their max hp"): `RimeBoltRules.heal`, on a hit that hurts, capped at 20 as its damage bonus is. Since 1.0.4 a reverse execute (the owner: "Withering Rime-Bolt's initial heal should heal the caster inversly to how it damages. A reverse execute?"): the execute's share (3 × its share) of what the *shooter* has lost, so nothing whole, the most near death; the tooltip shows it (`ui.dreadpatch.missing_health_heal`). Smoke: a villager at 4 of 20 casting it at 5 (21%) should rise to about 7.4. The queen's is capped at 10 (1.0.5, the owner: "Perhaps a smaller range on the queens upper limit? Or increase the cooldown of the spell in general, but still allow the players version to benefit from CDR buffs."; ours, the cap: her bolt runs on her own 4 s timer, not the spell's cooldown, which Iron's cooldown reduction already shortens for a player), `RimeBoltRules.queenHeal`. 0.99.1 healed half the bonus that landed; 0.99.3 to 1.0.3, its share of the shooter's max health (a villager at 4 of 20, level 5, rose to 5.4).
- **Its withering feeds its shooter** (1.0.3, the owner: "Withering Rimebolt fire from the player heals the player like the dread queen or syndragossa's does from the dot"; asked: the Dread's rate): the bolt lays its Withering Rime through `RimeSiphon.layFromBolt`, which marks the layer a bolt's, so each tick it withers its shooter (a player too; found by UUID, players first) heals `RimeSiphon.BOLT_HEAL` (1, any difficulty, since 1.0.6, the owner: "withering rime ticks do not seem to heal the player - Half a heart any difficulty. Cap the number of targets the plaery can benefit from to something like 3ish?"; 1.0.3's `dreadHeal`, 0.25 on Easy, was too little to see) while within 32, from its 3 nearest withering targets only (the config's `bolt_heal_targets` since 1.0.11, and each heal scaled by `siphon_heal_scale`, 0.5, so 0.5 a second); a Dread shooter (a scuttler) is fed at `dreadHeal`. Since 1.0.6 any withering hit that lands feeds (`WitheringRimeEffect`), not only one that took health: a Dummmmmmy target dummy's health never drops, so nothing fed off one. Probed: a villager at 7.36 rose 1 a second, off a golem and off a dummy. Her bolt still feeds her at her rate.
- **Look:** drawn only by particles: Syndrigossa's breath mix, smaller. With `irons_spell_vfx` on (1.0.30, below; off since 1.0.31) Iron's firebolt's spiral too.

**Iron's spell effects** (`entity/RimeVfx`; 1.0.30, the owner: "Hook into Iron's spells if legal to use more of its spell vfx or variants. Like withering Rimebolt could use a similar particle style that firebolt has, just recolored? Keep these new spell vfx behind an on by default toggle in the mod configs")
- **Legal:** Iron's is All Rights Reserved, so nothing of its ships; we use the particle types it registers, with its own tintable options (`SparkParticleOptions`, `BlastwaveParticleOptions`), as any addon calls its API.
- **The bolt's trail:** Iron's `FireboltProjectile.trailParticles` re-done: 4 a tick along the tick's flight, a quarter block round it, a turn every 7.5 ticks; its embers (untinted) as sparks in cyan (0.30, 0.85, 1.0) and pale (0.80, 0.97, 1.0). On top of ours.
- **Bursts** (`burst`, server side through `MagicManager.spawnParticles`): Iron's blastwave ring in cyan, its size the burst's radius, and a spray of sparks: the bolt's impact (1.5, its splash) and a crown's shatter (3, its shrapnel). Rimefire Blast's cone puts a spark in among every fourth of its particles.
- **The toggle:** the server config's `irons_spell_vfx`, under `compat`, on in 1.0.30 and off by default since 1.0.31 (benched, the owner: "Lets bench the irons spell particles for now"), flagged experimental since 1.0.33 (the owner: "Flag the irons spell particles as experimental and off by default"; its comment and name in the config screen say so): NeoForge sends server values to its clients, so the client-side trails follow it too. Off, only ours.

**Rimefire Crown** (`entity/RimefireCrown`, `magic/CrownShape`, `spell/RimefireCrownSpell`)
- **The entity:** a marker, never saved, holding a cylinder of radius 3.
- **Each tick:**
  - first tick: it drinks fire blocks and lit campfires inside;
  - every tick: it renews Rimebound and puts out burning on everyone inside it may harm;
  - at its lifetime: it shatters.
- **Rimebound** (`effect/RimeboundEffect`): speed and jump ×0.
- **Who it may harm** (`RimefireCrown.canHarm`): not its caster, not their allies, and not the Dread if a Dread cast it.
- **`shatterAround`:** a bolt into someone a crown holds breaks the crown and frees them. Its shrapnel hits everyone within 3 blocks for 4 + 6% and 3 s of rime. `invulnerableTime` is reset so the shrapnel lands right after the bolt.
- **The spell** places the crown where the caster looks: Iron's `RaycastBuilder`, 24 blocks, then `moveToRelativeGroundLevel`.
- **Drawing** (`client/RimefireCrownRenderer`, `client/IceSpike`):
  - tapered ice spikes, cut from vanilla's `packed_ice`/`blue_ice` sprites at their true width;
  - flames of our animated `dreadpatch:block/dread_fire_0`/`_1` (any `textures/block/` png is stitched into the block atlas);
  - all in one `entityCutoutNoCull(BLOCK_ATLAS)` buffer.
  - The entity type is 6 wide so the ring isn't culled.

**Barrow-Step** (`spell/BarrowStepSpell`, `entity/BarrowHusk`, `client/BarrowHuskRenderer`)
- **Casting:**
  - A player goes where they look (Iron's `TeleportSpell.findTeleportLocation`, 10 + level blocks).
  - `step` teleports through Iron's `Utils.handleSpellTeleport`, which **returns whether its event was cancelled**, not whether the caster went.
- **The husk:** if the caster went, a husk stands where they stood. It's a bare `LivingEntity`: never saved, no effects, not pushable.
  - Mobs within 16 blocks hunting the caster turn on it.
  - It shatters when struck by anyone but its caster, or after 100 ticks, putting Rimebound and rime (40 ticks each) on everyone within 3 blocks. Only attributed damage counts; `/kill` removes it quietly.
- **How it looks:** the caster's UUID and whether they're a player are synced.
  - **A player's husk:**
    - vanilla's `PlayerModel`, slim or wide, in their skin: the tab list's `PlayerInfo`, else `DefaultPlayerSkin`;
    - with the skin layers they show;
    - at a scale of 0.9375, with a player's hitbox.
  - **Anyone else's** is her model, eyes lit.
  - Both draw `entityTranslucent`, tinted ice blue.
- **A vanilla `EntityModel` starts out `young`**, which draws a `HumanoidModel` at a baby's half size. `LivingEntityRenderer` resets it every frame, but the husk's renderer is a plain `EntityRenderer`, so it must set it itself. Until 0.32.1 every husk was half size.

**Summon Court** (`spell/SummonCourtSpell`, `entity/SummonedCourt`, `DreadPatchConfig`)
- **The spell:** levels 1–5, 120 s cooldown, 60 + 15/level mana. 1 + level members (`CourtRules.summonCount`) of her court's mix, standing (60 + 10 × level) s (`summonSeconds`).
- **Raising:** her court's way (`DreadCourt.create`, `DreadCourt.findSpot` round the caster, `EventHooks.finalizeMobSpawn`), commanded by the caster (`CommanderUUID`; Ice and Fire's `getCommander` resolves players first, then any entity), `setPersistenceRequired`. A new cast dismisses the caster's last court (scanning the level).
- **A Dread Fish among them** (0.95.0, the owner: "Summon court can now include a dread fish if water is in range"): when `findWater` finds water round the caster (6 across, 3 up or down), each place is a Dread Fish by weight 2 against the court's kinds' 7 (2 in 9; `SummonRules.COURT_FISH_WEIGHT`), rising in that water (never on the ground), sized and lit as a wild one, marked `dreadpatch:court_fish` as well as the court's own keys. A court recast dismisses only court fish, and Summon Dread Fish only its own. Probed: 0-2 a cast beside a pool, none in 5 casts away from water.
- **Membership:** `dreadpatch:court_expires` (game time) in the mob's persistent data, saved under `NeoForgeData`. Every second a member past it crumbles, with any `IDreadMob` it rides (a knight's horse).
- **Its targeting is replaced** on every `EntityJoinLevelEvent` (goals aren't saved):
  - Ice and Fire's dread mobs target every player and every non-Dread living thing, so all their target goals are removed (`targetSelector.removeAllGoals`);
  - in their place Iron's `SummonedZombie`'s: `GenericOwnerHurtByTargetGoal` 1, `GenericOwnerHurtTargetGoal` 2, `GenericCopyOwnerTargetGoal` 3, vanilla `HurtByTargetGoal` 4, `GenericProtectOwnerTargetGoal` 5;
  - and `GenericFollowOwnerGoal` at 4 (Ice and Fire's melee is 2, its stroll 5): from 15 out to 5, teleporting past 25 (Iron's summons'). 1.0.3 (the owner: "Player summoned dread court mobs should not break doors pathing. Use pet teleporting logic instead?") made it a wolf's 10 and 12; 1.0.6 put the roaming back (the owner: "Allow the player court to wander as they could before, just minus the door breaking"), `DreadDoors` still leaving them out. A mob's summons (`court_unbound`) don't follow.
  - **No doors** (1.0.3): `DreadDoors.breaker` leaves out a player's members (`SummonedCourt.playersOwn`), so they get no door breaking, no `ShutInGoal`, and their navigation keeps its default (no path through a closed door). A mob's summons still break them.
- **What it may fight** (`CourtRules.mayFight`, by `Stance`):
  - its caster's side (the caster, their team, pets, Iron's summons, their court and husk): never;
  - the Dread: never;
  - hostile mobs (`Enemy`): always;
  - players and friendly mobs: only as the config allows (joining in, or `retaliate` for what last hurt it).
  - It's enforced on `LivingChangeTargetEvent` (cancelled) and on `LivingIncomingDamageEvent` (a hit it lands on anything it mayn't fight is cancelled), and its scuttlers' bolts pass through those (`WitheringRimeBolt.canHitEntity`).
- **Its caster** is resolved from its `CommanderUUID` (`SummonedCourt.commander`), not Ice and Fire's `getCommander`: **its scuttler's always returns null** (as its lich's does), so until 0.42.0 a scuttler of a summoned court followed and defended no one and its caster could hurt it. The smoke test checks a scuttler member every time.
- **Friendly mobs leave it be:** while `attack_friendly_mobs` is off, a mob that isn't hostile, a player or Dread can't take a member as its target (an iron golem goes for any `Enemy`), and (1.0.2) a hit from one doesn't land on a player's member (`SummonedCourt.playersOwn`: not a mob's, `court_unbound`), so a golem's sweep, a guard's arrow or a blast spares it.
- **Friendly fire** (1.0.2, the owner: "fall under friendly fire rules"): `onCastersSide` also holds what Iron's `DamageSources.isFriendlyFireBetween` calls friendly fire with the caster, a player's member counting as its caster: a player the caster mayn't harm (`ServerPlayer.canHarmPlayer`: PvP off, a team without friendly fire), and that player's summons and court. So neither side's hits land, whatever `attack_players` says.
- **On Peaceful** (1.0.2, the owner: "Dread/court summons for players do not summon on peaceful difficulty. They should, and their item cleanup ability is a side intention utility"): every member is a monster (Ice and Fire's dread mobs, `DreadFish`, `DreadPhantom` a `Phantom`), which `Mob.checkDespawn` discards on Peaceful on its first tick; `MobDespawnEvent` (fired first) is denied for a player's member, so they stand their time out, beasts eating dropped items as ever. A mob's summons aren't kept.
- **Villagers don't fear a player's** (1.0.2, the owner: "They should not cause villagers to fear and flee"): `VillagerFear.feared` skips `playersOwn`.
- **Its caster's side can't hurt it** (`LivingIncomingDamageEvent`; Iron's friendly fire only knows `IMagicSummon`), and the caster's crown and storm skip it (`RimefireCrown.canHarm`). `/kill` still works.
- **Config:** `DreadPatchConfig`, a NeoForge server config, written to `config/dreadpatch-server.toml`; `courtTerms()` gives the defaults before it loads.

**Create Rimefrost Dragon** (`spell/CreateRimefrostDragonSpell`, `magic/RimefrostRaising`; 0.38.0)
- **The spell:** Rimefrost (Ice until 0.51.0), legendary, one level, 500 mana, `RANGE` 24. Scroll only (her loot list). It raises an Ice and Fire ice dragon corpse (`isCorpse`: an `IceDragonEntity`, not a Rimefrost, `isModelDead`) as a Rimefrost dragon where it lay: `setVariant`, `setGender`, `setAgeInTicks` copied, `refreshDirtyAttributes`, health `RimefrostRaising.risingHealth` (a third of the corpse's max health since 1.0.12, the owner: "The rimefrost Dragon is created with a 3rd of its corpses max health had"; half the caster's missing health until then; floored, at least 1, at most its max), `RaisedBy` saved, persistent; a player's `tame(player)`. The corpse is discarded. `dismiss` first crumbles every Rimefrost the caster raised in the level (one at a time). A raised Rimefrost's `getCommander` is its raiser unless that's a player, and every second it takes its commander's target.
- **Targeting:** players go through `checkPreCastConditions`, Iron's `Utils.preCastTargetHelper` with an `isCorpse` filter (its "no target" hint; nothing spent). It resolves a dragon's `PartEntity` to its parent, and doesn't mind a corpse being invulnerable. Its ray stops at the first entity it meets: a living dragon in the way means no target. Casters without Iron's pre-cast (`/cast` on a mob) use `findCorpse`, a `RaycastBuilder` with the same filter.
- **Mana, window and cooldown** (Iron's recast system, the only way to cast during a cooldown):
  - `castSpell` takes the mana before `onCast` unless a recast is open; a recast is free and skips the cooldown check.
  - The first cast (no recast open) sets the player's mana to 0 (`SyncManaPacket`) and opens a `RecastInstance` (`getRecastCount` 2, `WINDOW_TICKS` 3,600, `WindowData`, an empty `ICastDataSerializable`). Iron's then decrements it to 1.
  - A recast raises the new corpse (sending the last back) and uses it up. The cooldown starts in `onRecastFinished` (Iron's would add the full one): ours adds only `getTicksRemaining()` of the window (`addCooldown` + `SyncCooldownPacket`), none on a timeout. So it's 3 minutes from the first cast either way.
  - **Iron's refuses to cast a spell with recasts from a scroll** (`cast_error_scroll`, `canBeCastedBy`: a scroll and `getRecastCount` > 0), so it's inscribed and cast from a spellbook. 0.98.25 got round it from our side (a scroll asking saw no recasts); 0.98.26 took that out again (the owner: "If the limitation is on Iron's Spells side for the scroll casting then ignore my reqeust on this matter").
  - **Any dimension:** nothing ties it to one; `isCorpse` and `raise` work in whatever level the caster is in (the owner asked, 0.98.25).
- **The queen** (`DreadQueen.raiseDragon`, in `customServerAiStep`): free, straight through `raise`, never through Iron's casting, so no spellbook or scroll rule touches her (the owner, 0.98.25: "Allow the Dread Queen to cast this spell", then "give the queen a dummy spell book"; already so, smoke-checked). With a target, `FIRST_RAISE` 200 ticks in, then `RAISE_COOLDOWN` 3,600 (retrying every 20), once she's at or under `QUEEN_RAISES_BELOW` 75% health, and with no Rimefrost of hers alive within 128: the nearest corpse within 32.

## Whiteout Dominion

**The storm** (`entity/WhiteoutDominion`, `magic/WhiteoutStorm`, `effect/WhiteoutEffect`, `spell/WhiteoutDominionSpell`)
- **The entity:** never saved; a 1×1 point whose culling box is its whole cylinder.
- **Its space:** a cylinder of `Radius` round where it was raised, from 16 below to 48 above.
- **Every 10 ticks:** everyone inside it may harm gets 40 ticks of Whiteout: speed −20%, follow range −50%. The Dread refuse it.
- **Bosses keep their sight (0.60.0;** the owner's dump: verify it "does not cause large external melee bosses (#c:bosses, such as Cataclysm bruisers) to drop aggro prematurely inside the 32-block dome"**):** it did (a `TargetGoal` drops a target past follow range), so `WhiteoutEffect.onEffectStarted` takes the follow-range modifier off anything in `#c:bosses`. Vanilla's `addEffect` calls it after every application, renewals too, just after putting the modifiers back; the slow stays. The whiteout weather's Whiteout is the same effect.
- **Its cold puts out fire (0.64.0;** the owner: the queen burned on in her own storm**):** every tick (every 10 until 0.66.1: the owner had lit her with a Fire Aspect sword, and each hit relit her between), anything on fire inside it (hers, the queen's, anyone) is put out (`clearFire`).
- **Every 60 ticks:** everyone not freeze-immune takes 1 `dreadpatch:whiteout` damage.
  - That type is tagged as vanilla's `freeze` is.
  - With no caster, the damage is vanilla's `freeze` itself, so a death message never lacks its `%2$s`.
- **Her storms:**
  - raised on the ground under her (searching 64 down, so under her dragon too);
  - first at 300 ticks in, then every 2,400 ticks, one at a time;
  - it clears over 60 ticks when she dies or is gone.
- **Recasting:** a caster's new storm discards their last.
- **Summon NBT:** `Lifetime`, `Radius`, `Owner`, `RaisesDead`.

**Raising the dead** (only hers, `RaisesDead`)
- **When:** on `LivingDeathEvent` at `LOWEST`, skipped if cancelled; up to `WhiteoutStorm.PLACES` (12; 8 before 0.79.0) places a storm, counted in halves: the small dead (no wider than 0.7 and no taller than 1, or a baby: `WhiteoutStorm.halves`) take half a place, so up to 24 of them (the owner: "increase the number of minions the dread queen can control, specifically with her whiteout domininion ... about 50-100% its current cap ... converting more of them at lower stats is ok"; asked, "Small dead count half"). They rise as they always did: a small one a small dread beast (size by width, at least 0.4), or a miniature phantom or Rime Eel.
- **Who rises:** a `Mob` or a player. Not:
  - an armor stand or a husk;
  - the Dread, a dragon, or `#c:bosses`;
  - a golem (an `AbstractGolem` other than a shulker, or any entity whose id path contains `golem`).
- **What it rises as:**
  - through Ice and Fire's `necromancyEntity`;
  - else, by shape, a thrall (`WhiteoutStorm.risesAsThrall`: at least a block tall and 1.5× as tall as wide);
  - else a dread beast sized `width / 1.2`, kept to 0.4–2.5.
- **After rising:**
  - She commands them, so they count in her court's places (by difficulty since 0.79.0: 4, 6, 8).
  - They take her target.
  - Every equipment slot is copied with drop chance 0, since the dead drop their own.
  - **How a thrall's armour looks** (0.70.0, `client/ThrallArmorLayer`): Ice and Fire's thrall renderer draws any `ArmorItem` a thrall wears in its own thrall textures (`BipedArmorFeatureRendererMultiple` → `IHasArmorVariantResource`), so a guard's iron looked like rags. Ours takes that layer's place in the renderer's `layers` (`EntityRenderersEvent.AddLayers`, by reflection): chainmail (what Ice and Fire gives its thralls) still goes to theirs; any other armour to vanilla's `HumanoidArmorLayer` on a zombie-shaped `HumanoidModel` posed from the thrall model's root parts (`head`, `body`, `armRight`…: rotation points and angles), so it looks as on a player, our client extensions included. Each layer draws with the other's pieces taken out of the thrall's `armorItems` list (`getArmorSlots`) and put back straight after.

**Its water**
- **Freezing:** every 10 ticks (`frost`), it looks at the top block of every column, in loaded chunks only (`hasChunk`; `getHeight` would load one).
  - Still water that `Rimewalk.canFreeze` accepts, where its snow has begun to settle, turns to frosted ice and is recorded.
  - "Begun to settle" is `WhiteoutStorm.ices`, with the same `patch(x, z)` hash the snow uses.
- **Holding and thawing:**
  - its own ice is held at age 0 while the cover lies;
  - then it ages a step a look, and turns to water at age 3;
  - `remove` with a destroying reason thaws what's left;
  - on an unload, what's left melts as Frost Walker's does.
- **Laid and held with `UPDATE_CLIENTS` only.** Patchy ice laid with neighbour updates melts as fast as it's laid (frosted ice's `neighborChanged`: [queen.md](queen.md), Frosted ice).
- **Thawing** uses `setBlockAndUpdate` plus `neighborChanged`, as vanilla's protected `IceBlock.melt` does. That tells neighbours it's water, so it doesn't cascade.

**Drawing** (`client/WhiteoutRenderer`)
- **What's drawn:**
  - vanilla's `renderSnowAndRain`, redone in `textures/environment/snow.png`;
  - a wall of snow and a `powder_snow` haze round its edge;
  - a snow cover that's drawn, never placed.
- **Not drawn in the entity pass:**
  - Vanilla draws translucent terrain (water) after the entities' translucent batches. So translucent geometry an entity draws in front of water writes depth there, and the water fails the depth test. The owner saw a lake vanish inside her storm (0.28.0).
  - Instead, the entity renderer only notes each storm vanilla has culled into view.
  - `drawStorms` runs on `RenderLevelStageEvent` `AFTER_WEATHER`, in our own render type: vanilla's `entity_translucent` state with `WEATHER_TARGET` output.
    - It writes no depth, except under Fabulous, whose transparency composite sorts each target by depth.
    - It draws back to front, one batch at a time, then puts back what the weather pass expects.
- **In 1.21.1, `BufferSource.getBuffer` for another non-fixed render type ends the last one's batch,** and writing to the old consumer then throws ("Not building!"). Draw everything of one type before asking for the next.
- **The snow cover:**
  - on every block top a snow layer could survive on, but not over fluids or frosted ice;
  - within 64 blocks, recomputed every 40 ticks;
  - drifting in and melting by `WhiteoutStorm.patch`.
- **Compatibility:** Sodium keeps the render stage. Iris hasn't been checked.

**Fog and sound** (`client/WhiteoutClient`)
- **Fog:** under Whiteout, the camera's fog closes to 10 blocks (`ViewportEvent.RenderFog`, `ComputeFogColor`, scaled by `getSkyDarken`).
- **Inside any storm:** snowflakes blow, and `client/WhiteoutWindSound` plays (the soul sand valley loop).
- **Casters:** a caster and their allies get no Whiteout, so no fog.
