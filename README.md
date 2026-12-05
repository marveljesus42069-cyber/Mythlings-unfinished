# Unstableunits — Fabric 26.2

Unstableunits is a large-scale army and faction mod for Minecraft Java Edition.

Target:
- Minecraft Java 26.2
- Fabric Loader 0.19.3
- Fabric API 0.161.0+26.2
- Java 25

The original Bedrock add-on source contains custom entity definitions, item definitions, loot tables, structures, scripts, textures, models, and AI. These systems must be translated into Java/Fabric equivalents; Bedrock JSON and Script API files cannot be loaded directly by Fabric.

## Porting stages
1. Establish a clean Fabric 26.2 build.
2. Port the Totem of Null and its summoning/menu behavior.
3. Port the first Null Legion units and combat behavior.
4. Port additional factions, equipment, weapons, structures, and visuals in groups.

Every stage should compile before expanding the port.

## Current prototype
- The Fabric mod loads and builds for Java 26.2.
- `/unstableunits summon <null|general|commander|wraith> <amount>` is available.
- `/unstableunits named <elytra|spoke|jamato|slicee|shelldon|all>` is available.
- Summons currently use temporary iron-golem stand-ins. They are not yet the original custom units.
