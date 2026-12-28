# Hollow Echoes

An exploration and small-world-survival mod for **Minecraft 1.20.1**.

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
A tiny collection of harmless oddities for players who enjoy unpredictable tools.
- **Pocket Oracle:** craft it from an Echo Shard, amethyst and a bone. Right-click for one of eight short omens: a brief buff, a brief nuisance, or absolutely nothing. It never consumes itself and has a 25-second cooldown.
- **Rubber Chicken:** craft it from a feather, leather, yellow wool and string. Its ridiculous squawk calls living chickens within 16 blocks toward you. It has a 35-second cooldown and does not consume itself.
- Both curios have their own pixel-art item textures and discovery advancements.

### Build
Run `gradle --no-daemon clean build` with Java 17 and Gradle 8.8. The GitHub Actions workflow builds the mod on pushes and pull requests and uploads the JAR as an artifact.

## License
MIT. See [LICENSE](LICENSE).

### Oddity survival (1.4.0)
The Overworld is no longer quite as safe after dark.
- **Land Squid:** a small, fast land predator that spawns in coastal, wooded and grassy biomes at night. Its slap briefly blinds and weakens you.
- **Sand Skitter:** a spiny desert hunter that leaps toward targets and leaves poison and slowness after a bite.
- **Echo Mite:** a tiny cave predator that can spawn below Y=48. Its bite causes hunger and disorientation.
- **Thorn Patch:** naturally generates in deserts, badlands and savannas. Crossing it hurts and slows living creatures. It can be broken and replanted.
- The three creatures have different health, speed, attack strength, sounds, loot and spawn eggs.

### Dedicated creative tab
All Hollow Echoes blocks, plants, food, tools, curios and creature spawn eggs are now collected in the **Hollow Echoes** tab instead of being scattered across vanilla tabs.


### Unstable survival (1.5.0)
Exploring the Overworld now comes with a few new kinds of trouble.
- **Bog Hopper:** a swamp predator with a heavy leap. Its hit can poison, disorient and slow you.
- **Pantry Thief:** a quick little scavenger from plains and forests. There is a chance that a successful bite steals one edible item from your inventory; it runs faster after getting a snack.
- **Wrong Night:** once per night, each player has a small chance to hear an ominous cave-like sound and draw a two-creature ambush from the local oddities.
- **Bouncecap Mushroom:** a strange forest mushroom that throws living creatures high into the air and briefly disorients them.
- **Spore Pod:** a poisonous plant found in swamps and dark forests. Standing on it releases a spore puff that poisons and confuses.
- Both new creatures have spawn eggs, distinct textures, loot tables and natural biome spawning. Both plants generate naturally in their own biome groups.

The separate **Hollow Echoes** creative tab now includes the new blocks and spawn eggs as well.

