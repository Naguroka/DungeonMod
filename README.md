# DungeonMod

A Minecraft Forge mod that adds procedurally generated dungeons to the game world. Built for Minecraft using the Forge modding framework with Gradle for build management.

## Features

- Custom dungeon generation with configurable parameters
- Integration with Minecraft's world generation system
- Modular room and corridor layout system
- Loot table customization for dungeon chests

## Tech Stack

- Java
- Minecraft Forge
- Gradle (build system)

## Prerequisites

- Java Development Kit (JDK) 17
- Minecraft Forge MDK
- Gradle (included via wrapper)

## Building

1. Clone this repository:
```bash
git clone https://github.com/Naguroka/DungeonMod.git
cd DungeonMod
```

2. Build the mod:
```bash
./gradlew build
```

The compiled mod JAR will be in `build/libs/`.

## Installation

1. Install [Minecraft Forge](https://files.minecraftforge.net/) for the appropriate Minecraft version
2. Place the compiled JAR file into your Minecraft `mods/` folder
3. Launch Minecraft with the Forge profile

## Development

To set up a development environment:

```bash
./gradlew genEclipseRuns    # For Eclipse
./gradlew genIntellijRuns   # For IntelliJ IDEA
./gradlew genVSCodeRuns     # For VS Code
```

Run the client in development mode:
```bash
./gradlew runClient
```

## Project Structure

```
DungeonMod/
  src/main/java/       # Mod source code
  src/main/resources/  # Assets and mod metadata
  build.gradle         # Build configuration
  gradle.properties    # Mod version properties
```
