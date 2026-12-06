package com.allthearmies.entity;

import com.allthearmies.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.level.Level;

public final class NullSoldierEntity extends Zombie {
    public NullSoldierEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        // Null Legion soldiers never attack one another.
        if (target instanceof NullSoldierEntity) return false;

        if (target instanceof Player player) {
            PlayerTeam myTeam = getTeam();
            PlayerTeam theirTeam = player.getTeam();

            // Owners are placed on the same private scoreboard team as their soldiers.
            if (myTeam != null && myTeam == theirTeam) return false;

            // Players can opt into the original NullAlly protection using a scoreboard team.
            if (theirTeam != null && "NullAlly".equalsIgnoreCase(theirTeam.getName())) return false;

            if (carriesNullTotem(player)) return false;
        }

        return super.canAttack(target);
    }

    private static boolean carriesNullTotem(Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (isNullTotem(inventory.getItem(i))) return true;
        }
        return isNullTotem(player.getOffhandItem());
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
