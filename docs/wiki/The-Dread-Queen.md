# The Dread Queen

## Calling her

- **Dread Patch's creative tab** holds everything of the mod's: the spawn eggs, Syndrigossa's egg, the scales and ingots, her regalia, sword and staff, the Dread Banner and Shield, armour, tools, dragon armour, tomes, blocks, potions and discs.
- **Spawn eggs**, in the Spawn Eggs tab too: the Dread Queen; the Dread Queen and Syndrigossa (her riding it, as the boss); Syndrigossa; an Ancient Syndrigossa; a Rimefrost Dragon; and a Dread Phantom.
- **Commands:** `/summon dreadpatch:dread_queen`, `/summon dreadpatch:dread_queen ~ ~ ~ {WithSyndrigossa:1b}` (riding her dragon), `/summon dreadpatch:syndrigossa`, and `/summon dreadpatch:syndrigossa ~ ~ ~ {Ancient:1b}` (full strength).

## The Dread Queen

![The Dread Queen in an overworld village, her sword and staff in hand](images/dread-queen.jpg)

A lean sovereign a quarter larger than a player (about 2.4 blocks tall), sitting her dragon's saddle to match and ducking like a dread knight into a passage 2 blocks high: 300 health behind 20 armor and 12 toughness (a full netherite set's), with a boss bar and her sword and staff. She has her original model from Ice and Fire, given a woman's figure, wearing her regalia (below) since 0.81.0, and she rises out of the ground when she spawns. She and Syndrigossa never drown or choke inside blocks: they've survived being buried.

**Her theme**, "Beneath the Permafrost", plays once for everyone within 96 blocks when she or the boss Syndrigossa (ancient and untamed) spawns, and nowhere else (the Dreadlands play their own two tracks), cutting off whatever music was playing. It never starts over or plays twice at once (she spawns with her dragon), and no other music cuts it off. Once it ends, the usual music comes back after the usual wait.

She fights like a necromancer. She keeps her distance, circling at casting range and giving ground when pressed, now and then hopping a few blocks aside (and back), and saves her sword for whoever still reaches her.

**Withering Rime** is the mark of all her magic. It withers through armor, freezes and stops all healing (Hearthblood lets some through), and it feeds her: each second it withers anyone she afflicted (by her bolt, her crown's shrapnel, her sword, her Decree or her husk), she heals 0.5 on Easy, 1 on Normal and 1.5 on Hard for each of them (the 5 nearest her at most), while she's within 32 blocks. Her victims lose 1 a second, as under anyone's Withering Rime; a player's feeds them only from their own Withering Rime-Bolt, and less ([Spells](Spells)). No share of anything's max health she takes, from any spell or her sword, is ever more than 20, so a warden or a dragon is a long fight for her too.

**The Dread's own hits** carry it too. A dread scuttler's bite leaves Withering Rime II now and then (8%), as Syndrigossa's does, and one bite in three a brief 2-second Rimefrost, which a fresh bite renews but never deepens. A dread knight's blows leave Withering Rime now and then (8%), and 3 seconds of Rimefrost a little more often (13%). Every other Dread mob (thralls, ghouls, beasts, liches and the risen) leaves 3 seconds of Withering Rime with 5% of its hits and 5 seconds of Rimefrost with another 5%, rolled apart. An unarmed thrall claws as a ghoul does instead, twice an attack at half a ghoul's damage, each claw with a 30% chance of each. Whatever lays it, every one of the Dread has at least a 5% chance of Rimefrost on a hit: the queen, the Rimefrost dragons and Dread Fish too. And the Dread's Withering Rime feeds them as hers feeds her: each second it withers someone, the one who laid it heals 0.5, on any difficulty, from its 5 nearest targets at most, and no one else. One of them laying it on someone already withering only renews it, never deepening it.

**One source at a time:** on a player, Withering Rime and Rimefrost each come from one source at a time. While one mob's lasts, another's doesn't land, so a pack can't keep piling it on; the same mob can renew its own. The queen and Syndrigossa always land theirs, taking it over. The weather's Rimefrost is no one's, so it never blocks anyone's. When her Withering Rime is on several targets at once, her 5 nearest feed her in full; the server can change how many (`siphon_max_targets`), how much of their base heal each tick gives her and the rest of the Dread on each difficulty, from none to all in quarters (`queen_siphon_scale_*`, `dread_siphon_scale_*`), or share her heal among them (`siphon_split`). A **Potion of Hearthblood** lets some healing through Withering Rime ([Gear](Gear)).

Her abilities:

- **Withering Rime-Bolt:** from range, a flame-sized streak of cold cyan dread fire and soot. On top of its damage it takes a share of what the target has already lost (15% of their missing health, 24% on Hard, never more than 20): little against a fresh target, deadly against a wounded one. As it lands she heals the same share of the health she has lost (at most 10): the more she's hurt, the more each bolt mends her. It leaves Withering Rime, and (since 1.0.30) splashes: everyone else within a block and a half of where it strikes takes the same hit.
- **Rimefire Crown:** a ring of ice spikes round her target, wreathed in cold cyan dread fire over cyan and black smoke. It roots everyone inside and drinks every other fire within it. She then shatters it with her bolt for a burst of shrapnel.
- **Sublimate:** when two or more of her foes are in reach (12 blocks), she turns on them with a level 5 Sublimate, a cone of rime that catches as many of them as it can, up close too. Never on just one, and at most every 8 seconds.
- **Barrow-Step:** when cornered, she steps 10 to 15 blocks away through the cold, leaving a husk of rime-glass in her shape where she stood. Whatever was hunting her turns on the husk, and when it's struck, or after 5 seconds, it shatters, rooting everyone near it for 2 seconds and touching them with Withering Rime.
- **Rimewalk:** still water freezes under her feet, 4 blocks round, as under Frost Walker II boots, and holds while she stands on it, so water won't keep you from her: she walks straight across lakes and rivers. If she's in water, the surface freezes round her and she climbs out onto it. It's frosted ice, which melts back to water behind her within seconds once she's gone, by night or day.
- **Court of the Dread:** she raises Ice and Fire's own thralls, ghouls, knights and scuttlers from the ground around her, up to 4 standing on Easy, 6 on Normal and 8 on Hard (the dead her storm raises count among them). Her court spreads out over what's near rather than all running down one mob: no more of them on one than one for each 10 of its max health (so one on a chicken), the nearest on her own target first, the rest on whatever else they can see within 16 blocks. Any number go for a player. With nothing to fight, they follow her back at a walk once they're more than 12 blocks off. Dread scuttlers, hers and any others, spit a weaker Withering Rime-Bolt from up to 12 blocks every 3 to 4 seconds (Dread Liches loose the same bolt from up to 16 blocks every 6 to 8 seconds, between their skulls, and its hits heal them), and climb walls like spiders, turned up a wall 4 or more blocks tall (a rider turned with them), and no fall hurts them. A ledge jutting a block or less from a wall they crawl out round, and on a ceiling they crawl over a step of a block or less, up or down, rather than falling. One that climbs up to a ceiling with room below it clings there upside down, a rider hanging beneath it upside down too: waiting in ambush (for up to 20 seconds) for something to come within 12 blocks below, then crawling along the ceiling to drop onto it. They notice what's up to 24 blocks off, move a tenth faster than Ice and Fire made them, and every 5 to 8 seconds spit a web at whatever they hunt 4 to 24 blocks off (never at someone already caught in one): where it lands it leaves a **Dread Web**, which holds less than a cobweb and melts away after 3 seconds, drops nothing, and lets the Dread through. They don't spit webs where mobs can't change blocks (`mobGriefing` off). A dread thrall or lich with nothing to fight climbs onto an unridden scuttler within 10 blocks, if it's one of the larger ones (a little over half are), and rides it like a skeleton on a spider, steering it. A dread knight does the same with the largest scuttlers (a tenth of them), when there's no Dread Horse for it, and thralls and liches ride large dread beasts and Rime Wyrms too.

**Christmas hats.** With `christmas_hats` on ([Settings](Settings)), about a third of the Dread wear a red or green santa hat (a scuttler's on its back end, a ghoul's small and askew, as they're always in a rush), and she always does; her Rimefrost dragons too, a small one.

**Riding your own.** Use one of your own large summons with an empty hand to climb on, and sneak to get off: a scuttler of the larger half, a dread beast of the largest three in ten, or a Rime Wyrm. It goes where your move keys send it (a Rime Wyrm in water goes the way you look), and jumps with your jump key. Four seconds after you last press a move key, it fights and moves on its own again until you steer it once more; attacking, using items and casting don't change that. One of your own court riding it gets off to make room. A ridden scuttler still eats food it walks over. Now and then a large scuttler comes already ridden by a thrall, a **dread jockey** (one in 20 of the large ones that spawn on their own).

  ![Riding one of your own dread beasts among the rest](images/riding-dread-beast.jpg)

  ![A dread knight, and a dread jockey: a thrall riding a scuttler](images/dread-court.jpg)

  <img src="images/scuttler-climbing.png" alt="A dread scuttler climbing a wall" width="300"> <img src="images/lich-jockey.jpg" alt="A Dread Lich riding a scuttler" width="300">

- **Dread knights,** hers and any others, stand half again as large as Ice and Fire made them (2.7 blocks tall), walk an eighth faster, and step up a full block. They're hard to shove: a blow moves one a fifth as far as it would most mobs, and a snowball or an egg doesn't move it at all. Dread horses are grown to match, a quarter quicker with a knight on them, and a knight sits down in one's saddle. Knights ride only Dread Horses now, never a living horse (Ice and Fire's would take any, a player's too). Where a passage is lower than they are, they crouch like a player to squeeze in, down to 1.8 blocks, so a 2-block hallway won't keep one out; it still has to see you to strike, and its box is its real size, so it never hits through a wall.
- **Ducking, the rest of the Dread:** dread thralls and ghouls crouch as a player does, down to 1.5 blocks, under a top slab or a closed trapdoor at head height, and find their way through such a gap. Dread Horses duck to three quarters of their height (a 2-block passage), and a knight riding one ducks with it, hunched over its neck, so the two fit a 3-block passage where standing they need 4. Dread scuttlers duck to seven tenths of their height, their back and tail laid flatter, so the largest fits a 2-block passage; a thrall riding one ducks with it. With Better Mob Combat Reimagined, whose swings reach 2.5 blocks however large the mob, a knight's weapon reaches half again as far, as the knight is; the extra reach comes off it when it drops.
- **Beater's Decree:** she burns one of her court from behind as it presses an enemy, a burst of rime that sends the rest of her court into a frenzy.
- **A Dread Lich:** half a minute into a fight, and at most every 90 seconds after, she raises one beside her, never two at once. It's Ice and Fire's own, loosing one lich skull at a time, with the minions it raises itself (up to 5 over its life), fighting what she fights.
- **Create Rimefrost Dragon:** in a fight, once she's lost a quarter of her health, she raises the corpse of an ice dragon within 32 blocks as a Rimefrost dragon of hers, at most every 3 minutes and one at a time. It rises with half the health she's lost, and fights what she fights.
- **Dread phantoms:** 15 seconds into a fight, and every 45 seconds after, she calls one or two [dread phantoms](Dread-Phantoms) out of the air, never more than four of hers at once.
- **Whiteout Dominion:** every two minutes in a fight she calls down a blizzard 32 blocks round over the ground where she stands. It lasts 45 seconds and stays where it was raised; she ends it if she falls.
  - Inside it her enemies are slowed by a fifth, can't see past about 10 blocks through the snow-fog (mobs lose sight of anything past half their usual range, though a boss keeps its sight and is only slowed), and take a point of freezing damage every 3 seconds. Its cold puts out any fire inside it, hers too. From outside it shows as a wall of driven snow standing on the land.
  - Snow drifts over the ground under it and melts away as it clears. It's only drawn, so it never stays behind.
  - Its still water freezes over in patches as the snow drifts in, so a lake under it is ice to walk on. The ice holds while the storm stands and thaws as it clears. If the storm's chunks unload first, what's left melts in daylight like Frost Walker's.
  - Whatever dies in her storm rises where it fell as a dread mob of her court, up to 12 a storm, the small dead (a chicken, a rabbit, a bat, a fish, a baby) taking only half a place, so up to 24 of them: a thrall in its gear from a player or anything that stands upright (a villager, a skeleton, a creeper, an enderman), a ghoul from a zombie, a scuttler from a spider, a dread horse from a horse, a miniature dread phantom from a bat or a parrot ([Dread phantoms](Dread-Phantoms)), a Dread Fish from anything that lives in water ([Dread Fish](Dread-Fish)), and a dread beast its size from an animal or anything else. Golems stay dead. A thrall's armour looks as it did on the dead (a guard's iron, a player's diamond); only chainmail, which Ice and Fire's own thralls wear, takes their ragged look. What the dead carried still drops where they fell, as their own.

## Riding Syndrigossa

Now and then a faint wisp of cold cyan dread fire drifts up from her eyes.

Spawned as the boss, she rises riding an ancient Syndrigossa. In the saddle she casts her bolt and crowns while her dragon flies and fights, her court rises on the ground below, and the two hunt the same prey.

![The Dread Queen riding Syndrigossa past a spire's summit, both boss bars up](images/queen-riding.jpg)

- **Her icy aura:** on foot, a faint drift of snowflakes round her, and Rimefrost on anything within 4 blocks of her she'd harm, lingering a moment after you step away. Syndrigossa carries a wider one, 6 blocks out from her body (not a tame one).
- **Resting:** once the queen, or Syndrigossa as a boss, has gone 15 seconds with nothing to fight and nothing hurting her, she mends 5 health a second until something engages her. Leave a fight to catch your breath and she will too. (A tame Syndrigossa doesn't.)
- **Her health bar** (and Syndrigossa's as a boss) has a thin notch at its middle, so you can see when she's down to half.
- **Soul Tether:** while they're within 28 blocks of each other, everything her Withering Rime and the dragon's breath heal is shared between them half and half. Pull them apart and each keeps only its own.
- **Bringing her down:** she's hard to reach in the saddle, so it's her dragon you bring down. At half its health Syndrigossa is forced to land, the queen Barrow-Steps off and fights on foot for the rest of the fight, and the dragon can't take off again for 10 seconds. She also steps down if she falls to half her own health, or if her dragon dies under her.

## Her drops

- Her sword and her staff, each one time in four (Looting raises it: 30% at Looting I, 40% at Looting III).
- One epic or legendary ink.
- One scroll of her spells: Withering Rime-Bolt, Rimefire Crown, Barrow-Step, Whiteout Dominion, Summon Court, Create Rimefrost Dragon, Summon Dread Phantoms, Rimefire Blast or Sublimate. They're **Rimefrost** spells ([Spells](Spells)), and but for Rimefire Blast and Sublimate, found nowhere else.
- **A piece of her regalia,** when a player kills her (below).

## Her regalia

Her own armour, to wear, and what she wears herself: the **Crown**, **Bodice**, **Robes** and **Greaves of the Dreaded Queen**. Dark steel with muted ice-blue trim and frost: the crown a closed helm with a T-shaped visor under a crown of ice spikes; the bodice a breastplate with a cyan collar and buckle, layered, cyan-rimmed pauldrons and vambraces; the robes navy leggings under a blue tabard frosted at its edges; the greaves banded cyan.

- **Its look:** by default the classic one, her own outfit in Ice and Fire's texture (and Ice and Fire's sword and staff); a client setting each switches the armour, sword and staff to the redrawn dark steel and glowing cyan look, and the winged bodice's wings between its dragon wings and a vanilla elytra's ([Settings](Settings)). Either way the wings stir a little at rest.

  ![Her regalia, sword and staff in their redrawn look](images/regalia.jpg)

- **The Winged Bodice of the Dreaded Queen:** her bodice, an elytra and a Rimefrost Dragon Scale (or an ice dragon's scale: blue, white, sapphire or silver) at a smithing table, the scale where a template goes. It's her bodice in every way (its strength, powers and enchantments carry over, it counts toward the set and its advancements), and it glides like an elytra, on wings like a smaller Syndrigossa's: frost-crusted bone spars with spiked wrists rising just above your shoulders, a hooked claw, icicles along the leading edge, and ragged, half see-through membranes darkening to slate near the bones and frosting to pale cyan at their torn, icicle-fringed edges, with cyan glints of frost. Standing, they fold down your back like a perched dragon's, breathing slowly; walking, they half open and bob with your steps, flaring when you sprint; falling, they're pushed up and flutter; gliding, they spread and bank into your turns, trailing frost, sweeping back and tucking as you speed up or dive, spreading wide open and beating as you crest upward or slow. Your cape steps aside for them. Like the rest of her regalia it never breaks, so its flight never wears it. It doesn't take armour trims.

  ![A player in her full regalia, the classic look, with the winged bodice](images/regalia-classic-winged.jpg)

- **Strength:** as dread dragonsteel's armour, and like the dragonscale and dragonsteel sets it takes 70% off dragon breath as a full set. It never breaks. It takes enchantments as any armour does, at the enchanting table or from books at an anvil.
- **Each piece:** +150 max mana, 5% off the mana Ice and Rimefrost spells cost, 5% more Rimefrost damage dealt, and 5% less Rimefrost damage taken (Rimefrost spells, the Rimefrost dragons' breath and Shatter-Spine, Whiteout's cold, and Withering Rime's withering, counted as dealt by whoever laid the rime). The whole set: a fifth more dealt, a fifth less taken.
- **Mage buffs:** each piece adds 5% Rimefrost spell power (a fifth more for the set) and one of its own: the crown 10% cooldown reduction, the bodice (winged too) 5% spell power, the robes 15% mana regeneration, the greaves 10% movement while casting.
- **Its tooltip** lists these powers when you hold Shift.
- **An imbue slot:** each piece holds one spell, imbued from a scroll at Iron's Arcane Anvil like a sword. Worn, its spell is on your spell wheel.
- **The whole set:** you can't freeze (powder snow, Withering Rime's chill and freezing damage don't touch you), the Dreadlands' weather slows you a step less (a heavy snowstorm as plain snow, plain snow not at all), and the Dread leave you be: they won't come for you unless you hurt them first, and then only that one, for half a minute. The queen herself, Syndrigossa and anything they command still do.
- **Her crown's sight:** the Dreadlands' storm fog doesn't close in on whoever wears her crown (snow or heavy snowstorm), and in any whiteout, the weather or a Whiteout Dominion's, they see 75% further, and a Whiteout Dominion's driven snow is that much thinner to them.
- **Collecting it:** each queen you kill drops a piece you don't have yet, so four kills complete the set. Looting gives a 10% chance a level of a second missing piece. Once you have the set, she drops a random piece one time in four (5% more a Looting level).
- **Advancements:** the tab **The Dread Stirs** leads the way to her: a dread shard, a Gravemaster's Key, into the Dreadlands, and up to one of her spires, each telling you the next step. Then her own tab keeps count: one for slaying her, one for each piece you've held, and one for the whole set. A piece counts as yours once it's been in your inventory.
- **There Must Always Be a Dread Queen:** wear all four pieces (the winged bodice counts as the bodice) with her blade and her staff in your hands.

**Armour trims** go on her regalia, Rimefrost dragonscale and dread dragonsteel armour at a smithing table, as on vanilla armour. Worn, a trim sits on vanilla armour's shape over the piece.

## What her defeat stirs

- **Round the Mausoleums:** once a Dread Queen has been defeated in a world (her death by anything but `/kill`, wherever she falls), the Dread rise for good round Ice and Fire's Mausoleums as they do in the Dreadlands on a clear day, and patrols cross there: within 128 blocks of one, in cold and snowy biomes, on snow, ice or dreadstone, never in a village. Everyone is told the first time. Off with `mausoleum_dread` at 0.
- **The defeat storm:** each defeat brings a dry storm over the cold lands for 30 to 60 seconds, then none for 6 real hours (`defeat_storm_hours`), whoever defeats her: out under the sky in a cold or snowy biome (or anywhere, with `defeat_storm_cold_only` off), an ash-grey fog closes in to about 48 blocks, rime blows along the ground, the Dreadlands' wind moans and its ice cracks, and a mild Rimefrost (10% slower) settles on you. No snow falls, nothing is hurt, frozen or raised, and sleeping doesn't end it. Get under a roof and it lifts; her full regalia keeps the Rimefrost off, and her crown the fog.

## Dread weather in the overworld

Off by default: two settings turn it on (`dread_weather_cold` for the cold and snowy biomes, `dread_weather_anywhere` for any). Then one overworld rain in three (`dread_weather_one_in`) is a dread storm, for as long as it rains:

- **It looks like the Dreadlands' snow:** the fog closes in (thicker in thunder), snow blows along the ground, and in thunder Rime Lightning strikes and leaves rimefire.
- **It chills:** Rimefrost I under the open sky, II in thunder, eased a step by her full regalia. It never hurts, as her Whiteout Dominion does.
- **It snows:** snow layers settle round you, and melt away once it's over.
- **The Dread come with it:** in the cold as in the Dreadlands; elsewhere one or two of the lesser Dread now and then (thralls, ghouls, scuttlers, beasts).
- **The hot lands** (deserts, savannas, badlands, jungles) see only one dread storm in three.
- **As it reaches you,** one of ten warnings fades in and out in rimefrost colours: "The Dread Queen's shadow falls as the heat fades...", "A dead winter approaches on Syndrigossa's wings..." and others.
- **The Nether and the End** are never touched. `/dreadpatch dreadweather start` and `stop` call one up or end it.

---
*Kept in step with the mod's [README](https://github.com/hammerknife404/dread-patch#readme); edits go in `docs/wiki/` in the repository.*
