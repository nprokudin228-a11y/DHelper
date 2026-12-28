# DHelper

A Minecraft Forge 1.20.1 companion mod. The first milestone adds a Steve-like NPC, a spawn command, basic chat greetings, and owner-following behaviour. The code is structured so an AI provider can be added later without giving the model direct access to game internals.

## Requirements
- Minecraft 1.20.1
- Minecraft Forge 47.x
- Java 17

## Commands
- `/dhelper spawn` — spawn your DHelper companion.
- `/dhelper dismiss` — dismiss your companion.

## Chat
Address the companion with `Хелпер` or `DHelper`. The initial build uses simple built-in replies; AI integration is planned for a later version.

## Build
Run `gradle build` with Gradle 8.1+ and Java 17. The GitHub Actions workflow builds the mod automatically and uploads the JAR as an artifact.
