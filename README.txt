Monotone GUI - Fabric 1.21.4 (client-side)

BUILD
 1. Easiest: go to https://fabricmc.net/develop/template , pick Minecraft 1.21.4, generate a template
    (this gives you the Gradle wrapper), then copy this project's  src/  folder over the template's src/
    (replace fabric.mod.json too).  OR use Gradle 8.12+ directly in this folder.
 2. Run:  ./gradlew build        (Windows: gradlew.bat build)
 3. The mod jar is in build/libs/  (use the one WITHOUT "-sources").
 4. Put the jar in your mods folder next to Fabric API.

CONFIG
 After the first launch, edit  config/monotone_gui.txt  and put your dimension ID on the first line,
 e.g.   mynamespace:my_dimension     Restart the game after changing it.

The shader pack (MonotoneDim) handles the 3D world, fog and clouds; this mod handles the GUI.
