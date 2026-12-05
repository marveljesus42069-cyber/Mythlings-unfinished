# All The Armies — Fabric 26.2

This repository is the Java Edition port of the Bedrock add-on **All The Armies V3.62**.

Target:
- Minecraft Java 26.2
- Fabric Loader 0.19.3
- Fabric API 0.161.0+26.2
- Java 25

The Bedrock pack contains custom entity definitions, item definitions, loot tables, structures, scripts, textures, models, and AI. These systems must be translated into Java/Fabric equivalents; Bedrock JSON and Script API files cannot be loaded directly by Fabric.

## Porting stages
1. Establish a clean Fabric 26.2 build.
2. Port the Totem of Null and its summoning/menu behavior.
3. Port the first Null Legion units and combat behavior.
4. Port additional factions, equipment, weapons, structures, and visuals in groups.

Every stage should compile before expanding the port.
