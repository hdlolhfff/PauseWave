<img align="right" width="92" alt="Pause Wave icon" src="src/main/resources/assets/pausewave/icon.png">

# PauseWave

**A client-side pause animation for Minecraft 1.21.11 on Fabric.**

Press **Esc** and watch a wave sweep from the horizon toward you. It follows the depth of the world and picks up the colors of the blocks it passes. Your usual pause menu fades in over a pixelated view of the world. Resume and the wave travels back out.

[Download the latest jar](https://github.com/hdlolhfff/PauseWave/releases/latest) · [Report an issue](https://github.com/hdlolhfff/PauseWave/issues)

| Normal speed (1×) | Slow motion (½×) |
| :---: | :---: |
| ![A wave sweeps across a forest, reveals the OneClient pause menu, then reverses as play resumes.](docs/pausewave.gif) | ![The same pause and resume cycle at half speed, showing the wave moving between the distant lake and nearby leaves.](docs/pausewave-slow.gif) |

## Install

1. Use Minecraft **1.21.11** with Fabric Loader **0.18.4 or newer** and Java **21**.
2. Download the jar from Releases and place it in your profile’s `mods` folder. Keep just one version of PauseWave.
3. Launch Minecraft, enter a world and press **Esc**.

PauseWave works with OneClient’s pause menu and the vanilla menu. It runs entirely on the client. No shader pack or server installation is required.

## Adjust the animation

In OneClient, open **Mods → Pause Wave**. OneConfig saves your choices with your profile. Timing changes apply on the next transition. Without OneConfig, PauseWave uses the defaults below.

| Setting | Default | What it controls |
| --- | ---: | --- |
| Pause wave duration | 300 ms | How long the wave takes to reach you |
| Menu delay | 160 ms | Extra time to see the wave before the menu appears |
| Menu fade | 350 ms | How long the menu takes to become fully visible |
| Resume duration | 580 ms | How long the reverse wave takes when you unpause |
| Pixelated background | On | Keeps the world pixelated while the menu stays sharp |
| Pixel size | 3 | Width of each square in scaled GUI pixels |

To slow the wave down, increase its duration. To see the afterglow for longer, increase **Menu delay**. With the defaults, the menu starts appearing after 460 ms and finishes at 810 ms.

## Build from source

Use JDK 21 and the included Gradle wrapper. Place the OneConfig 1.13.0 Fabric jar for Minecraft 1.21.11 at `libs/OneConfig.jar`, or pass its location with `-PoneConfigJar`.

```sh
./gradlew clean build -PoneConfigJar="/path/to/OneConfig-1.21.11-fabric-1.13.0.jar"
```

The build runs the animation timing checks and writes the Fabric jar to `build/libs/`. OneConfig is a compile-only dependency.

## Credits and license

The shader and wave motion are adapted from Uranium Forge 1.20.1 0.1.2+test5. PauseWave is an independent project licensed under [LGPL-3.0-only](LICENSE). See [NOTICE](NOTICE) and the [GPLv3 text](COPYING).
