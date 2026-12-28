# Hollow Echoes

A small exploration-focused Forge mod for **Minecraft 1.20.1**.

## Requirements
- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17

## Gameplay
- Resonant Ore and Deepslate Resonant Ore generate naturally underground throughout the Overworld.
- Mining either ore yields Echo Shards and experience. Silk Touch preserves the ore; Fortune improves shard drops.
- Craft a Tuning Fork with amethyst and sticks. Right-click it to detect the nearest nearby ore and receive its approximate distance and compass direction. It has a five-second cooldown and searches only already-loaded chunks.
- Craft an Echo Lamp from Echo Shards and amethyst. It gives off a soft light, releases subtle floating motes, and can be rung with a right-click.
- The first Echo Shard grants a small advancement and experience reward.

The fork can detect the familiar Overworld ores as well as the new resonant ore, so it remains useful after the first discovery.

## Build
Run `gradle --no-daemon build` with Java 17 and Gradle 8.8. The GitHub Actions workflow builds the mod on pushes and pull requests and uploads the JAR as an artifact.

## License
MIT. See [LICENSE](LICENSE).
