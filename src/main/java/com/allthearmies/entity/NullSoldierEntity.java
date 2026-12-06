package com.allthearmies.entity;

import com.allthearmies.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class NullSoldierEntity extends Zombie {
    public NullSoldierEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof NullSoldierEntity) return false;

        if (target instanceof Player player) {
            if (player.getTags().contains("NullAlly")) return false;

            for (String tag : getTags()) {
                if (tag.startsWith("unstableunits_owner_") && player.getTags().contains(tag)) {
                    return false;
                }
            }

            if (carriesNullTotem(player)) return false;
        }

        return super.canAttack(target);
    }

    private static boolean carriesNullTotem(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (isNullTotem(stack)) return true;
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isNullTotem(stack)) return true;
        }
        return false;
    }

    private static boolean isNullTotem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ModItems.TOTEM_OF_NULL)) return true;
        if (!stack.is(Items.TOTEM_OF_UNDYING)) return false;
        if (stack.has(DataComponents.ENCHANTMENTS)) return true;
        var customName = stack.get(DataComponents.CUSTOM_NAME);
        return customName != null && customName.getString().toLowerCase().contains("totem of null");
    }
}
