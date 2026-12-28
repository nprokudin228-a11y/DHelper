# DHelper

A Minecraft Forge 1.20.1 companion mod with a Steve-like NPC and optional local Ollama chat integration.

## Requirements
- Minecraft 1.20.1
- Minecraft Forge 47.x
- Java 17

## Commands
- `/dhelper spawn` — spawn your DHelper companion.
- `/dhelper dismiss` — dismiss your companion.

## Ollama AI chat (host only)
DHelper sends addressed chat messages to Ollama running on the computer hosting the single-player world. Friends joining through e4mc/e4steam do not need to install or run Ollama separately; their chat reaches the integrated server hosted by you.

1. Install Ollama from https://ollama.com/download on the host computer.
2. Open a terminal and run `ollama run llama3.2` once to download and start the model.
3. Keep Ollama running while playing.
4. Spawn DHelper with `/dhelper spawn`.
5. Write in chat, for example: `Хелпер, привет`.

The default API address is `http://127.0.0.1:11434/api/chat`, and the default model is `llama3.2`. Optional Java system properties:
- `-Ddhelper.ollama.url=http://127.0.0.1:11434/api/chat`
- `-Ddhelper.ollama.model=llama3.2`

The mod makes asynchronous requests so the Minecraft server thread is not blocked while the model is thinking. Replies are broadcast to everyone in the world. Short per-player conversation context is retained in memory until the server closes.

**Current limitation:** this milestone enables AI conversation only. The model cannot yet gather items, craft, fight, build, or execute server commands. Those actions need a separate, permission-checked in-game task system.

If Ollama is not running or the model is unavailable, DHelper posts a helpful connection error in chat.

## Build
Run `gradle build` with Gradle 8.1+ and Java 17. The GitHub Actions workflow builds the mod automatically and uploads the JAR as an artifact.
