# PauseWave for Forge

PauseWave adds the depth-based pause and resume wave to Forge. It runs on the client and works in singleplayer and multiplayer. You can change the animation or disable it in `config/pausewave-client.toml`.

## Minecraft versions

| Minecraft | Java for playing |
| --- | ---: |
| 1.16.1 through 1.16.5 | 8 |
| 1.17.1 | 16 |
| 1.18, 1.18.1, 1.18.2 | 17 |
| 1.19 through 1.19.4 | 17 |
| 1.20 through 1.20.4 | 17 |
| 1.20.6 | 21 |
| 1.21, 1.21.1, 1.21.3 through 1.21.11 | 21 |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | 25 |

The [version list](versions.properties) pairs each Minecraft version with its minimum Forge build. Forge's release catalog has no builds for Minecraft 1.16, 1.17, 1.20.5 or 1.21.2. [Forge release catalog](https://files.minecraftforge.net/net/minecraftforge/forge/)

Install the matching Forge build, then put only the JAR named for your Minecraft version in that profile’s `mods` folder. Enter a world and press **Esc**. The renderer on versions through 1.21.5 requires OpenGL 3.2 for the wave.

## Build from source

Run these commands from the repository root. On Windows, use the `gradlew.bat` in the corresponding directory and pass the same Gradle arguments.

**Minecraft 1.16.1 through 1.21.10.** Run Gradle with JDK 21. ForgeGradle also uses the target Minecraft JDK from the table for some older versions. If it is outside Gradle’s standard locations, pass its directory with `-Porg.gradle.java.installations.paths=/path/to/jdk`.

```sh
./forge/legacy/gradlew -p forge/legacy --no-daemon build -PminecraftVersion=1.16.1
```

**Minecraft 1.21.11 and newer.** Run Gradle with JDK 25 and make JDK 21 available to Gradle if building 1.21.11.

```sh
./forge/gradlew -p forge build -PminecraftVersion=26.4.1
```

The build runs the shared animation timing checks and writes `forge/build/<minecraft-version>/libs/PauseWave-forge-<minecraft-version>-1.3.1.jar`. Use its `runClient` task in place of `build` to launch a development client.

On Linux or macOS, run `./forge/build-all.sh` to build every listed version. Set `PAUSEWAVE_JDK21` and `PAUSEWAVE_JDK25` to the two JDK directories. You can also pass specific Minecraft versions to the script.
