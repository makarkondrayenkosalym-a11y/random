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

### Build
Run `gradle --no-daemon clean build` with Java 17 and Gradle 8.8. The GitHub Actions workflow builds the mod on pushes and pull requests and uploads the JAR as an artifact.

## License
MIT. See [LICENSE](LICENSE).
