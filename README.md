# Hollow Echoes

An exploration and small-world-survival mod for **Minecraft 1.20.1**, built for **Forge 47.2.0** and **Java 17**.

Hollow Echoes adds odd creatures, dangerous plants, unusual survival gear, strange events, and small changes to familiar vanilla interactions. The goal is to make an ordinary world feel a little less trustworthy without replacing the whole game.

## Requirements

- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17

## Features

### Echo discoveries
- Resonant Ore and Deepslate Resonant Ore generate naturally underground throughout the Overworld.
- Mining either ore yields Echo Shards and experience. Silk Touch preserves the ore; Fortune improves shard drops.
- Craft a Tuning Fork with amethyst and sticks. Right-click it to detect the nearest nearby ore and receive its approximate distance and compass direction. It has a five-second cooldown and searches only already-loaded chunks.
- Craft an Echo Lamp from Echo Shards and amethyst. It gives off a soft light, releases subtle floating motes, and can be rung with a right-click.

### Wild herb foraging
Three useful plants grow naturally in specific Overworld biomes. Gather them during exploration, replant them near your base, or turn them into drinks.
- **Wild Mint** grows in temperate grasslands and forests. Mint Infusion grants Speed for 25 seconds.
- **Sunroot Bloom** grows in warm savannas, deserts and badlands. Sunroot Tonic grants Fire Resistance for 15 seconds and the plant can grow on sand and red sand.
- **Frostcap** grows in snowy regions. Frostcap Brew grants Night Vision for 45 seconds and can grow through snow.
- Touching a wild herb gives a brief hint of its property. Drinking a crafted infusion returns an empty bottle.

### Wayfarer's camp
A compact travel loop for players who explore far from their base.
- **Trail Bedroll:** place it on safe ground and right-click to set a personal respawn point. The bedroll checks for clear space above it and supplies its own respawn location to Forge. Breaking or moving the bedroll makes the old location unusable.
- **Camp Lantern:** right-click it with coal or charcoal to light it. It emits light level 14 for five minutes, then burns out. It cannot be refuelled while already burning.
- **Trail Ration:** craft cooked beef, bread and wild mint into a filling meal (8 hunger points).

### Questionable curios
- **Pocket Oracle:** right-click for one of nine strange effects or a rare shower of twenty chickens. Outcomes include brief buffs, glowing, nausea, slowness, weakness and night vision. It has a 30-second cooldown and never consumes itself.
- **Rubber Chicken:** craft it from a feather, leather, yellow wool and string. Its squeaky toy chirp summons up to twenty real chickens around you. It has a 90-second cooldown and does not consume itself.

### Oddity survival
The Overworld is no longer quite as safe after dark.
- **Land Squid:** a small, fast land predator that spawns in coastal, wooded and grassy biomes at night. Its slap briefly blinds and weakens you.
- **Sand Skitter:** a spiny desert hunter that leaps toward targets and leaves poison and slowness after a bite.
- **Echo Mite:** a tiny cave predator that can spawn below Y=48. Its bite causes hunger and disorientation.
- **Bog Hopper:** a swamp predator with a heavy leap. Its hit can poison, disorient and slow you.
- **Pantry Thief:** a quick scavenger from plains and forests. A successful bite can steal one edible item from your inventory; it runs faster after getting a snack.
- **Thorn Patch:** naturally generates in deserts, badlands and savannas. Crossing it hurts and slows living creatures.
- **Bouncecap Mushroom:** a strange forest mushroom that throws living creatures high into the air and briefly disorients them.
- **Spore Pod:** a poisonous plant found in swamps and dark forests. Standing on it releases a spore puff that poisons and confuses.
- **Wrong Night:** once per night, each player has a small chance to hear an ominous sound and draw a two-creature ambush from local oddities.

### Vanilla world anomalies (1.6.0)
Hollow Echoes also interferes with a few familiar parts of Minecraft:
- **The Wrong Bell:** ringing a vanilla bell at night has a one-in-three chance to reveal nearby hostile mobs with Glowing and summon an Echo Mite outside the immediate area. Each player gets a short cooldown so the bell cannot be spammed.
- **Strange Aftertaste:** after eating ordinary vanilla food, there is a one-in-64 chance of receiving a brief unexpected effect. It can be useful or inconvenient; modded foods are not affected.

### Creative inventory and advancements
- **Hollow Echoes — Oddities** contains the mod's blocks, plants and creature spawn eggs.
- **Hollow Echoes — Items** contains portable equipment, food, drinks and curios.
- All Hollow Echoes advancements now live under one dedicated root tab instead of appearing as unrelated tabs. The tab uses a custom dark amethyst background and includes the older achievements as well as the new Oracle, bell and food discoveries.

### Build
Run `gradle --no-daemon clean build` with Java 17 and Gradle 8.8. The GitHub Actions workflow builds the mod on pushes and pull requests and uploads the JAR as an artifact.

### The Keelwalker (1.7.0)
A rare nightmare prowls the world's coasts: **the Keelwalker**, a derelict ship that walks on four wooden legs.
- It spawns very rarely on beaches, stony shores and river banks, usually as a solitary encounter.
- Its custom animated model has a weathered hull, a mast, a torn ghost-sail and four articulated legs.
- It has 58 health, heavy armour, a purple notched boss bar and a long-range player hunt.
- At close range it slams its deck into the ground, damaging and throwing back nearby creatures.
- At half health it enters a rage phase, gains speed and briefly hardens its hull. Its deck crash becomes more dangerous.
- Defeating it drops a **Keel Heart**, ship planks and a chance of a Nautilus Shell. A new challenge advancement rewards 150 experience.

The Keelwalker is intentionally rare: it is a shoreline mini-boss, not another creature that fills every beach.

## License
MIT. See [LICENSE](LICENSE).


### Skybreak 1.8.0
- Rare aurora nights tint the horizon and draw glowing bands across the sky. Sky Mantas appear overhead and attack with electric levitation strikes.
- Meteor showers send five falling magma blocks down around players. Impacts make small craters and may leave Star Fragments.
- Selected thunderstorms cause gravity waves that lift nearby animals, monsters and exposed players. Roofs protect against the wave.
- New Storm Pearl and Star Fragment items, spawn egg and challenge advancements.


### 1.8.1 visual hotfix
- Reworked the Sky Manta's 128×128 UV atlas with distinct dorsal plating, luminous wing veins, membrane panels, fins and bioluminescent tendrils.


### Tempest Rising (1.9.0)
A rare thundering night can turn an ocean into a vertical disaster.
- **Ocean Cyclone:** during selected thunder nights, a waterspout forms over a nearby ocean. Its rotating wind column pulls in players, boats, dropped items and nearby mobs, lifting them as they spiral inward. Players under a roof are protected from the pull.
- **The Skywreck:** the cyclone tears a small island out of the clouds and reveals the remains of an old airship: a calcite-and-stone floating island, broken dark-oak deck, snapped mast, torn sail, chains and soul lanterns. The island remains in the world after the storm.
- **Skywreck Cache:** the ship's chest uses its own loot table, with iron, gold, prismarine, phantom membranes, a nautilus shell, rare pearls and a small chance of an enchanted golden apple. It also contains a custom-named chart.
- **Tempest Leviathan:** a giant flying boss with 150 health, armour, a blue segmented boss bar, custom model and animations. It guards the skywreck during the storm. Its electric discharge lifts and slows targets; at around half health it enrages, speeds up and becomes harder to damage.
- Defeating the Leviathan drops one or two **Tempest Cores**, prismarine shards and a rare Heart of the Sea. New challenge advancements track discovering the skywreck, surviving the cyclone and defeating the boss.
- The Leviathan is not part of ordinary mob spawning; it appears as the centrepiece of this rare storm encounter.

The event uses the Overworld's shared thunderstorm and day cycle, so everyone on the server experiences the same cyclone and floating wreck.


### Relics that actually do something (1.9.0)
The rare trophies from Hollow Echoes bosses are active tools, not inventory decorations.
- **Keel Heart:** right-click for 45 seconds of Water Breathing, 30 seconds of Dolphin's Grace, a brief defensive burst, and a knockback wave that damages nearby hostiles. 90-second cooldown.
- **Storm Pearl:** aim at a point up to 28 blocks away to call a lightning strike. Nearby hostile mobs take damage, glow and briefly float. 45-second cooldown.
- **Star Fragment:** call a small starburst at your aim point. It burns, damages and throws back nearby hostile mobs. 60-second cooldown.
- **Tempest Core:** create a short-range vortex in front of you. It pulls nearby hostiles and dropped items inward while granting brief protection from falls. 100-second cooldown.
- **Tuning Fork:** right-click searches the nearest target within its range. Shift+right-click changes modes: ores, treasure containers/spawners, or hostile creatures. It reports the target, distance and compass direction, only checking already-loaded chunks.

### Living oddities (1.9.0)
- **War Pig:** an unusual hostile pig with a crossbow. It shoots arrows at monsters and players who provoke it, and can build small oak-fence barricades while fighting. Its combat structures are limited so one pig cannot cover an entire biome.
- **Barter Zombie:** a rare night trader wearing a leather helmet. It accepts rotten flesh, gold ingots or emeralds and makes up to four trades before closing its stall. It can trade basic resources, arrows and occasional rarer goods.
- **Walking Boat:** an ordinary-looking wooden boat with four little legs. It wanders along beaches, hops over the sand, avoids players and drops planks and sticks when defeated.

### Visual and sound pass (1.9.0)
- Cross-model plants, thorns and soft travel blocks now use dedicated cutout render layers so transparent pixels remain transparent instead of appearing as opaque squares.
- The Rubber Chicken has its own registered squeak sound event and can summon a flock. The current bundled OGG is an original synthesized squeak rather than the CC0 web recording; the sound is deliberately short so it does not dominate multiplayer audio.


## 2.0.0 — Full Oddities Overhaul

The mod now makes its small mechanics more readable and useful, and lets ordinary vanilla objects misbehave.

### Better transparency
- Cross-model plants, mushrooms and thorns retain their cutout render pass, so fully transparent pixels stay invisible without blending the whole plant.
- The camp lantern uses a translucent render pass for its half-transparent glass instead of the binary cutout pass. The glass can now show the world through its soft alpha pixels.

### Four-mode Resonant Tuning Fork
Hold Shift and right-click to cycle through four clearly named modes:
1. **Ores:** resonant and vanilla ores, ancient debris and budding amethyst.
2. **Treasure:** spawners, chests, barrels and ender chests.
3. **Hostiles:** the nearest hostile mob.
4. **Oddities:** any Hollow Echoes creature and ordinary vanilla boats.

Right-click searches the active mode and reports the target, approximate distance and compass direction. A silence message names the active mode instead of incorrectly claiming that there is no ore.

### Oracle and rubber chicken
- The Pocket Oracle keeps its nine outcomes and the chicken-rain outcome now creates up to 20 chickens, respecting the local population limit.
- The Rubber Chicken produces a short, dedicated squeaky-toy sound and brings up to 20 real chickens. A 64-chicken local cap and 90-second cooldown prevent unlimited entity spam.

### Boss relics have active abilities
- **Keel Heart:** grants brief water-breathing and swimming buffs, then sends a defensive tide pulse that knocks hostile mobs away.
- **Storm Pearl:** calls a targeted lightning strike within line of sight and briefly lifts and marks hostile targets.
- **Star Fragment:** detonates a starburst at the aimed location, burning and knocking back nearby hostiles.
- **Tempest Core:** forms a short-lived vortex ahead that draws in creatures and dropped items while granting the user brief slow falling and protection.

Each relic displays its effect and cooldown in its tooltip and can be reused after its cooldown.

### Odd creatures and vanilla behaviour
- **War Pig:** builds a limited number of oak-fence barricades when threatened and fires arrows at hostile targets.
- **Barter Zombie:** a wandering merchant that does not burn in sunlight. It trades rotten flesh, gold and emeralds for resources, with four deals per merchant.
- **Walking Boat:** the separate four-legged boat creature still prowls beaches.
- **Ordinary empty boats:** vanilla boats and chest boats left on sand, gravel or other dry coastal ground occasionally hop and drift toward nearby water. They stop hopping whenever they have a passenger.

### Asset repairs
Replaced malformed creature texture files and the previously damaged Rubber Chicken OGG with validated assets. The toy squeak bundled with this release is a compact custom sound effect; it is not misrepresented as the online recording.


### More vanilla chaos (1.9.0)
- **Abandoned vanilla boats:** empty boats left on sand, gravel, grass, stone or snow-covered shores occasionally hop and scoot across the beach. Boats in water or carrying passengers behave normally.
- **Rubber Chicken:** its own short toy squeak sound summons up to twenty chickens around the player. A nearby population cap avoids flooding a server with hundreds of entities.
- **Pocket Oracle:** one of nine outcomes, including a twenty-chicken rain, with a clear message and a 30-second cooldown.
- **Tuning Fork:** right-click searches the nearest ore, treasure container/spawner, or hostile mob depending on its mode. Shift+right-click changes modes; the result includes a name, distance and direction. It checks loaded chunks only.
- **War Pig:** hostile crossbow pig that shoots during combat and builds a limited number of small oak-fence barricades.
- **Barter Zombie:** a rare night trader with a leather helmet. It accepts rotten flesh, gold or emeralds for up to four deals.
- **Keel Heart, Storm Pearl, Star Fragment and Tempest Core** now have separate active abilities with cooldowns.
- Plant, thorn, bedroll and lantern textures use dedicated cutout rendering so transparent pixels do not turn into opaque squares.

The bundled Rubber Chicken squeak is a short original synthesized toy sound; no third-party recording is redistributed.


## 2.1.0 — Chaos Unleashed

The 2.0 relics and vanilla beach-boat behaviour are retained. This release adds more surprises without turning ordinary play into constant entity spam.

### Pocket Oracle: twenty possible outcomes
- The original short effects and twenty-chicken shower remain.
- New outcomes can call in a flock of bats, a frog parade, colourful sheep or suspiciously cheerful pigs; cause baked-potato rain; highlight nearby mobs; briefly lift hostiles; speed up peaceful creatures; or produce a small emerald surprise.
- Summons use safe-ground checks and local population limits. Bats are placed above clear ground rather than inside blocks.

### Resonant Tuning Fork
- Four modes: **ores**, **treasure** (chests, barrels, ender chests and spawners), **hostiles**, and **oddities**.
- The oddities mode detects Hollow Echoes creatures and ordinary vanilla boats.
- A result now reports the target, approximate distance, compass direction, whether it is above/below you, and its exact XYZ block coordinates. The scan does not force-load chunks.

### Vanilla world misbehaviour
- **Prism Sheep:** an extremely rare sheep cycles through bright wool colours and sheds subtle amethyst-like particles.
- **Creeper sneeze:** an unlit creeper can occasionally sneeze and hop. This never starts or advances its fuse.
- **Skeleton fumble:** a skeleton in combat may briefly stumble with its bow.
- **Beach boats:** empty ordinary vanilla boats continue to hop and scoot towards nearby water. They stop when occupied.
- The separate four-legged Walking Boat no longer naturally spawns and is hidden from the creative tab. Its entity registration remains in place for compatibility with existing worlds and saved entities.

### Visual handling
- Cross-shaped plants and soft transparent plant models use a crisp alpha cutout render pass, avoiding the mipmapped colour fringes that can make transparent pixels look opaque.
- The Camp Lantern keeps its translucent render pass so the glass can show the world through its partially transparent pixels.

### Existing curios and creatures retained
- Keel Heart, Storm Pearl, Star Fragment and Tempest Core keep their active abilities and cooldowns from 2.0.0.
- The War Pig still shoots arrows and builds a limited barricade while fighting.
- The Barter Zombie still trades rotten flesh, gold and emeralds.
- The Rubber Chicken continues to use the bundled short synthesized squeak and can summon up to twenty chickens. The bundled audio remains an original sound, not an unlicensed recording taken from a sound-effects website.

Target remains Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.1.0 — Chaos Unleashed

The 2.0 relics and ordinary beach-boat behaviour are retained. This release adds more surprises without turning ordinary play into constant entity spam.

### Pocket Oracle: twenty possible outcomes
- The original short effects and twenty-chicken shower remain.
- New outcomes can call in a flock of bats, a frog parade, colourful sheep or suspiciously cheerful pigs; cause baked-potato rain; highlight nearby mobs; briefly lift hostiles; speed up peaceful creatures; or produce a small emerald surprise.
- Summons use safe-ground checks and local population limits. Bats appear above clear ground rather than inside blocks.

### Resonant Tuning Fork
- Four modes: **ores**, **treasure** (chests, barrels, ender chests and spawners), **hostiles**, and **oddities**.
- Oddities mode detects Hollow Echoes creatures and ordinary vanilla boats.
- A result reports the target, approximate distance, compass direction, whether it is above/below you, and its exact XYZ block coordinates. The scan does not force-load chunks.

### Vanilla world misbehaviour
- **Prism Sheep:** an extremely rare sheep cycles through bright wool colours and sheds subtle amethyst-like particles.
- **Creeper sneeze:** an unlit creeper can occasionally sneeze and hop. This never starts or advances its fuse.
- **Skeleton fumble:** a skeleton in combat may briefly stumble with its bow.
- **Beach boats:** empty ordinary vanilla boats continue to hop and scoot towards nearby water. They stop when occupied.
- The separate four-legged Walking Boat no longer naturally spawns and is hidden from the creative tab. Its entity registration remains for compatibility with existing worlds and saved entities.

### Visual handling
- Cross-shaped plants and soft transparent plant models use a crisp alpha cutout render pass, avoiding the mipmapped colour fringes that can make transparent pixels look opaque.
- The Camp Lantern keeps its translucent render pass so the glass shows the world through its partially transparent pixels.

### Existing curios and creatures retained
- Keel Heart, Storm Pearl, Star Fragment and Tempest Core keep their active abilities and cooldowns from 2.0.0.
- The War Pig still shoots arrows and builds a limited barricade while fighting.
- The Barter Zombie still trades rotten flesh, gold and emeralds.
- The Rubber Chicken continues to use the bundled short synthesized squeak and can summon up to twenty chickens. The bundled audio remains an original sound, not an unlicensed recording taken from a sound-effects website.

Target remains Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.2.0 — Treasure Traders

### Treasure-sniffing pigs
- A very rare ordinary pig can appear as a **Treasure Sniffer Pig**. It wanders normally, then occasionally digs up a small find: iron nuggets, carrots, flint, copper, gold nuggets, or (rarely) an emerald.
- It can make at most three finds, with a cooldown between digs. It does not break or replace terrain, so it cannot damage builds or tunnel through the world.
- Nearby players receive a small discovery advancement when they witness its first find.

### More barter, stranger bargains
- The Barter Zombie now accepts **copper ingots**, **amethyst shards** and **iron ingots**, in addition to rotten flesh, gold and emeralds.
- Each currency has its own reward pool: supplies, arrows, food, nuggets, glowstone dust, phantom membrane and occasional Echo Shards.
- The four-trade limit remains in place so the new options do not become an unlimited farm.

Target remains Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.3.0 — April Fools: The World Is A Joke

The Overworld now occasionally decides that normal Minecraft rules are optional.

### Daily world-wide pranks
- A new global anomaly can begin on a random morning. Every player in the Overworld sees the same event announcement.
- **Rubber Gravity:** falls become harmless bounces, and nearby creatures get a short jump-and-slow-fall burst.
- **Chicken Rain:** chickens drift down around players, with a strict local population cap and a world-event spawn limit.
- **Mob Disco:** nearby mobs spin and emit note particles for a short time.
- **Potato Weather:** baked potatoes drop from the sky in small, capped batches.
- **Worldwide Sugar Rush:** nearby mobs receive temporary speed and jump boosts.

### April Fools' Box
- Craft a reusable **April Fools' Box** from paper, a firework star, a slimeball and an Echo Shard.
- Right-click to trigger one of six local pranks: chicken shower, potato shower, mob disco, glowing mobs, a gravity hiccup or a creature-wide sugar rush.
- The box has a 60-second cooldown and does not consume itself.

### Safety and multiplayer
- These events are server-authoritative and visible to nearby players.
- Entity and item spawns are capped. The events do not place or break blocks, damage terrain, or force-load chunks.
- Existing Hollow Echoes creatures, relics, the Pocket Oracle, the Resonant Tuning Fork and treasure traders remain available.

Target remains Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.4.0 — Vanilla Mob Life

This update focuses on the creatures players already know. Special behaviours are attached to ordinary vanilla entities rather than replacing them with new mob types.

### Ordinary pigs become defenders
- A rare regular pig (about one in 280) can become a **Guard Pig**.
- It stays a normal pig, but fires arrows at nearby hostile monsters, including zombies.
- When a hostile gets close, it can build a small oak-fence barricade between itself and the threat.
- Each Guard Pig can place at most six fence blocks over its lifetime. It does not replace existing blocks.

### One in five regular zombies becomes a trader
- **20% of adult vanilla zombies** can become traders. They retain the normal zombie entity type and model; a leather helmet and merchant name mark the variant.
- They no longer target players and are protected from sunlight so they can be approached.
- They accept rotten flesh, gold, emeralds, copper, amethyst and iron, with the established reward pools and four-trade limit.
- The previous custom trader-zombie biome spawn is disabled. The registered legacy entity remains for compatibility with existing saved worlds.

### A cow that actually helps
- A rare regular cow can become a **Gardener Cow** and remain an ordinary cow.
- When a player is nearby, it plants wheat, carrots, potatoes or beetroot on empty, already-tilled farmland within the nearby garden area.
- It can plant at most eight crops, waits between planting attempts, and occasionally shares a few ridiculous messages with its player.
- It does not till soil or overwrite existing crops and blocks.

### More personality in the world
- Tamed wolves warn their owner when a hostile mob approaches.
- Rainbow sheep, treasure-sniffing pigs, sneezing creepers and fumbling skeletons remain.
- The ordinary empty boat shoreline hop now has one active server handler; a duplicate handler was removed to prevent double impulses.
- The custom War Pig and Barter Zombie biome spawn entries are disabled. Their old entity registrations are retained for existing worlds, but their spawn eggs are no longer in the standard creative tab.

### Performance and safety
- Behaviours are server-authoritative and tick at low frequency.
- Search areas are local and use already-loaded chunks.
- Crop planting only fills empty farmland; pig barricades only use air blocks with solid ground; existing structures are not replaced.

Target remains Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.5.0 — Upside-Down World

The April Fools spirit spreads from mobs to the landscape itself.

### Upside-Down Grove
- A sixth rare daily Overworld anomaly can open an **Upside-Down Grove** for two minutes.
- One or two strange trees may appear near online players. They use vanilla oak, birch or dark-oak blocks, with the leafy canopy below and root-like branches pointing into the sky.
- The event briefly makes nearby creatures buoyant with jump and slow-falling effects, accompanied by portal-like particles.
- Trees only appear over natural grass/dirt terrain, in an empty space check, and only in already-loaded chunks. Existing blocks and builds are never replaced.

### More strange vanilla personalities
- Rare **Guardian Goats** ram nearby hostile monsters and knock them away.
- Rare **Master Gardener Bees** accelerate a nearby crop when they return with nectar.
- Rare **Philosopher Villagers** share a rotating set of completely questionable observations with nearby players.
- These are ordinary goats, bees and villagers with persistent personality tags; no replacement entities or spawn eggs are introduced.

### Kept intact
- Guard Pigs, trader zombies (one in five adult zombies), Gardener Cows, wolf warnings, treasure pigs and Prism Sheep remain.
- The five existing April Fools events and the reusable April Fools' Box remain.
- All new behaviours are server-side, low-frequency and local. The grove never edits an occupied block.

## Hollow Echoes 3.6.0 — Mob Planetarium

### New Mob Planetarium anomaly
- A rare local event draws up to 12 already-loaded nearby mobs into short, moving orbits around the player.
- Orbiters temporarily stop targeting, follow collision-checked curved movement, glow and shed End Rod particles.
- The event lasts 14 seconds, has a long per-player cooldown, and only checks a compact area around the player.
- It does not spawn mobs, damage entities, change blocks, rearrange inventories or load chunks.
- Existing mob AI and attributes are not permanently modified; temporary visual effects expire naturally.

## Hollow Echoes 3.7.0 — Mob Strike

### New: synchronized Mob Strike event
- A rare local event gathers up to 14 already-loaded nearby mobs into a three-second protest.
- Participants cancel their current target, stop navigating and turn to face the player while smoke and angry-villager particles appear.
- At the end, the crowd scatters away in different directions with a short Speed boost.
- It has a per-player cooldown and requires at least four nearby participants.
- It does not spawn mobs, damage entities, change blocks, alter inventories or load chunks. The effect is temporary and stored on the participating mobs until they finish their escape.

## Hollow Echoes 3.8.0 — Mob Court

### New: Mob Court event
- A rare local event gathers up to 12 already-loaded nearby mobs for a seven-second wildlife trial.
- One creature is selected as the accused; the others turn toward it and form a silent jury.
- The accused glows and nervously spins while the jury casts its particle votes.
- When the verdict arrives, the whole group scatters. The accused gets the most dramatic getaway.
- The event requires at least five nearby participants and has a long per-player cooldown.
- It does not spawn mobs, cause damage, change blocks or load chunks. All temporary participant data is cleared after the event.

## Hollow Echoes 3.9.0 — Reliable Oddities & Living Mob Society

### Event reliability fixes
- Night ambushes no longer consume the whole night before the random roll. They retry on a short interval until an ambush actually succeeds, then stay done for that night.
- Aurora, meteor and gravity anomalies now run on per-world cooldowns instead of rigid day-number modulo gates.
- The Tempest no longer waits for one specific thirteenth-day pattern; it retries on eligible thunder evenings and backs off safely when no nearby ocean is found.
- Mob Court, Mob Strike, Mob Planetarium and the goat-led parade check more often and have shorter, clearly defined cooldowns.
- Mob Court witnesses now navigate into a loose ring around the accused rather than standing where they happened to be.

### Always-on social chaos
- Chickens can raise an alarm when an unignited Creeper approaches. Nearby farm animals scatter with a speed boost and smoke bursts.
- Groups of three or more pigs can rally into a squealing, jumping herd and gather around their lead pig.
- Villagers sometimes give nearby Iron Golems a glowing standing ovation; the golem jumps while the villagers cheer.
- These are local mob interactions, not scheduled world events. They only affect existing nearby entities and do not load chunks.

## Hollow Echoes 4.0.0 — Mob Society

### Living relationships
- Sheep now share danger: when one is attacked, nearby sheep form a short flock stampede and flee together from the threat.
- Bees now defend their colony: when a monster attacks a bee, nearby un-stung bees rally, target the attacker and swarm it with a short speed boost.
- These reactions trigger from actual mob interactions, not rare world-event schedules. They use only already-loaded nearby entities and temporary state.

### Reliability improvements retained
- Night ambushes retry after failed rolls and occur at most once per player per night.
- Aurora, meteor and gravity anomalies now use per-world cooldowns rather than rigid calendar-day modulo gates.
- Tempest checks eligible thunder evenings and backs off safely when it cannot find an ocean.
- Mob Court witnesses move into a ring around the accused. Mob Court, Mob Strike, Mob Planetarium, goat parade and Horizon Titans have more reasonable encounter timings.
- Previous permanent social behaviours remain: chickens warn nearby animals about creepers, pig herds rally and villagers applaud iron golems.

## Hollow Echoes 4.1.0 — Family Defence & Wolf Packs

### New: family defence
- When a monster attacks a baby animal, up to four nearby adult animals of the same species rush to defend it.
- Adults approach the attacker and deliver short, collision-free defensive headbutts with a capped attack rate.
- The response is temporary, species-specific and only affects already-loaded nearby animals.

### New: wild wolf pack response
- When a monster attacks an untamed wolf, up to six nearby wild wolves rally against the attacker.
- The pack receives a short speed boost, targets the threat and answers with a howl and alarm particles.
- Tamed wolves are deliberately excluded so the mechanic does not override player ownership.

### Earlier society systems retained
- Sheep share danger and flee as a flock when one is attacked.
- Bees defend an attacked colony member by swarming the monster.
- Chickens warn nearby animals about creepers; pig herds rally; villagers applaud iron golems.
- All these behaviours are local and event-driven, not tied to world-day calendars.

## Hollow Echoes 4.2.0 — Vanilla Contradictions

The mod now actively breaks familiar Minecraft expectations during ordinary play, not only during scheduled world anomalies.

### Everyday absurdity
- **Blocks echo:** breaking a block can cause a nearby block to answer with its own block-particle burst and a random note.
- **Blocks answer clicks:** right-clicking a block can trigger a short absurd response: the player briefly floats, nearby items jump, nearby mobs bounce and spin, or the player gets a tiny gravity hiccup. Normal block interaction is not cancelled.
- **Mobs refuse death:** a mob has a chance to reject its death once, return at one health, glow, float away and play a totem-like effect. It cannot repeatedly refuse death.
- **The floor betrays you:** grounded players can occasionally get a sudden exaggerated bounce.

### Food stops obeying expectations
- Vanilla food aftertastes are now much more likely: 1 in 10 completed vanilla food uses instead of 1 in 64.
- Eight possible aftertastes include speed, night vision, nausea, glowing, levitation, huge jumps, dolphin-like swimming and slow falling.

### The world glitches more often
- Reality glitches last 30 seconds and begin after a shorter initial wait.
- Follow-up glitches now recur after roughly 18–45 seconds instead of long quiet gaps.
- Existing effects remain: hotbar roulette, gravity sneezes, item uprisings, trampoline floors, sideways gravity, mob chaos, block choirs, gossiping chests, fake footsteps and more.

All new reactions are server-side, local and temporary. They do not replace terrain, delete inventory or force-load chunks. Normal block use and mob loot remain intact except that a mob which refuses death does not die on that hit.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.6.0 — Animal Uprising

Ordinary animals have decided that being passive is no longer an option.

- **Every pig is defensive.** When one pig is attacked, nearby pigs rally to its defence, rush the attacker and ram it. The herd response is capped locally and expires after a short fight.
- **Half of all cows can fly.** A marked cow launches away when struck, then floats down with temporary slow falling. This is a true escape reaction, not a cosmetic particle trick.
- **Sheep stampedes.** Hitting one sheep can panic and accelerate a nearby flock, sending the whole group scattering.
- **Rocket chickens.** Half of ordinary chickens react to danger with an absurd upward burst and a short slow-fall glide.
- **Goat retaliation.** A goat that gets hit can immediately headbutt its attacker.

The behaviours retain vanilla entity types and models. They are server-authoritative, use per-entity cooldowns, and keep group reactions local to avoid runaway entity or tick costs.
Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.7.0 — Mob Mayhem

The nonsense is no longer limited to a few farm animals. Most ordinary mobs now have a persistent random personality quirk while keeping their vanilla entity type, model and spawn rules.

- **Animals:** sudden sprint bursts, absurd hops, full-body spins or temporary glowing.
- **Hostile mobs:** occasional rival fights, frantic spinning, glowing super-jumps or portal-like bursts.
- **Aquatic mobs:** bubble-powered vertical launches or high-speed spinning swims.
- **Flying mobs:** erratic corkscrew boosts and sideways dives.
- **Villagers:** inexplicable sprinting fits or 360-degree hops.
- **Slimes:** oversized bounce launches with slime particles.
- **Other mobs:** random spins, short dashes or glowing jumps.

Around 76–90% of mobs receive one persistent quirk depending on their category. Each quirk triggers only every few seconds with a per-mob timer; effects are server-authoritative and do not spawn extra mobs or edit blocks.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.8.0 — Reality Meltdown

The mobs were only the beginning. Short world-wide reality glitches now erupt in the Overworld.

Seven temporary anomalies can begin without warning and last 36 seconds:
- **Hotbar Roulette:** two hotbar slots swap every five seconds. Items are never removed or duplicated, and the shuffle pauses while a container is open.
- **Gravity Sneeze:** players repeatedly bob upward, then drift down under Slow Falling.
- **Item Rebellion:** nearby dropped items spring into the air and scatter without being consumed.
- **The Floor Is A Trampoline:** solid ground occasionally bounces the player upward, with particles made from the actual floor block.
- **Block Echoes:** nearby blocks emit their own block particles and strange chimes. No terrain is changed.
- **Mob Blackout:** nearby mobs receive random speed, jump, glowing or slow-fall effects and spin around.
- **Camera Has Opinions:** the player's view spins in abrupt turns while portal particles flicker around them.

Anomalies are server-authoritative, local to the Overworld's loaded player area, and use short cooldowns. They do not delete inventory, break blocks, spawn extra mobs, or force-load chunks. A quiet interval separates each anomaly.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 2.9.0 — The World Is Watching

Six new global reality failures join the previous seven:
- **Sideways Gravity:** players and nearby mobs get sudden horizontal impulses in random directions.
- **Fake Meteor Party:** sand and gravel block particles appear to rain from the sky. They are only particles; no blocks fall or damage anything.
- **Chest Gossip:** nearby chests, trapped chests and barrels make suspicious opening and closing sounds and emit enchantment particles. Their inventories are untouched.
- **Whispering World:** strange messages appear in the action bar while eerie chimes sound from a random nearby direction.
- **Block Choir:** nearby solid blocks emit their own block particles while playing random note-block tones.
- **Someone Is Behind You:** fake footsteps and little dust puffs appear just behind the player.

There are now thirteen possible Reality Meltdown anomalies, each temporary and separated by a quiet interval. No blocks are replaced, no container inventories are changed, and the meteor shower is visual only.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.


## 3.0.0 — One Species, One Personality

The generic mob roulette has been replaced with a species-specific behaviour system. Every supported vanilla species receives its own persistent quirk; mobs no longer share one generic list of random effects.

### Signature behaviours by species
- **Rabbit:** checks headroom and launches into an absurd high hop.
- **Fox:** performs a sideways shadow-dash away from nearby players.
- **Wolf:** howls and rallies nearby wolves with a short speed boost.
- **Cat:** dodges sideways rather than fleeing in a straight line.
- **Horse, donkey, mule and llama:** perform a sudden gallop burst; the effect also works when ridden.
- **Creeper:** sneezes and hops only while unprimed, never starting its fuse.
- **Skeleton, stray and wither skeleton:** fumble, spin and briefly slow down.
- **Zombie, husk and drowned:** call nearby engaged zombies into a short horde rush.
- **Spider and cave spider:** kick off walls or pounce when chasing.
- **Enderman:** performs a fake blink with portal particles and speed, without teleporting into blocks.
- **Witch:** releases a potion sneeze and briefly regenerates.
- **Dolphin:** gets a bubble-powered swim boost, only while in water.
- **Squid and glow squid:** produce an ink burst and dart away, only while in water.
- **Bee:** creates a pollen spiral when carrying nectar.
- **Bat:** performs an erratic mid-air corkscrew.
- **Villager:** starts an inexplicable emergency meeting with nearby villagers.
- **Iron golem:** performs a heavy stomp and briefly braces itself.
- **Phantom:** makes a short night-time dive toward a nearby player.
- **Pillager:** performs a sharp backstep when a player gets close.
- **Guardian and elder guardian:** make a sudden underwater jet turn.
- **Evoker:** spins and emits soul-and-witch particles.
- **Snow golem:** performs a snow-dance with a quick spin.
- **Blaze and ghast:** emit ember or cloud spirals while drifting unpredictably.
- **Piglin and piglin brute:** perform a short gold-fever dance.
- **Hoglin and zoglin:** make an aggressive headbutt dash toward their target.
- **Ravager:** stomps and surges forward.
- **Vex:** darts sideways in a zigzag.
- **Shulker:** briefly fortifies itself with a glowing portal-like pulse.
- **Magma cube:** makes a high, unpredictable bounce.
- **Strider:** skates across lava with flame and smoke.
- **Turtle:** makes a slow bubble-powered cruise, only in water.
- **Panda:** rolls with a little puff cloud.
- **Polar bear:** gives a warning chime and a short burst of speed.
- **Parrot:** performs a musical wing-burst.
- **Ocelot:** pounces toward a nearby player.
- **Mooshroom:** releases a spore cloud.

### Position, size and compatibility corrections
- Movement is applied only when the destination bounding box is clear; jumps check headroom before launching.
- Aquatic quirks are disabled on land; lava skating only works in lava; phantom dives only happen at night near a player.
- Creeper sneezes never ignite or advance the fuse.
- Species keep their original vanilla model dimensions and collision boxes. No fake model scaling or mismatched hitboxes.
- Existing pig defence, half-flying cows, sheep stampedes, rocket chickens, goat counters, treasure pigs and rare personalities remain unchanged.
- Unrelated modded entity types are left alone.

All quirks are stored per entity and run on long cooldowns. Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## 3.1.0 — Every Mob Has a Problem

The world has officially lost its mind. This release adds a second, much louder species-specific behaviour layer. Around eighty vanilla mob types now have their own ridiculous routine, and any other modded mob that is not in the vanilla list receives a harmless generic glitch instead of being ignored.

### Farm animals have become a public-safety issue
- **Every pig is an archer.** Ordinary pigs fire arrows at nearby hostile monsters. Rare Guard Pigs keep their older barricade tricks too.
- **Every cow is an architect and an aircraft.** Cows can build one tiny wool-and-hay hut per cow on clear, flat ground, and they periodically launch into the air with Slow Falling.
- **Chickens** blast upward like feathered rockets.
- **Sheep** randomly change to bright colours and hold a one-animal disco.
- **Goats** headbutt nearby hostile mobs; **wolves** start a speed-boosting howl choir.
- **Horses** get sudden turbo bursts; **donkeys and mules** kick; **llamas** spit at monsters; **camels** sneeze dust.
- **Foxes** panic-dash, **cats** dodge like they are in an action film, and **rabbits** attempt moon jumps.
- **Pandas**, **polar bears**, **parrots**, **ocelots**, **bees** and **bats** each have their own tumble, blizzard, radio, pounce, buzz-tornado or sonar routine.

### The rest of the ecosystem is just as broken
- **Frogs** vault, **tadpoles** bubble-launch, **axolotls** heal nearby aquatic mobs, and **allays** start floating discos.
- **Sniffers** kick up dirt, **dolphins** turbo-swim, **squids** ink-jet away, **turtles** fortify, and fish form little schools.
- **Pufferfish** poison nearby hostile mobs; **mooshrooms** release mycelium parties.
- **Villagers** sprint into chaotic meetings; wandering traders perform fake disappearances; iron golems stomp; snow golems become snowball snipers.
- **Zombie families** start conga lines; **skeleton families** fire three-arrow fans; creepers sneeze-rocket without being primed.
- **Spiders** wall-kick; endermen fake-teleport; endermites and silverfish panic; witches burp magic.
- **Illagers** march, evokers fake-summon, ravagers perform stadium stomps, and vexes zigzag.
- **Slimes and magma cubes** moon-bounce; blazes make firework spirals; ghasts wobble; piglins dance for imaginary gold.
- **Hoglins and zoglins** charge, shulkers panic-pulse, striders skate on lava, guardians jet around underwater, phantoms make flybys, wardens create a bass-drop shockwave, and even the Wither and Ender Dragon have theatrical glitches.
- Giants get their own stomps. Any other modded mob gets a small movement-and-particle glitch.

### Guardrails
- Behaviour is assigned once and saved on each mob, including mobs already present in old worlds.
- Actions run on the server with per-mob cooldowns. Nearby searches are short and do not load chunks.
- Mob models and hitboxes are never resized.
- Pig arrows target hostile monsters, not players.
- Cow huts are the intentional exception to the no-terrain-edit rule: they use only empty blocks, require a flat supported 3×3 area, leave a doorway, and are limited to one hut per cow with a local anti-cluster check.
- No new mobs are spawned by these routines, and the creeper routine does not prime its fuse.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## 3.2.0 — The Chicken Is a Dinosaur Now

Hollow Echoes stops pretending the farm is safe.

- **Tyrant Chicken transformation:** when an adult chicken is hit, there is a 1-in-5 chance that it evolves into a full-size Tyrant Chicken. The original chicken is replaced by a custom registered entity, not a fake scale effect.
- **A proper dinosaur shape:** a custom animated model, custom green scale texture, oversized head and jaws, little clawed arms, muscular legs and a tail. Its registered collision box is sized for the larger rendered model.
- **It hunts players:** 72 health, high knockback resistance, fast pursuit, target acquisition, a 12-damage bite and a heavy knockback.
- **It roars:** the Tyrant Chicken gives off a deep ravager-like roar and a cloud of angry dust every few seconds.
- **It smashes its way forward:** when the mob-griefing gamerule is enabled, it breaks up to two ordinary blocks directly in its path every short interval, dropping them. It will not break block entities, containers, portals, command blocks, bedrock, obsidian or other explicitly protected blocks.
- **No infinite chicken apocalypse:** only one in five adult chickens transforms, and a local cap prevents more than five Tyrant Chickens from accumulating within 48 blocks.
- **Other mob nonsense continues:** pig archers, flying architect cows and the full 3.1 species chaos remain active.

The Tyrant Chicken is registered as a real entity with its own renderer, model layer, attributes and Russian/English name. It uses no additional dependency.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## 3.3.0 — Something Enormous Is Moving Out There

The horizon is no longer empty.

### Horizon Titans
- Three rare giant silhouettes can appear **138–172 blocks ahead of the player**, in daylight and only when the sky is visible.
- Their appearance is a rare world event, with a long per-player cooldown and a one-titan-per-area cap. They do not spawn beside the player or constantly refill the world.
- Each Titan has its own custom skin and identity: **Ashen Colossus**, **Abyssal Colossus** and **Mire Devourer**.
- A custom animated model makes them roughly **100 blocks tall**, with an approximately 100-block-wide collision footprint to account for the long tail and limbs.
- Most Titans begin as distant wanderers. They travel slowly across the horizon, rumble and throw ash into the air.
- **One in five** starts in hunting mode. Passive Titans can very rarely turn hostile when a player gets too close, and every Titan retaliates if attacked.
- A hunting Titan pursues players, uses a wide-area ground stomp and can bite at close range. It has 1,800 health and is intended as a rare, dangerous world encounter.
- A creative spawn egg is included for testing.
- Titans are non-physics world events: they can pass through terrain instead of getting permanently stuck on mountains or trees. They do not automatically destroy the landscape.

### Flowers, pollen and strange smoke
- Vanilla flowers and Hollow Echoes' existing herbs now release visible pollen motes during the day.
- Nearby bees occasionally receive a small speed boost while crossing pollen.
- Right-click a flower with an empty hand to gather 1–2 **Flower Pollen**. The plant is not destroyed.
- Craft two **Pollen Rolls** using paper, pollen and string.
- Using a Pollen Roll creates a drifting smoke cloud and gives short speed, slow-falling and nausea effects. There is a 20% chance of a brief levitation surprise and a 28-second cooldown.
- The pollen system and items are self-contained; no third-party mod or borrowed assets are required.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## 3.4.0 — White Pollen Madness

Flower pollen is now white, thick and deeply untrustworthy.

- All pollen motes and the pollen item icon use a white powder look instead of yellow wax-like particles.
- The Pollen Roll creates a dense, lingering white cloud for 14 seconds, with white ash, snowflake motes and soft smoke.
- The user gets a **34-second strong nausea screen-warp**, giving Minecraft's distortion effect time to become very noticeable, plus speed, slow falling and a short darkness pulse. A random overload can add levitation and a high jump.
- The cloud spreads to a 14-block radius and affects nearby players with additional nausea, occasional darkness and surprise levitation.
- Nearby creatures roll a random pollen-madness outcome: turbo speed-dashes, short levitation and slow falling, sudden heavy slowness, giant jumps or glowing spasms.
- Chickens, pigs, cows, sheep, bees and villagers get extra species-specific reactions: frantic clucks, pig zoomies, floating mooing, temporary rainbow sheep, bee swarms and villager celebration.
- Pollen-mad creatures are affected only on a per-entity cooldown; no mob multiplication, no terrain destruction and no forced chunk loads.
- Daytime flower pollen is now white ash and snowflake motes too.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## 3.5.0 — The Dinosaur Is Not a Chicken Anymore

### Tyrant Chicken is now an independent creature
- The creature no longer extends vanilla `Chicken`. It is a standalone `PathfinderMob` with its own goals, targeting, navigation, attributes and entity registration.
- Its renderer never uses `ChickenModel`. It has a dedicated Tyrannosaurid model with a long skull and muzzle, separate hinged jaw, visible teeth, thick neck, deep chest, heavy hind legs, tiny T-rex arms and a long counterbalancing tail.
- The jaw opens during idle and attack animations; the tail sways and the legs/arms animate during movement.
- Its entity dimensions are now **2.8 × 3.2 blocks**, and the model has its own enlarged shadow footprint.
- An adult vanilla chicken still has a 1-in-5 chance to transform when struck. The resulting dinosaur is a separate registered mob with 72 health, a 12-damage bite, strong knockback and its block-smashing charge.
- A dedicated spawn egg is available in the creative Oddities tab for direct testing.

### Goat-led Mob Parade
- A rare daytime event gathers up to 16 already-loaded nearby mobs into a conga-line parade behind a local goat (or another nearby mob if there is no goat).
- The parade mobs receive speed, jump and short Slow Falling, cancel their current target, hop, play note particles and follow the leader.
- The leader gets a temporary glowing crown of happy particles. Player-given mob names are never overwritten.
- The event does not spawn mobs, change blocks or load extra chunks. It has a long per-world cooldown.

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
