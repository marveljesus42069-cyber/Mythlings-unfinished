package com.allthearmies.entity;

import com.allthearmies.AllTheArmies;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.zombie.Zombie;

public final class ModEntities {
    public static final ResourceKey<EntityType<?>> NULL_SOLDIER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath(AllTheArmies.MOD_ID, "null_soldier"));

    public static final EntityType<Zombie> NULL_SOLDIER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            NULL_SOLDIER_KEY,
            EntityType.Builder.<Zombie>of((entityType, level) -> new Zombie(entityType, level), MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .build(NULL_SOLDIER_KEY)
    );

    private ModEntities() {}

    public static void initialize() {
        // Forces entity registration during mod initialization.
    }
}
