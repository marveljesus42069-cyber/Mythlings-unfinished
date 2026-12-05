# Unstableunits — Fabric 26.2

Unstableunits is the Java/Fabric port of the supplied Bedrock add-on.

Target:
- Minecraft Java 26.2
- Fabric Loader 0.19.3
- Fabric API 0.161.0+26.2
- Java 25

The Bedrock source contains 212 entity definitions, 117 item definitions, 710 loot tables, 231 structures, and 14 JavaScript files, alongside resource-pack textures, models, animations, and render controllers. Bedrock JSON and Script API files cannot be loaded directly by Fabric; their behavior and assets must be translated.

## Porting stages
1. Establish a clean Fabric 26.2 build.
2. Port the Totem of Null and its summon menu.
3. Port the Null Legion units, equipment, stats, and combat behavior.
4. Port additional factions, equipment, weapons, structures, and visuals in groups.

Every stage should compile before expanding the port.

## Current prototype
- The mod builds for Minecraft Java 26.2 with Fabric.
- A registered `unstableunits:null_soldier` entity is used for the current Null Legion prototype. It is currently based on the vanilla zombie class; the original humanoid model, texture rendering, and full custom AI are not ported yet.
- `/unstableunits summon <null|general|commander|wraith> <amount>` is available. There is no configured unit-count cap; very large summons can overwhelm a world or server.
- Null, General, Commander, and Wraith prototypes now use the health, attack-damage, and movement values from their Bedrock entity definitions.
- Wraiths currently receive invisibility and a mace as a first pass at their Bedrock loadout.
- `/unstableunits named <elytra|spoke|jamato|slicee|shelldon|all>` is available, with the corresponding health, damage, and movement values copied from the source entity definitions.
- The Totem of Null item is registered. Its complete Bedrock summon menu and the rest of the original Totem interactions are still being ported.

This is an incremental port, not a finished conversion of the full add-on.
