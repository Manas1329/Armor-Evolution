# Building Armor Evolution

## Local build
1. Install a **Java 8 JDK** (for example Temurin 8) and set `JAVA_HOME` to it.
2. In the project folder:

       Windows:      gradlew.bat setupDecompWorkspace build
       Linux/macOS:  chmod +x gradlew && ./gradlew setupDecompWorkspace build

   The first run downloads Gradle 4.9, Forge and Minecraft and takes a while.
3. The mod is `build/libs/armorevolution-1.12.2-1.0.0.jar`.

To play from the workspace: `gradlew runClient`.

## VS Code
Open the folder with the "Extension Pack for Java" installed and run the commands
above in the terminal. Set `java.configuration.runtimes` to your JDK 8. Recent
versions of the Java extension may not import a Gradle 4.9 project cleanly; the
command line build is the reference.

## Building without a local setup
Push the folder to a GitHub repository. `.github/workflows/build.yml` builds it
with Java 8; download the JAR from the run's "armorevolution-jar" artifact.

## What has been verified
The authoring environment could not reach Forge's Maven or Mojang's servers.

Done:
- Core logic (XP, thresholds, recipe generation, payment) compiled with Java 8 and
  passed its unit tests, including 100,000 generated recipes.
- All sources compile with Java 8 against hand-written stand-ins for the
  Minecraft and Forge classes. This checks syntax and types, not the real API.
- Damage event order and Forge signatures were read from MinecraftForge 1.12.x.
- JSON files parse and language keys used by the code exist.

Not done:
- **No real Gradle build, so no JAR.** Some vanilla method names (for example in
  the GUI, container and attribute code) could not be confirmed from source.
- **Nothing has been run in Minecraft.** Use TESTING.md.

If the build fails, the compiler error with file and line is enough to fix it.

## Textures
Placeholders are in `src/main/resources/assets/armorevolution/textures/`. Replace
the PNGs at the same size (GUI canvas 256x256, drawn area 256x234), or edit and
run `python tools/make_textures.py` (needs Pillow). Slot positions must match
`ContainerArmory`.
