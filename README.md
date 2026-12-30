# Pause Wave for NeoForge

This client-side port of [PauseWave 1.3.1](https://github.com/hdlolhfff/PauseWave/tree/31fe8a31a7087a2b2ec0baf35cb26c4f4f1f4b84) targets **Minecraft 1.21.1**, **NeoForge 21.1.268** and **Java 21**.

## Install

Place `PauseWave-neoforge-1.21.1-1.3.1.jar` in the client profile’s `mods` folder. Keep only one copy of Pause Wave in that profile. It needs no server installation, shader pack, Fabric API or OneConfig.

Enter a world and press **Esc**. A wave picks up the colors of the terrain as it moves toward you. The menu fades in over a pixelated background. Resume play to send the wave back out. The effect uses the world depth buffer, which third-party rendering mods and shader packs may change.

## Settings

Open **Mods → Pause Wave → Config** or edit `config/pausewave-client.toml` with the game closed. NeoForge creates this file on first launch. The port uses NeoForge settings independently of OneConfig profiles.

| Setting | Default | Range |
| --- | --- | --- |
| enabled | true | true or false |
| pauseMs | 300 ms | 100–1500 ms |
| delayMs | 160 ms | 0–600 ms |
| fadeMs | 350 ms | 0–1000 ms |
| resumeMs | 580 ms | 100–1500 ms |
| pixelate | true | true or false |
| pixelSize | 3 scaled GUI pixels | 1–12 |

The menu starts to appear after the pause wave and delay. With the defaults it begins fading in at 460 ms and is fully visible at 810 ms. Timing changes apply to the next transition.

## Build

Use JDK 21. Run `gradlew.bat clean build` on Windows or `sh gradlew clean build` on Linux and macOS. The first build needs internet access to resolve dependencies. Gradle runs the transition checks and writes the client JAR to `build/libs/`.

The port uses NeoForge render events to read the world before the hand pass and blend the wave after the GUI. A client mixin suppresses vanilla blur only for the pause screen when pixelation is active. The fragment shader uses GLSL 150 with individual uniforms.

## Credits and license

The shader and motion are adapted from Uranium Forge 1.20.1 0.1.2+test5 through the original PauseWave project. See [NOTICE](NOTICE), [LGPL 3.0](LICENSE) and [GPL 3.0](COPYING).
