package com.allthearmies.item;

import com.allthearmies.AllTheArmies;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final ResourceKey<Item> TOTEM_OF_NULL_KEY =
            ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(AllTheArmies.MOD_ID, "totem_of_null"));

    public static final Item TOTEM_OF_NULL = Registry.register(
            BuiltInRegistries.ITEM,
            TOTEM_OF_NULL_KEY,
            new TotemOfNullItem(new Item.Properties().setId(TOTEM_OF_NULL_KEY).stacksTo(1))
    );

    private ModItems() {}

    public static void initialize() {
        // Referencing the class initializes and registers the static item fields.
    }
}
