package com.allthearmies.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class TotemOfNullItem extends Item {
    public TotemOfNullItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        // First playable port milestone: summon three player-created Null Legion guardians.
        // Player-created iron golems defend their owner and naturally fight hostile mobs.
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 2);
        int[][] offsets = {{0, 0}, {-2, 0}, {2, 0}};
        int spawned = 0;

        for (int[] offset : offsets) {
            BlockPos pos = origin.offset(offset[0], 0, offset[1]);
            IronGolem guardian = EntityType.IRON_GOLEM.create(level);
            if (guardian == null) {
                continue;
            }

            guardian.setPlayerCreated(true);
            guardian.setCustomName(net.minecraft.network.chat.Component.literal("Null Legion Guardian"));
            guardian.setCustomNameVisible(true);
            guardian.moveTo(pos, player.getYRot(), 0.0F);

            if (level.addFreshEntity(guardian)) {
                spawned++;
            }
        }

        if (spawned > 0) {
            player.getCooldowns().addCooldown(this, 20 * 60);
            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.75F);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "The Null Legion answers your call. " + spawned + " guardians summoned."
            ), true);
        }

        return InteractionResult.SUCCESS;
    }
}
