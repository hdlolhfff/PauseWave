# Fabric and NeoForge builds

Each build targets an exact Minecraft release and produces a client-only mod JAR. [The version list](versions.properties) records the supported releases and the NeoForge builds used to produce the JARs. A NeoForge build ending in `-beta` is published by NeoForge as a beta.

## Fabric

From the repository root, use JDK 25 to run Gradle. Install a JDK 21 toolchain for Minecraft 1.x targets. Gradle compiles each JAR for the Java version that its Minecraft profile requires.

```sh
./forge/gradlew -p ports -Ploader=fabric -PminecraftVersion=1.16 build
./forge/gradlew -p ports -Ploader=fabric -PminecraftVersion=26.4.1 build
```

The JAR is in `ports/build/fabric/<minecraft-version>/libs/`. Use `runClient` with the same properties to launch a development profile. That task uses the Java version required by the selected Minecraft release.

## NeoForge

Use JDK 25 to run the main Gradle build. Older Minecraft targets compile with a JDK 21 toolchain.

```sh
./forge/gradlew -p ports -Ploader=neoforge -PminecraftVersion=1.20.4 build
./forge/gradlew -p ports -Ploader=neoforge -PminecraftVersion=26.4.1 build
```

Minecraft 1.20.2, 1.20.3 and 1.20.5 use the legacy NeoGradle project. The 1.20.1 release uses NeoForge’s original Forge fork. Run both legacy projects with JDK 21.

```sh
./forge/legacy/gradlew -p ports/legacy -PminecraftVersion=1.20.2 build
./forge/legacy/gradlew -p forge/legacy -Ploader=neoforge -PminecraftVersion=1.20.1 build
```

The JAR is in `ports/build/neoforge/<minecraft-version>/libs/`. On Windows, use the corresponding `gradlew.bat` wrapper.

All builds run the shared timing checks. The loader-specific entry points provide configuration and connect the shared renderer to Minecraft’s render loop.
