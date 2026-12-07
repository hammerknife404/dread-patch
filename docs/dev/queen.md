# The Dread Queen

Part of the notes for agents working here: [CLAUDE.md](../../CLAUDE.md) has the rules and the index.

## The queen

**`entity/DreadQueen`**, our subclass:
- **Never drowned or choked in a wall** (0.84.4, the owner: "dread queen and syndragossa are both immune to drowning or suffocation damage including being inside walls/blocks. Theyve suvived being burried afterall"): `isInvulnerableTo` refuses `DROWN` and `IN_WALL`, and she's in `#minecraft:can_breathe_under_water` (no air lost). Syndrigossa the same (`dragons.md`).
- **Animation:** it ticks her animations.
- **Rising** (`ANIMATION_SPAWN` ticks 0–29):
  - `isImmobile()` is true, so there's no AI step;
  - she throws ground particles;
  - Ice and Fire's thrall instead zeroes its velocity at the end of `aiStep`, after its AI has already moved it.
- **Goals:** `registerGoals` swaps Ice and Fire's `MeleeAttackGoal` for `KeepDistanceGoal`.
- **Casting:** in `customServerAiStep` (so never while rising), on her target, in sight:
  - a crown every 15 s within 20 blocks, then her next bolt 1.25 s later to shatter it;
  - a bolt every 4 s at 3–32 blocks;
  - **Sublimate at level 5** (0.98.31, the owner: "The Dread Queen should also have Sublimate at level 5 and is only used if 2 or more mobs are in range. It can be used on melee attackers too"; `sublimate`, `SublimateRules.bestAim`): looked for once a second, after her storm and before her crown, any distance, any direction: her foes (her target, what targets her or last hurt her, players; never her side, `RimefireCrown.canHarm`; in sight) within its 12; she turns to the one whose line takes the most of them into the cone and casts `SublimateSpell.blast` there, if two or more; then 8 s (the spell's). Probed: two iron golems coming at her both whited out (35 ticks left: its own) within 0.25 s, three of three; one alone never.
- **Drops:** `getEquipmentDropChance` is 0 for her hands (her loot table drops the sword and staff). It also beats a saved `HandDropChances`.

**Attributes** (in `DreadPatch`):
- Ice and Fire's `bakeAttributes()` with our health 300, armor 20 and toughness 12.
- A queen saved before 0.12.0 keeps her saved base values.
- Vanilla toughness keeps the armor's cut (at most 80%) against bigger hits.
- Iron's spell damage doesn't bypass armor.

**Registration** (`registry/ModRegistries`): `dread_queen` (0.75 × 2.4375, tracking range 10: since 1.0.8 `DreadQueen.SCALE` 1.25 times a player's 0.6 × 1.95, the owner: "Dread Queen should be 25% larger, adjust her dragon riding sitting accordingly"; `DreadQueenRenderer.scale` draws her model 1.25 times, its shadow 0.625; on Syndrigossa `SaddleLayer` lowers her from the seat by `SaddleSeat.hips(1.25)`, 0.75 rather than a player's 0.6, so her longer legs sit in the saddle; `positionRider` already used her own height) and the spawn eggs.

**Smoke (0.98.1,** the handoff: "Add subtle, small smoke particles drifting from the Dread Queen's eyes and the top of her crown"**):** client side in her `aiStep` (`smoke`, `magic/QueenSmoke`, unit-tested): `rime_smoke_small` (which rises by itself) from her crown's top one tick in 5 until 1.0.9 (the owner: "remove the black partiles from the queens crown"; none since), and since 1.0.8 (the owner: "Reduce black particles from dread queens eyes, make it a rimefrost particle with low counts") `rime_flame_small` (the bolt's cyan flame, drifting up) from each eye one tick in 24 (soot one in 9 until then), placed on her head (neck 1.5 up; eyes 3.5/16 up, 2/16 apart, 4.3/16 forward; crown 12/16 up; all times her `SCALE` since 1.0.8) as it turns (`yHeadRot`) and tips (`getXRot`). Not while rising or invisible.

**Ducking (1.0.9,** the owner: "Allow the queen to duck like dread knights"**; `entity/Ducking`):** as a dread knight's (below), now shared: crouched (`Pose.CROUCHING`, set in `customServerAiStep` but while rising) where her standing 2.44 would meet a block here or at her next node; `getDefaultDimensions` gives her 1.8 crouched (eyes 0.85); `createNavigation` is `Ducking.DreadNavigation(ducks)`, planning 2 high. Drawn with `HumanoidModel.crouching` (a player's crouch) and squashed (`KnightRules.crouchSquash`, 0.886) to 1.8; her eye wisps lowered with her. Not in the saddle. Probed: in a sealed 2-high tunnel her box stayed under 1.85 and she walked it; out of it she stood.

**The rest of the Dread ducking (1.0.20,** the owner: "give dread thralls and ghouls the duck like the player, dread knights and dread queen. Dread Horses can also duck and while having a rider", then "scuttlers can duck showing their tail/back segment lay flatter too during ducks"**; `entity/Ducking`, `magic/DuckRules`, `client/DreadKnightCrouch`, `client/ScuttlerDuckModel`):**
- **How low:** thralls and ghouls to a player's 1.5; Dread Horses to 0.75 of their height (2.4 to 1.8); scuttlers to 0.7 (the largest, 2.15, to 1.5). `Ducking.onSize` (`EntityEvent.Size`) gives each its crouched box, keeping its attachments (a jockey's seat).
- **When:** `Ducking.updatePose` each server tick (`onTick`; the knights' and queen's as before), over its *reach* (`tops`): its own heights, or for a horse or scuttler ridden by one that ducks (a knight, a thrall), the seat (its top less the rider's hips, `riderHips`) plus the rider, standing 3.825 for a knight on a horse, 2.325 ducked. Ridden by anything else (a lich, a player) it doesn't duck. A rider takes its horse's or scuttler's pose.
- **The seat:** Minecraft seats a passenger by its vehicle's `getDimensions(pose)`, the *standing* size, not the event's box, so the rider's own vehicle attachment takes the drop (`seatDrop`: the vehicle's standing less crouched height), in the knights' and jockeys' size handlers.
- **Sizes:** `standingHeight` is `getDimensions(STANDING)` (Ice and Fire's ghouls and scuttlers size through `getAgeScale`). A ghoul summoned by command has size 0 (`DreadScale`): its first box is its type's, but any refresh sized it to nothing and it fell through the floor (probed), so `onSize` gives a zero-sized one its type's size.
- **Pathing:** a ducking one's `DreadNavigation` plans for its crouched reach (`entityHeight` its floor + 1), and a block at head height whose collision starts high enough in its cell for what's left of that (`DuckRules.headroomNeeded`; a top slab for a thrall's 1.5, a closed top trapdoor for a knight's 1.8) reads `OPEN` (the head row is noted while `getPathTypeWithinMobBB` runs). Thralls and ghouls get it from `DreadDoors` (not a player's court, which doesn't path through doors either); Dread Horses on join. Scuttlers keep their climbing navigation.
- **Drawn** (`DreadKnightCrouch`): thralls and ghouls lean and squash as knights do; a horse or scuttler is squashed to its box; a knight ducking in the saddle leans 45° forward about its hips (`riderHips`), unsquashed. A scuttler's model is swapped (`ScuttlerDuckModel`, on `AddLayers`) for a subclass laying `Body3`-`Tail2` toward level, to 0.3 of their pitch, easing over 4 ticks.
- **Probed** (dev server): a thrall and a ghoul each walked crouched down an 11-long tunnel 1.5 high (top slabs) to a zombie that hit them; a Dread Horse in a 2-high tunnel under 1.85, standing in the open; the largest scuttler under 1.55 there; a knight on its horse in a 3-high room under 2.9, its seat 0.525 (1.125 in the open), still mounted.

**Movement** (`entity/KeepDistanceGoal`, `magic/Spacing`):
- **Models:** after Iron's `WizardAttackGoal` and Ice and Fire's `DreadLichAIStrifeGoal`. Neither works for her: one needs an `IMagicEntity`, the other a `DreadLichEntity`.
- **By distance:**
  - out of sight, or past 16: she closes in;
  - 9–16: she circles;
  - under 9: she gives ground;
  - circling or giving ground, she hops (0.98.0, the owner's handoff: "Give the Dread Queen active jumping in combat"; `KeepDistanceGoal.maybeHop`, `LeapRules.hop`): one strafing tick in 15, 50-110 ticks after the last, 3 blocks aside the way she's circling (and back as much again, giving ground), 0.5 up, at `LeapRules.speedFor`, facing her target. Only where her height's clear the whole way and there's ground at her height or one lower, not fluid; else she turns to circle the other way. Probed: 7 hops in 30 s, up to 1.7 high. She leaps gaps too (`DreadLeaps`), but only toward her path's end, never toward her target;
  - under 5: she breaks away, once every 3 s. That's Barrow-Step if it's off its 12 s cooldown, else on foot (`DefaultRandomPos.getPosAway`).
- **Barrow-Step's spot is her own search** (`DreadQueen.barrowStep`):
  - 16 tries, 10–15 blocks away, within ±45°, then ±90°;
  - dropped to the ground, ≥ 9 blocks from her target, on sturdy, dry ground with room for her;
  - `getPosAway` found nothing often enough on the test platform that she ran instead.
- Her sword swings at whoever is in reach.

**Withering Rime** (`effect/WitheringRimeEffect`, `effect/DreadEvents`):
- **What it does:**
  - withers 1 through armor every 20 ticks;
  - builds freezing faster than the body thaws;
  - cancels all healing (`LivingHealEvent`).
- **Who refuses it:** the Dread (`IDreadMob`), through `MobEffectEvent.Applicable`.
- **The siphon** (`effect/RimeSiphon`; since 0.85.0 every Dread mob's Withering Rime feeds its layer too, 0.25 / 0.5 / 1 a withering tick by difficulty until 1.0.7, 1 on any since (the owner: "All dread mobs are healed by at minimum 1 target. Other mobs may have exceptions.": read as at least 1 a tick per target; the queen keeps her 1 / 2 / 3), within 32, while it's hurt; only hers is shared out by `[siphon]`. Since 0.87.0 the owner's "only the mob that applies it is healed from its own application. And can only apply 1 stack per target": that one alone, never a bonded partner, and `RimeSiphon.onApplicable` (low priority) refuses a Dread mob's laying that would deepen a Withering Rime already on its target (a higher amplifier), the queen's and Syndrigossa's aside; a same-or-lower one renews it, taking it over):
  - `MobEffectEvent.Added` records who laid each victim's rime. Every place we apply it passes a source, and the last to lay it owns it.
  - Each withering tick of a `DreadQueen`'s that takes health heals her by difficulty, within 32 blocks.
  - A withering hit inside the victim's `invulnerableTime` after a bigger hit takes nothing and feeds nothing.
- **The cap** (`magic/DreadDamage`): the share-of-max-health part of her damage, capped at 20.

**Rimewalk** (`entity/Rimewalk`), run from her `aiStep` on the server every tick (so NoAI queens too):
- **Base:** vanilla Frost Walker II's `replace_disk`:
  - radius 4, on the layer under her feet;
  - still water with air above, and `isUnobstructed`;
  - `setBlockAndUpdate` to frosted ice, with a `BLOCK_PLACE` game event.
- **Unlike the enchantment:**
  - aged frosted ice in her disk is set back to age 0;
  - in water, the layer is the top water block in her column, so the surface freezes round her and she climbs out.
- **Pathing:** her `PathType.WATER` and `WATER_BORDER` malus are 0. With Ice and Fire's `FloatGoal`, her paths run along the surface, and she walks them on the new ice.
- **Griefing:** not gated on `mobGriefing` (Frost Walker isn't either).
- **Its melting** (0.97.2, the owner: "dread queens frost walk ice blocks no longer remove themselves"): vanilla's frosted ice melts only where the light passes 11 less its age, so never at night or in the Dreadlands' snow (the server's sky light is vanilla's; only the client's is dimmed), and hers stood. Since 0.97.2 `Rimewalk` notes each block it freezes (and each of its own it keeps) with the game time, per level, in memory; every 20 ticks a block 60+ ticks past that ages a stage at even odds and past its last thaws to water, whatever the light. Ice not hers (her storm's, a player's Frost Walker's) it keeps whole under her but leaves to its own melting. Not saved: after a restart what's left melts by day, as vanilla's. Probed: 44 blocks gone 14 s after she left, at night in thunder.
- **Shared:** `Rimewalk.canFreeze` is also used by the storm.

**Frosted ice**, vanilla's:
- **Melting:** `onPlace` schedules a tick 60–120 out. In light above 11 − age it ages every 20–40 ticks, and turns to water at age 3. It never melts in the dark.
- **Its `neighborChanged` melts it outright** when a neighbouring frosted ice block changes and it has fewer than 2 frosted neighbours.

## Her court and lich

**The court** (`entity/DreadCourt`, `magic/CourtRules`)
- **Waves:**
  - every 20 s with a target, up to 3 at a time;
  - weighted thrall 3 : ghoul 2 : knight 1 : scuttler 1;
  - up to `CourtRules.courtLimit` standing at once: 4 on Easy (and Peaceful), 6 on Normal, 8 on Hard (0.79.0; 6 always before), her storm's risen counted among them;
  - on solid ground 2–5 blocks off.
- **Spawning:** through `EventHooks.finalizeMobSpawn`, so they get their own rise and gear and other mods see the spawn. She commands them (`CommanderUUID`).
- **Targets:** Ice and Fire only syncs targets for a lich's minions, so every second (`DreadCourt.spread`, 0.91.0) she shares targets out among hers (her lich always takes hers):
  - candidates: every living thing within 48 of her not of the Dread (`RisenDread.dread`), not allied to her, that she `canAttack`, and not an armour stand; plus members' own targets and hers;
  - `CourtRules.spread`: at most `pursuerCap` on one (max health / 10, rounded up, at least 1; a player any number). Her target first, nearest members first; then members keep their own uncrowded target, nearest first; the rest take the nearest with room they can see within 16 (`SPREAD_RANGE`), else her target, else what they had. With no target of hers, a member hunting nothing is left be;
  - until 0.91.0 she handed every member her own target, so the whole court ran down one chicken.
- **Following** (0.91.0, `DreadCourt.follow`): once a second, a member with no target more than 12 blocks from her (the ground under her when she rides) paths to within 5 of her at 0.8 speed. Ice and Fire gives its dread mobs no follow goal. Before this, her court only strolled.
- **Ground spot:** Iron's `moveToRelativeGroundLevel` returns a point a hair under the surface (199.996 on a block top at 200). Lift it before checking the block below.

**Beater's Decree** (every 15 s)
- The member pressing an enemy closest (within 2.5 blocks) is consumed: discarded, with no loot.
- The burst does 2 + 12% (at most 20) and 4.5 s of rime within 3 blocks.
- Her court within 8 blocks frenzies: Speed I and Strength I for 6 s.
- All Dread are allied (`DreadMobEntity.isAlliedTo`), so her magic never hits her court.

**Her lich**
- **Timing:**
  - first at 600 ticks in (her cooldowns tick whenever she can act);
  - then every 1,800 ticks;
  - never while one of hers stands (she retries every 20 ticks).
- **Spawning:** on a court spot, through `EventHooks.finalizeMobSpawn`, with her `CommanderUUID`, so it gets her target.
- **Not court:** it isn't counted in her court's places, it's never burnt for the decree, and its minions answer to it, not to her.

**Scuttler climbing** (`entity/ScuttlerClimbing`; 0.41.0)
- Every `DreadScuttlerEntity` climbs walls as vanilla's spider does, done from outside (Ice and Fire's class):
  - as it joins a level, its `navigation` (a protected field, set by reflection: `ObfuscationReflectionHelper.findField(Mob.class, "navigation")`; mojmap at runtime) becomes a `WallClimberNavigation`, which heads straight for a target it has no ground path to;
  - each server tick it's against a wall (`horizontalCollision`; not riding, not NoAI) its upward motion is at least 0.2, a climbing spider's, and its fall distance is reset.
- Probed: from 6 blocks off a 4-block wall, up and on top by 3 s.

**Scuttler jockeys** (`entity/ScuttlerJockeys`, `magic/JockeyRules`; 0.98.18, the owner: "Dread thralls and dread liches can mount large enough scuttlers like skeleton jokeys")
- A goal (priority 1, MOVE) on every thrall and lich, set on join: with no target, every 20 tries it looks for an unridden scuttler within 10 (4 up and down) of size 1.0 or more (Ice and Fire's 0.5-1.65, so a little over half; its box 1.5 × 1.3 times its size), walks to the nearest and mounts within 2 + 0.75 × size. Not one with AI off, or already ridden or riding.
- The rider steers (vanilla's `Mob.getNavigation` hands a mob riding a mob its vehicle's navigation), as a skeleton its spider.
- Seated with a skeleton's riding offset, a vehicle attachment 0.7 × its scale on `EntityEvent.Size` (Ice and Fire gave them none). Its feet 1.3 × size − 0.7 over the scuttler's, its hips about level with the scuttler's back (measured: size 1.0, feet 0.6; 1.3, 0.99; 1.6, 1.38).
- **Eating ridden** (0.98.20, the owner: "The scuttlers should eat food they walk over when ridden still"): a ridden mob's moving goals stand aside (vanilla's control flags), so its `EatDroppedGoal` couldn't go after food; now a ridden scuttler bites, every `EAT_TICKS`, an item it eats within half a block of its box, in a fight too (`DreadFeeding.onRiddenTick`). Measured: 5 bread under one gone in 3 s.
- **Dread jockeys** (0.98.19, the owner: "Do add 'dread jockeys' as natural rare spawns too. Size 1+ is good"): a scuttler spawning `NATURAL` or `CHUNK_GENERATION` (so also a patrol's, a gate's and the risen: ours spawn as `NATURAL`) is noted on `FinalizeSpawnEvent` (Ice and Fire rolls its size after, in its `finalizeSpawn`); on its first tick, one of size 1.0+ carries a thrall 1 time in 20 (`JockeyRules.SPAWN_CHANCE`; under 3 in 100 of all), made through `EventHooks.finalizeMobSpawn` as `JOCKEY` (so armed as any thrall), its rising animation cleared. Thralls only: liches' natural spawning was undone at the owner's word (0.87.0). Not reachable from the dev server (a summon is `COMMAND`), so unchecked there. Checked on the dev server: a thrall and a lich each mounted the large scuttler near them within 3 s, the small one left.

**Scuttlers up walls** (`client/ScuttlerWallPose`, `magic/WallPoseRules`; 0.98.21, the owner: "Scuttlers should also orient vertically (and their riders) vertically when climbing walls. But only on surfaces more than 3-4 blocks high so it they dont constantly flip back and forth from basic block stepping vs needing to wall climb")
- Client only. Each tick a scuttler's drawn turn eases a quarter of the way (4 ticks for the whole turn, either way) toward up the wall while it's climbing (`onClimbable`, Ice and Fire's synced flag), off the ground, with a face beside it at least 4 blocks tall (solid straight up and down from the block at its middle, up to 8 each way; of the four sides, the one it faces first); else back to level.
- Drawn turned 90 degrees about the middle of its box (head up, belly to the wall), and turned to face the wall (the renderer's own turn by its body's yaw follows, which a target can pull askew). Its rider is turned with it about the same point (from where each is drawn), keeping its own yaw.
- Pushed on `RenderLivingEvent.Pre` at lowest priority, popped on Post, as `DreadKnightCrouch`. Seen in the client (2026-11-28): climbing right, but its legs still (0.98.22): a mob's walk animation runs off its movement across, so a client tick climbing works in how far it rose too (a second `walkAnimation.update` for the difference, as vanilla's own: `min(distance × 4, 1)`, 0.4).

**Scuttlers on ceilings** (`entity/ScuttlerCeilings`, `magic/CeilingRules`, drawn by `client/ScuttlerWallPose`; 1.0.22, the owner: "Scuttlers can now climb upside down while keeping orientation correct including riders and their upside orientation to match", and "Crawl and drop" for what they do there)
- **Clinging:** one off the ground, not in water, riding nothing, with a ceiling within 0.3 of its top and 1.5 of air below, and nothing it hunts above it, clings: Minecraft's no-gravity flag (synced, so clients know) and `dreadpatch:ceiling_since` in its persistent data (ours to undo; a save keeps both). It gets there up a wall, as a spider.
- **Waiting:** hunting nothing it stays put, every 10 ticks looking 12 across and 12 down for the nearest it would go for in sight (`prey`: a court's, what `SummonedCourt.mayFight` allows; a wild one's, anything not of the Dread, as Ice and Fire's do; `TargetingConditions.forCombat`), and takes it as its target. Ice and Fire's own targeting wants a path, and there's none from up there (probed: a zombie below went unnoticed). It gives up after 20 s idle.
- **Crawling:** hunting (its target, or its rider's), it's steered from its tick: navigation stopped, moving straight toward it across at 0.6 of its speed, pressed up (0.02), facing the way it goes. Over it (within its half-width + 1 across) it lets go with a push of 0.15 toward it, dropping on it. It lets go too when the ceiling ends, its target is above it, after 30 s hunting, or riding or AI off; then not again for 3 s.
- **Riders** hang beneath it, mirrored about its middle (`hungY`). Minecraft seats a passenger after the passenger's tick event (`rideTick` fires it, then `positionRider`), so moving one there did nothing (probed: a thrall suffocated in the ceiling); its vehicle attachment is mirrored instead (`onSize`, lowest priority, after a jockey's or knight's own), its box refreshed as its mount takes to or leaves the ceiling, on both sides.
- **Drawn** upside down (client): eased over 4 ticks as the wall turn is, while it clings (no gravity, off the ground, a ceiling at its top), rolled half a turn about the way it faces, about the middle of its box, so it keeps its heading; a rider about its own middle. Not turned to a wall meanwhile.
- **Steps** (1.0.25, the owner: "Scuttlers should treat vertical or when upside down 1 block tall or less obstacles to be walked over with spider climbing so scuttlers do not fall trying to jump 'up'"): crawling, one stopped by something hanging down (`horizontalCollision`) moves forward 0.4 (at most 0.3 of its width) and down as little as clears it, in eighths to a block and a little (`stepDown`), still clinging; more than that, it lets go (it pressed on into it until it tired, before). One whose ceiling ends over it steps up as little as reaches a higher one (`stepUp`), and keeps clinging while anything's in the way of that (the lower one's edge, over a sliver of its box: else it let go at the edge, probed). Up a wall, one with something within 0.3 over it finds the wall it's on (the side it touches nearest its facing) and looks out from it in tenths to 1.2 for room to rise 0.3 with the ledge's face beside it (`ledge`): there, once it's stopped from above, it's moved out and on up (0.2), and it doesn't cling under that ledge (it did: it reached the ledge's underside while still hunting, then waited there). And one beside a wall it can climb, carrying no one, has its jump taken back (`LivingJumpEvent`, its rise zeroed): it climbs instead. Probed: steps both ways on a ceiling a block apart, and round a ledge a block deep (one run in three the scuttler wandered off rather than hunting, so the smoke check gives it two tries).
- **Ducking:** one climbing or clinging keeps its pose (`Ducking.updatePose`): shrinking there took it off the ceiling.
- **Their boxes** (found here): Ice and Fire sizes scuttlers and beasts through `getAgeScale` but never refreshes their box, so every one kept a size-1 box (a scuttler's 1.5 × 1.3) until something else refreshed it, drawn at its own size. `DreadSizes` fits the box as one joins a level and each second after. 1.0.20's check of the largest scuttler ducking had passed on the small box.
- **Probed:** a size-1 scuttler on a 5-high room's ceiling waited, then crawled 12 to a zombie summoned below and dropped beside it; the largest, ridden by a thrall, clung with the thrall beneath it, still riding, unhurt; its box 2.15 tall.

**Knights on scuttlers** (1.0.22, the owner: "Max sized scuttlers can carry dread knights"): the jockeys' goal on knights too, for scuttlers of 1.5 and over (`JockeyRules.KNIGHT_MIN_SIZE`: the largest tenth, 2.25 × 1.95 up), after their own Dread Horse goal (priority 0); seated as on a horse (`DreadKnights`' attachment, not the jockeys'). Probed: a knight mounted a 1.65 within 15 s and none a 1.2.

**Riding the Dread's larger mounts** (1.0.23; `entity/PlayerMounts`, `magic/RideRules`, `ScuttlerJockeys`). The owner: "Players can ride large enough scuttlers but only their own tammed ones" (asked whose: "Their court's"); "Add riding to large enough dread beasts and dread fish, likely just the rime wyrm alpha type variants" (asked who rides them: "Players and the Dread").
- **Large enough** (`PlayerMounts.large`): a scuttler of 1.0 and over (as the jockeys'), a beast of 1.2 and over (Ice and Fire's 0.85-1.35, so the largest three in ten; 1.44 × 1.08 up), a Dread Fish that's a Rime Wyrm.
- **The Dread:** the jockeys' goal finds any of them for a thrall or lich (a knight only a scuttler of 1.5+), reach 2 + half its width for a beast or fish. Never a player's court's mount, unless the rider is of the same court. Probed: a thrall mounted a 1.3 beast in 15 s and none a 0.9.
- **Players:** `PlayerInteractEvent.EntityInteract`, server side, main hand empty, not sneaking, on their own (`SummonedCourt.serves`) large mount not riding anything: they climb on (one of their own court on it gets off first; anyone else's, no). Off by sneaking (vanilla's `Player.rideTick`). Ice and Fire's dread mobs have no interact of their own.
- **Steering** (the owner: "Player steers by default - but maybe a short cooldown of 3-5 seconds and the scuttlers ai takes over acting on its own until the player gives directional inputs again. Attacking, item usage, spell casting etc should not swap the scuttlers ai"): a mob ridden by a player is still driven by its own AI on the server (`Mob.getControllingPassenger` is only ever a mob), and a riding client sends its move keys every tick (`ServerboundPlayerInputPacket` to `ServerPlayer.setPlayerInput`: `xxa`, `zza`). `onPlayerTick` notes when they're last pressed; `SteerGoal` (priority 0; moving, looking, jumping; on every scuttler, beast and Dread Fish as it joins) runs while that's within 80 ticks (4 s), sending it 3 blocks ahead the way the keys point, turned by the player's facing as their own walking is (`RideRules.steer`), and holding it still with none pressed; a Rime Wyrm in water goes the way they look, up and down too. After it, its own goals have it: its court's (fight with the caster, follow). Attacking, items and casting press no move key.
- **Jumping** (1.0.25, the owner: "allow jumping for scuttle jockeys and when player mounted"): a riding client sends its jump key with its move keys (`ServerboundPlayerInputPacket`, which sets the protected `LivingEntity.jumping`, read by reflection); it counts as a move key, and `SteerGoal` jumps its mount from the ground (not a Rime Wyrm). A mob's mount already jumps where its rider's path asks (the rider is handed its mount's navigation and move control, which jumps the mount), and a ridden scuttler is spared the jump rule of `ScuttlerCeilings` above.
- **Not on ceilings:** a scuttler with a player on it doesn't cling (`ScuttlerCeilings`): its steering would fight the crawl.
- **Not probed:** a player's riding needs a client (testing.md).

**Christmas hats, 1.0.25:** a scuttler's on the end of its abdomen (the owner: "maybe put the hats on top of their 'butts'lol?"): `ScuttlerDuckModel` notes the abdomen's frame as drawn (`Body2` to `Tail1`, once a frame, its glow layer drawing it again) and `SantaHats` draws there, 0.55 across in its 13 by 13 end, standing out of it and drooping off its back, so it follows its walk, its duck, walls and ceilings; with no frame noted (its model not ours), behind and above, by its body. A ghoul's smaller (0.42 of its scale) and cocked 24 degrees to its left or right by its UUID (`HatRules.left`; "worn on one side or corner ... gives em a rushed look").

**Christmas hats** (1.0.24; `client/SantaHats`, `magic/HatRules`, `christmas_hats` under `[holidays]`). The owner: "For holiday xmas spirit, add a toggle to let some dread mobs spawn wearing christmas themed gear variants, including red or green santa hats. Rimefrost dragons too just keep the scale under control, it can be a little comically small haha"; asked how far, "Hats only".
- **Who:** with it on (off by default), 35 in 100 of the thralls, ghouls, knights, liches, scuttlers, beasts and Rimefrost dragons, and always the queen and Syndrigossa; red or green. Read from each one's UUID (`HatRules`, mixed), so every client agrees with nothing sent, a mob keeps its hat through saves, and turning it on gives the ones already about theirs. The value is a server one: NeoForge sends server configs to clients.
- **Drawn** on `RenderLivingEvent.Post` at highest priority (inside our own poses: a ducking lean, a scuttler on a wall or ceiling, popped after). Not part of any model (Ice and Fire's are its own): set by the eyes, turned with the head's yaw and pitch; a scuttler's and beast's forward of its eyes by its width, tipped back; a Rimefrost dragon's on Ice and Fire's `getHeadPosition` (its breath's), 0.6 across whatever its size. Boxes in vertex colours on a 2 × 2 white `DynamicTexture` (`dreadpatch:dynamic/santa_hat`): a white brim, five tiers drooping back, a white pompom.

**Scuttler bolts** (`entity/ScuttlerBolts`)
- Every Ice and Fire `DreadScuttlerEntity` spits a weak bolt: 3 + 4% (12% of missing health since 1.0.3, the execute, `spells.md`), and 2 s of rime.
- At its target 3–12 blocks off, in sight, every 60–80 ticks. The next time is kept in its persistent data.
- Not while it's rising.
- It runs from `EntityTickEvent.Post`, since the class is Ice and Fire's.
- **Dread Liches too** (1.0.21, the owner: "Dread Liches can fire a weaker withering rimebolt attack scaled like the scuttlers but on roughly double the cooldown so its lich skulls remain its primary attack. Its withering rimbebolt can heal its dread lich caster"): the same bolt (`spit`), every 120-160 ticks (its skulls every 100), 3-16 blocks off (it keeps its distance), not while rising, a lower cast sound. The bolt heals its shooter on a hit and its Withering Rime feeds them (`WitheringRimeBolt`), so a lich's heals the lich. Probed: 2-3 bolts in 15 s beside its one skull a cast, healing it from 10.

**Scuttler webs** (`entity/ScuttlerWebs`, `entity/ScuttlerWeb`, `block/DreadWebBlock`, `magic/WebRules`; 0.75.0)
- **The owner** (Feature_Dump_11-24): "Scuttler Web Shots: Implemented via temporary/self-cleaning web or snare projectiles so arenas and bases aren't permanently choked with cobwebs, tuned to avoid frustrating movement stunlock."
- **The shot:** every `DreadScuttlerEntity` (not rising) with a live target 4-24 blocks off in sight (0.75.1; 12 before), at most every 100-160 ticks (0.75.1; 200-300 before) (`dreadpatch:next_web`, persistent), not in a tick it spat a bolt (`NEXT_BOLT - now >= COOLDOWN`), and never at a target standing in a cobweb or dread web: a `ThrowableItemProjectile` drawn as a cobweb (`ThrownItemRenderer`), lobbed (velocity 1.1, aimed 12% of the distance high, spread 2), harmless.
- **Their reach and pace** (0.75.1, the owner: "engage via web spit much further away - 24 ... reduce the time inbetween the scuttlers spit to be 5 - 8 seconds. Increase their movement speed by 10%"): as each joins a level, transient modifiers raise its `follow_range` (Ice and Fire's 12) to 24, so it notices and hunts what's that far, and its speed by 10% (`ADD_MULTIPLIED_BASE`: 0.34 to 0.374). Its bolt keeps its 3-12.
- **Where it lands** (an entity: its block; a block: the face's neighbour): a `dreadpatch:dread_web` if that block is air and `EventHooks.canEntityGrief` (its scuttler's) allows.
- **The web:** no collision, no item, no loot, `PushReaction.DESTROY`, cobweb's sound; holds `makeStuckInBlock(0.4, 0.15, 0.4)` (a cobweb's 0.25, 0.05) on all but the Dread (`RisenDread.dread`); a scheduled tick 60 ticks after it's placed removes it (scheduled ticks are saved, so a reload doesn't keep it). Drawn as vanilla's cobweb through `dread_recolor` (cutout `cross`).

**Dread knights grown** (`entity/DreadKnights`, `client/DreadKnightCrouch`, `magic/KnightRules`; 0.75.0)
- **The owner** (Feature_Dump_11-24): "Scaled 50% larger, move faster, adjust step height to match size, and can duck into 2-block-tall hallways and still attack (keep bounding box, reach, and pathing honest so they don't hit through solid walls or wedge on doorways)"; then "should not be 50% faster, keep them the same speed or at most an 8th faster. They should also duck like a player to 'squeez' into lower areas."
- **Size and speed** (every `DreadKnightEntity`, as it joins a level; transient modifiers, so old ones grow too): `generic.scale` +50% (`ADD_MULTIPLIED_BASE`: Ice and Fire's 0.6 x 1.8 becomes 0.9 x 2.7, and its model, gear and melee box with it), `movement_speed` +12.5% (0.25 to 0.28125), `step_height` +0.4 (to 1.0: "to match size", read as a full block).
- **Crouching:** each server tick (standing or crouching, not riding) it crouches (`Pose.CROUCHING`) when its standing box, above its crouched height (1.8), would meet a block where it is or at its path's next node (else 0.6 along its motion), and stands when neither would. `EntityEvent.Size` gives a crouching knight a box 1.8 tall (eyes 0.85 of it). Its navigation (set by reflection, as the scuttlers'; since 1.0.9 `Ducking.DreadNavigation`, shared with the queen and keeping the old one's `canFloat`) plans with a `WalkNodeEvaluator` whose `entityHeight` is its crouched height's (2), so it paths into 2-high passages.
- **Honest reach:** Ice and Fire's knight uses vanilla's `MeleeAttackGoal`, which strikes only within its (scaled) attack box and with a line of sight from its eyes; crouched, its eyes are lower too.
- **Heft** (0.98.15): `dreadpatch:knight_heft`, +0.8 knockback resistance (`KnightRules.KNOCKBACK_RESISTANCE`), transient like the rest. A hit dealing no damage (a snowball or an egg: `LivingIncomingDamageEvent` at 0) is remembered for that tick, and the `LivingKnockBackEvent` that follows it is cancelled. Checked on the dev server: a snowball moves a knight 0 (a zombie 2 blocks), a 0.5-damage arrow 0.24.
- **Mounted** (0.98.17, the owner: "double check dread knights sitting above dread horses. Now that dread knights are larger, should dread horses be scaled up too? Im thinking yes to share the scale"): Ice and Fire gave the knight's type no riding offset, so it stood on its horse's back (its feet 1.6 over the horse's, the hips a block over the saddle; a zombie's 0.9). Now `EntityEvent.Size` gives its dimensions a vehicle attachment of a zombie's 0.7 (`KnightRules.RIDING_OFFSET`, scaled: the size given there already is), which Minecraft subtracts from the seat. Dread horses get `dreadpatch:horse_scale` +0.5 (as the knight's), so the seat is 2.4 − 1.05 = 1.35, a zombie's on a horse, grown 1.5 times. Ice and Fire's `DreadAIRideHorseGoal` took any `AbstractHorse` not ridden within 16 (a player's, taming it) and looked only when the world's clock was a multiple of 4, which never lined up with the ticks goals are tried on for half the mobs (a parity of the server's clock and the id), so half the knights never mounted; it's replaced on join by `RideDreadHorseGoal`, the same but for Dread Horses alone, scanning every other try and mounting within 3 (Ice and Fire's 2, the two grown). Checked on the dev server: seat 1.35; a knight with a living horse nearer rode the Dread Horse. **0.98.20** (the owner's pictures from the client): it still sat a little high, so the offset is 0.85 (seat 1.125); and mounted it couldn't strike a rabbit or a chicken at its horse's side. A mob riding a mob is handed its mount's look control (`Mob.getLookControl`), so the horse turned its head and the knight's own pitch stayed at 30 degrees (measured; the rabbit needed 63), while Better Mob Combat aims its swing along the rider's own facing. So each tick a mounted knight with a target within 12 faces it itself (`DreadKnights.aimFromSaddle`: yaw, head and pitch), and so does a thrall or lich on a scuttler. Its reach was enough (measured: hit at once, no extra reach). Without Better Mob Combat none of this mattered: vanilla's `Mob.getAttackBoundingBox` for a rider runs from its mount's feet to its own top. **0.98.22** (the owner: "dread knight horses should be ridden faster"): `dreadpatch:ridden_horse_speed` +25% on a Dread Horse while a knight rides it, looked at once a second (a mob's pace goes about with the square of its speed: 0.3 was 1.14 times a knight's 0.28 afoot; 0.375 about 1.8 times).
- **Swings under Better Mob Combat Reimagined** (0.98.15, `client/DreadSwingArms`): that mod cancels a mob's vanilla swing and plays a Better Combat attack on it through playerAnimator (it makes every mob an `IAnimatedPlayer`), posing the arms of vanilla `HumanoidModel`s and of other models whose fields or children are vanilla `ModelPart`s named like arms (`GenericHumanoidModelCompat`). Ice and Fire's are Uranus `AdvancedModelBox`es, so it found nothing and logged nothing; playerAnimator's held-item mixin still turned the sword in the still hand (the owner's "flick their wrist and sword sideways"). So the knight's, thrall's and lich's renderers get our subclasses of Ice and Fire's models (`LivingEntityRenderer.model`, on `AddLayers`): after Ice and Fire's pose, each arm takes the animation's `rightArm`/`leftArm` position and rotation (`get3DTransform`, as `AnimationApplier.updatePart` sets a vanilla part). Only the arms: Ice and Fire's body is the parent of the arms, head and legs, so the animation's torso would turn the whole mob. Without that mod no animation plays and Ice and Fire's own swing stands. Needs a look in the client.
- **Reach under Better Mob Combat Reimagined** (0.85.0, the owner: "Verify/add compensated melee attack reach/range"): that mod's swing (`MobCombatMath.attackRange`) reaches 2.5 blocks plus its config's `additionalAttackRange` however large the mob, from its shoulders, unless the weapon carries `entity_interaction_range`, which it adds to 2.5 instead. So with it loaded, a knight's main-hand stack gets `dreadpatch:knight_reach` +1.25 (`KnightRules.reachBonus`, 2.5 × the scale bonus) in its attribute modifiers (on join and on a main-hand change; the old stack's taken off), and `LivingDropsEvent` takes it off its drops. Without that mod nothing is added. A weapon with Better Combat's own `range_bonus` loses it on a knight (that mod reads one or the other).
- **Drawn crouched** (`client/DreadKnightCrouch`): Ice and Fire's model can't be posed from outside, so a crouched knight leans 25° forward from its feet (about the axis up x its body's facing) and is squashed (`drawnSquash`) to stand 1.8 tall; pushed on `RenderLivingEvent.Pre` (lowest priority), popped on `Post` (only what was pushed).
- **Seen:** standing in a room, its eyes (2.3 up) are above a 2-high tunnel's roof, so it can't see a target down one: it follows one it already has (the smoke test provokes it) or wanders in.

**The Dread's hits and the one-source cap** (`effect/DreadHits`, `magic/DreadDebuffs`; 0.73.0)
- **The owner** (Feature_Dump_11-24): scuttlers "Low-chance roll for Withering Rime II (matching Syndrigossa's bite) plus a 2-second, non-stacking frost/freezing proc on bite (refreshes rather than stacking)"; heavy knights "Low-chance roll for Withering Rime"; "All Other Dread Mobs: Match the Dread Phantom's debuff odds"; "A player can only suffer one active source of Withering Rime or frost/rime debuffs at a time"; multi-target healing "open to debate/configuration".
- **The hit** (`LivingDamageEvent.Post`, damage over 0): a melee hit (`mob_attack` or `mob_attack_no_aggro`, its direct entity its attacker, not a projectile) by anything `RisenDread.dread` but the queen, Rimefrost dragons, dread phantoms and Rime Eels (their own rules). Two rolls, apart:
  - a `DreadScuttlerEntity`: Withering Rime II (amplifier 1) for 3 s at 8%; Rimefrost II (`HEAVY`) for 2 s at 35% (vanilla's `addEffect` renews it with a longer remaining time, never raises it);
  - a `DreadKnightEntity` (every hit: Ice and Fire's knight has no separate heavy attack): Withering Rime for 3 s at 8%; Rimefrost II for 3 s at 13% (0.73.1);
  - the rest: Withering Rime 3 s at 5%, Rimefrost II 5 s at 5% (0.73.1; 0.73.0 had the phantom's 15% and 35%).
- **The cap** (players only, `MobEffectEvent.Applicable` at low priority, after the Dread's own refusal): while a player has Withering Rime or Rimefrost, a laying by another source than the one recorded is `DO_NOT_APPLY`. The same source may renew it; the queen and Syndrigossa always land theirs (so a pack's never keeps her siphon from her). The source is recorded on `Added` (by UUID, per effect; weak map, server only) and forgotten when it's removed or runs out. A laying with no source (the weather, rimefire) is no one's: it always lands and doesn't change the record; a player with an effect and no record (after a relog) takes the next one.
- **Her siphon over several targets** (`RimeSiphon.feed`, the config's `[siphon]`): `siphon_max_targets` (5 since 1.0.11; `siphon_targets`, 0, every one, until then) lets only that many feed her, the nearest her first; `siphon_split` (false) divides each target's heal by how many feed her, so together they heal her what one would. Counted over everyone in her level within 32 blocks carrying her Withering Rime.
- **1.0.12, in quarters** (the owner: "Change the Siphon scales into .25's, allowing two values per difficultly basically. The tunning on this needs the fine adjusters for now"): `siphon_heal_scale` gone; `queen_siphon_easy/normal/hard` (0.5 / 1 / 1.5), `dread_siphon_easy/normal/hard` (0.5 each) and `bolt_siphon` (0.5), each rounded to the nearest 0.25 where read (`DreadDebuffs.quarters`): the queen and the rest of the Dread set apart on each difficulty (read as the owner's "two values per difficulty"). `RimeSiphon.heal`/`dreadHeal` read them.
- **1.0.13, scales again** (the owner: "Siphons settings: I was not clear - The scale is 0, .25, .5, .75, 1"): each of 1.0.12's settings is a scale of its base, 0 to 1 in quarters (`DreadDebuffs.siphonScale`, `siphonHeal`): `queen_siphon_scale_easy/normal/hard` of her 1 / 2 / 3 (`RimeSiphon.HEAL_*`), `dread_siphon_scale_easy/normal/hard` of the rest's 1 (`DREAD_HEAL`), `bolt_siphon_scale` of a shooter's 1 (`BOLT_HEAL`), all 0.5 by default (so 1.0.11's and 1.0.12's numbers). New keys, so a config holding 1.0.12's plain heals (1, 1.5) doesn't read them as scales.
- **1.0.26, sliders** (the owner: "Change the withering rime healing mod config changes to sliders instead of text field inputs that have pre-determined values"): `client/DreadConfigScreen`, registered in place of NeoForge's `ConfigurationScreen::new`, is NeoForge's screen with its own section class (`createSection` copied so sub-sections are ours too). Its `createDoubleValue` gives the seven heal scales (`queen_`/`dread_siphon_scale_*`, `bolt_siphon_scale`) an `OptionInstance` slider over 0-4 quarters, shown as 0 / 0.25 / 0.5 / 0.75 / 1, writing the quarter back as a decimal: NeoForge only slides a whole-number range, and changing the values' type would have reset players' files. Their labels lost "(0-1)".
- **Her boss bar's notch** (1.0.12, `world/BossNotch`, `client/BossNotchClient`; the owner: "Give Sindragossa's health bar a notch or indicator thats subtle to indicate her 50% hp mark, same with the Queen"): a bar carries nothing to know it by, and hers is Ice and Fire's (`DreadQueenEntity.bossInfo`, private, read by reflection), so `startSeenByPlayer` (hers and Syndrigossa's) sends the player's client the bar's id (`Notched`). NeoForge's `CustomizeGuiOverlayEvent.BossEventProgress` comes before vanilla draws each bar, so the client only notes where ours are there, and after the `BOSS_OVERLAY` layer (`RenderGuiLayerEvent.Post`) draws a 1-pixel charcoal tick (alpha 0xB0) across each at x + 91, a pixel past the bar above and below. Ids are forgotten on logging out.
- **1.0.11, every siphon halved and capped** (the owner: "Cap healing from withering rime sources to 5 max and reduce its heal by half ... OR add adjusters into the ingame mod config"; asked: everyone, configurable): `siphon_heal_scale` (0.5) scales every Withering Rime heal (hers, so 0.5 / 1 / 1.5; every other Dread mob's, 0.5; a bolt's shooter's, 0.5); `siphon_max_targets` caps every other Dread mob too (their own targets, the nearest; `RimeSiphon.nearerTargets`), and `bolt_heal_targets` (3) the bolt's shooter (`BOLT_TARGETS` until then). The key was renamed so worlds whose config held the old 0 take the 5. Hearthblood (gear.md) lets heals through Withering Rime.

## Her model and rendering

**`client/DreadQueenModel`**
- **Origin:** Ice and Fire's unused `ModelDreadQueen` (LGPL-3.0, branch 1.18.2 of AlexModGuy/Ice_and_Fire), rebuilt as a vanilla `HumanoidModel`:
  - the same boxes and texture offsets;
  - extras (headware, chestplate, necklace, cloak, sleeves, robe) hanging off the vanilla parts;
  - an empty `hat`, because `HumanoidModel` requires one.
- **Her bust** is ours:
  - two 4×4×3 boxes on the chestplate, tipped forward and splayed, with a gap between them for the pendant;
  - in the chestplate's armor from rows 39–45 of her texture;
  - rows 32–38 hold the chestplate's cut-out straps and neckline, so faces taken from there would show holes.
- **Her outfit hidden** (0.81.0): headware, chestplate (bust and necklace with it), cloak, sleeves and robes kept but not drawn (`visible` false), since she wears her regalia over her body: `DreadQueenRenderer.RegaliaLayer` draws its four pieces (`QueenArmorModels.plain`, posed from hers) in `RenderType.armorCutoutNoCull(QueenArmorModels.TEXTURE)`. Her arms are slimmer than a player's, so the vambraces stand a little off them.
- **The spawn animation:** Ice and Fire's `DreadBaseModel.animate` + `setRotationAnglesSpawn`, redone on vanilla parts in `client/RisePose`.

**Previewing a model change** before a release: render its quads offline.
- A throwaway test dumps a baked model's `ModelPart.render` through a recording `VertexConsumer`.
- A Python script rasterizes the quads with the texture.
- Otherwise a missing or misnamed part only shows up as a crash when a client loads.

**`client/DreadQueenRenderer`**
- A `HumanoidMobRenderer`, so held items come with it.
- Ice and Fire's texture, her regalia's layer (0.81.0), plus an `EyesLayer` for `_eyes`.
- `_inactive` and `_injured` aren't used yet.

## Her staff and sword

Both are Ice and Fire's items, changed through default components and events. The components come from `ModifyDefaultComponentsEvent`, so stacks already dropped get them too: a stack stores only changes.

**The staff** (`item/DreadQueenStaff`, `magic/PermafrostConduit`)
- **Spells:** `irons_spellbooks:spell_container` holds three of her spells (bolt, crown, Summon Court), locked at level 3: `create(3, true, false)`.
  - That puts them on the spell wheel, not "must equip".
  - "Must equip" would keep them off the wheel in hand (Iron's `SpellSelectionManager`).
- **Casting:** `casting_implement`. Iron's casts the selected spell on right-click with any item that has it.
- **Attributes:** in the main hand, +15% Ice Spell Power, +5% Rimefrost Spell Power (0.51.0) and +10% Cooldown Reduction (`ADD_MULTIPLIED_BASE`).
- **Locked in:** the spells can't be taken out, because the Inscription Table takes only `SpellBook`s.
- **The conduit:** on `SpellOnCastEvent` (players only, before the mana is taken):
  - an Ice spell (or Rimefrost, since 0.51.0), the staff in the main hand, standing on or in `#dreadpatch:permafrost` (`#minecraft:ice`, `#minecraft:snow`, and Ice and Fire's dragon ice and frozen ground);
  - costs 20% less;
  - Iron's checks the full cost before the cast.

**Her staff's tooltip (`client/StaffTooltip`, 0.50.0):** with up to three spells Iron's (`ClientPlayerEvents.handleImbuedSpellTooltip`) writes each in full via `TooltipsUtils.formatActiveSpellTooltip`: a blank line, its name, its unique info, cast time, mana, cooldown, with its header inserted after the first blank line; four or more it lists a line each with Shift for the selected one. For her staff only, at `EventPriority.LOWEST`, that block (found by Iron's header key, its length recomputed from the same formatter) becomes a blank line, the header, a line a spell, and a "hold Shift" line; with Shift, each spell's details under its name, indented, no blank lines.

**The sword** (`item/DreadQueenSword`, `magic/RimeCombo`, `effect/BrittleEffect`, `client/SwordGuardPose`)
- **Attributes:**
  - attack modifiers on vanilla's base ids (`Item.BASE_ATTACK_DAMAGE_ID`/`_SPEED_ID`), so tooltips add the player's base;
  - +0.5 `entity_interaction_range`;
  - `unbreakable`.
- **Thermodynamic Theft:** on `LivingDamageEvent.Pre` from a `player_attack` or `mob_attack`, sweeps included.
- **Glass-Rime Shatter:**
  - counted per wielder, per target: up to 16 targets, each count lapsing 100 ticks after its last strike;
  - until 0.10.1 it counted strikes in a row, which a Better Combat swing through a crowd reset.
  - Player strikes count only:
    - at ≥ 0.9 charge (NeoForge resets the charge after the attack, so it's still readable in `Pre`);
    - on the swing's own target, recorded in `AttackEntityEvent` (vanilla's sweep hurts others with the same damage type).
  - A target is chilled if it has Withering Rime or `TicksFrozen` > 0, checked before this strike's rime lands.
- **The guard:**
  - **Starting it:** `RightClickItem` starts using the sword, and `LivingEntityUseItemEvent.Start` makes the use last 72,000 ticks (a sword's is 0).
  - **Not when** the off hand `hasOwnUse`: a use animation, a `BlockItem`, a `ProjectileItem`, an ender pearl, or a casting implement.
  - **Our own blocking:** the use animation stays `NONE`, so vanilla's `isBlocking` is false. Ours rises 5 ticks after starting (`72000 - remaining`).
  - **What it stops:** it cancels `#dreadpatch:fire_drinking_guard` from the front, by vanilla's shield test, unless the damage `bypasses_shield`. The tag holds:
    - `#minecraft:is_fire`;
    - `#neoforge:is_magic`, with Iron's schools;
    - optional `iceandfire:dragon_fire`, which Ice and Fire doesn't tag as fire.
  - **Charging:** a stopped hit sets `dreadpatch:frost_charge` and a glint, and the next full strike shatters at once.
  - **The pose:** an `IClientItemExtensions`. Ice and Fire registers none for the sword, and a duplicate would throw, so ours is caught and logged.

**Better Combat** (in the owner's pack, and in the dev runs since 2026-11-16)
- Its server handler restores the attack charge before each target in a swing, and attacks each through `Player.attack`.
- So each target gets its own `AttackEntityEvent`, as the swing's own target.
- Its range is `entity_interaction_range` plus the weapon's.

## The queen and her dragon

**Mounting** (`entity/SoulTether`)
- **When:** a queen spawned as the boss (`DragonAge.spawnsAncient`), or with `WithSyndrigossa:1b`.
- **On her first server tick:**
  - she raises a Syndrigossa, before Uranus sends her rise, which is then cleared;
  - bonds the two (UUIDs saved on each);
  - and rides it.
- **Seating:** Syndrigossa seats a `DreadQueenEntity` passenger at `getRiderPosition()` plus her height, instead of shaking her as prey. 0.24.0 left off the height and put her inside the dragon's body, out of reach.
- **Flying with her aboard:** takeoff, Shatter-Spine, and Ice and Fire's flight checks ignore a queen aboard (`carriesOthers`).

**In the saddle**
- Her `KeepDistanceGoal` stands down.
- She casts as on foot.
- Her court rises on the ground under her (`DreadCourt.findSpot`, searching 64 down).
- The two share prey every second.

**Getting down**
- **Forced landing:** at half its health, with her aboard, the dragon is forced down (`doesWantToLand`; flying turned to hovering; no takeoff).
- **On the ground:** she `leaveSaddle`s, and the dragon is grounded for 200 ticks.
- **Backstop:** at half her own health, or thrown off in the air, she Barrow-Steps to the ground, or gets Slow Falling if there's nowhere to land.
- She never remounts.

**The tether, and targets**
- **Tether:** her Rime siphon and its breath siphon heal half each, while the other lives within 28 blocks.
- **Dropping bad targets:** each tick, both drop a target they can't attack (a player gone creative, one of the Dread).
  - A target handed over by the other, or kept from before, isn't rechecked by a target goal.
  - The owner had Syndrigossa breathing at them in creative.

Drawing her in the saddle: [dragons.md](dragons.md), Riders.

## What her defeat stirs (`world/Escalation`, `client/DefeatStormClient`, `magic/EscalationRules`; 0.62.0)

- **The owner** (the dump's "Post-Defeat Overworld Escalation"; asked: the storm "should last about 30-60 seconds varying"): a defeat is her `LivingDeathEvent` (not cancelled) by anything but `generic_kill` (`/kill`) or `fell_out_of_world`, in any level (`EscalationRules.defeat`).
- **The Mausoleums stir:** the world's first defeat sets `DreadlandsData.queenFallen` (saved under `Escalation`, in the overworld's data) for good and tells every player (`message.dreadpatch.queen_fallen`). From then, in the overworld, on the Dreadlands' 200- and 2,400-tick rolls (`mausoleum_dread`, one in 12, ours; `patrols`), a player near a Mausoleum (`#dreadpatch:mausoleums` = Ice and Fire's `mausoleum`, `findNearestMapStructure` within 12 chunks, its chunk middle within 128 + 48; searched only after the roll comes up) gets 1-3 of the Dread, or a patrol, 24-48 off on ground (`DreadlandsSpawns.ground` with a filter) within 128 of its middle (the dump's "100-to-128": ours, 128), in `#c:is_cold` or `#c:is_snowy`, in a snow layer or on `#minecraft:snow`, `#minecraft:ice` or dreadstone (`#dreadpatch:dread_gate_frame`), outside any village piece (ours: Ice and Fire's Dread attack villagers). The Dread cap is `dread_cap`'s.
- **The defeat storm:** each defeat, if `defeat_storm_hours` (6, real time) have passed since the last one began (`DreadlandsData.lastDefeatStorm`), sets `defeatStormUntil` (overworld game time, so sleeping, which sets only the day's time, doesn't end it; no vanilla weather) 600-1,200 ticks on, and sends every client `DefeatStorm(until)` (also on login and on changing dimension). Every 20 ticks while it lasts, every overworld player (not spectating) with the sky over their eyes, in a cold or snowy biome (unless `defeat_storm_cold_only` is off), not in her full regalia (with `regalia_eases_weather`), gets 60 ticks of Rimefrost I, ambient. Nothing else: no damage, freezing, raising or griefing.
- **On the client** (`DefeatStormClient`, the same test, eased over 40 ticks): fog to 48 (never further than it was) in ash grey × the sky's light, unless her crown's sight clears storms; snowflakes blown along the ground on the Dreadlands' daily wind (5 a tick within 14 blocks); and `DreadlandsAmbience` in its defeat-storm mode, its loop and ice cracking only (no rumbles, whispers or roars), not while a Whiteout Dominion's wind plays (the dump's guard against "duplicate wind tracks").
- **`/dreadpatch escalation [storm [seconds] | reset]`.**

## The Dread's weather in the overworld (`world/DreadWeather`, `client/DefeatStormClient`, `client/DreadWeatherAlert`, `magic/DreadWeatherRules`; 0.89.0)

- **The owner** (Feature_Dump_11-27): "Dread Weather Config: Add two config toggles (both false by default): cold biomes only, and any Overworld biome (reduced chance in hot climates)"; "Visually identical storms with Overworld Rime Lightning, temporary snow layers, zero Whiteout Dominion damage, standard spawns in cold biomes, small mixed lesser Dread spawns in non-cold biomes, and Nether/End unaffected"; the ten warnings (Syndragossa spelled Syndrigossa, as the mod has her).
- **When:** with `dread_weather_cold` or `dread_weather_anywhere` on, an overworld rain starting (seen tick to tick) is a dread storm one time in `dread_weather_one_in` (3, ours), until it stops raining; one in three of them (`HOT_REACH_ONE_IN`) reaches `#c:is_hot/overworld` too. Saved in `DreadlandsData` (`Escalation` tag: `DreadWeather`, `DreadWeatherHot`, `DreadSnow`). Where it reaches (`DreadWeather.reaches`, `DreadWeatherRules.reaches`): `Escalation.cold` (cold or snowy) with either switch; anywhere else only with `anywhere`, the hot only in a storm that reaches them.
- **Server** (`LevelTickEvent.Post`, overworld only): every 20 ticks, each player it reaches gets the Dreadlands' snow's Rimefrost under the sky (I, II in thunder, a step less in her full regalia with `regalia_eases_weather`; no damage), and 4 snow layers within 24 on air over ground that holds one, not over fluid, recorded (2,000 at most). In thunder, a 1 in 400 a tick of `DreadlandsStorms.strike` within 48 (the visual bolt, `thunderHit`, rimefire). Every 200 ticks, the Dreadlands' Dread roll (`dread_spawns_snow`/`_storm`): cold, a group as there (`raiseLoose`, `dread_cap`); elsewhere 1-2 of thrall, ghoul, scuttler, beast (natural spawns, `finalizeMobSpawn`). Once it's over, 8 recorded layers a tick are removed where they're still snow (unloaded ones moved to the back).
- **Client:** `State(on, hot)` (on start and end, login and dimension change) drives `DefeatStormClient`'s look where it reaches the camera under the sky: the Dreadlands' snow fog (56 to 24 by the thunder level), the blown rime, the ambience's storm mode. Vanilla's rain or snow still falls by the biome. `Alert(line)`, sent at the start to each player it reaches, shows `message.dreadpatch.dread_weather.<n>` above the title layer, 1.5×, a third down, 160 ticks (20 in, 50 out), its colour drifting through frost white and the cyans.
- **`/dreadpatch dreadweather start|stop`:** start sets rain (6,000 ticks) and starts one whatever the roll; it still reaches only where the switches let it.

## Her loot table and tags

**Her loot table** (`data/dreadpatch/loot_table/entities/dread_queen.json`), the owner's list
- **Her sword and staff:** each its own pool under `minecraft:random_chance_with_enchanted_bonus` (looting: 25%, 30% at Looting I, +5% a level; vanilla's wither skeleton skull is the model).
- **Ink:** one, epic or legendary, at 23 : 10 (the odds of Iron's `great_ink`).
- **Scroll:** one, through `irons_spellbooks:randomize_spell` at quality 0.5–1, with `"spell_filter": {"spells": [...], "force": true}`.
  - Every spell of hers is in it (keep it so: CLAUDE.md, Her spells); the lesser ones are in the spire summit chest's too (`chests/spire_summit`, 0.53.0).
  - Level = 1 + round(quality × (maxLevel − 1)).
  - The spell itself is picked weighted by rarity.
- No `killed_by_player` conditions yet.

**Entity type tags:** `#minecraft:undead`, `#minecraft:freeze_immune_entity_types`, and `#c:bosses` (so other mods treat her as a boss).
- **Rest** (1.0.6, the owner: "If either Dread Queen or Ancient boss syndragossa are out of combat for more than 15 seconds they begin regenerating HP at a rate of 5 per second. It would then end once engaged."; and "the queen nor boss only syndragossa do not eat unless idle for at least 10 seconds"): `entity/BossRest` (rules in `magic/BossRestRules`) counts her ticks with no target and no `hurtTime`, any fight setting it to 0, not saved; past 300 she heals 5 once a second (from `customServerAiStep`, so not with NoAI); past 200 her `EatDroppedGoal` (priority 6) may run. Syndrigossa's is ticked from her `aiStep` only while `boss()` (ancient, untamed), and her Ice and Fire `DragonAITargetItemsGoal`s (goal and target selectors) are wrapped by `BossRest.gate`. Withering Rime still stops her mending. Probed: both rose from 100 to 150 between 15 and 25 s.
- **Icy aura** (1.0.7, the owner: "Dread Queen should have a subtle icy aura while on the ground. Up to 4 blocks of her it applies rimefrost. Apply the rimefrost aura to Syndragossa too just larger."): `entity/FrostAura`, from her `aiStep` (so NoAI too) while not a passenger, and Syndrigossa's while untamed (ours: a tame one's would freeze its owner's pets and neighbours): Rimefrost I, 40 ticks, ambient, renewed every 20, with her as its source, on every living thing `RimefireCrown.canHarm` lets her within `QUEEN` (4) / `DRAGON` (6) of her bounding box; two snowflakes every 4 ticks over the ground round her. Probed: a villager 3 off took it, one 10 off didn't; one by Syndrigossa took it.
