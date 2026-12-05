package com.allthearmies.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class TotemOfNullItem extends Item {
    private static final Identifier GOLEM_ID = Identifier.fromNamespaceAndPath("minecraft", "iron_golem");

    public TotemOfNullItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        // Temporary Java prototype until the original custom Null entity and AI are ported.
        EntityType<?> guardianType = BuiltInRegistries.ENTITY_TYPE.get(GOLEM_ID);
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 2);
        int[][] offsets = {{0, 0}, {-2, 0}, {2, 0}};
        int spawned = 0;

        for (int[] offset : offsets) {
            BlockPos pos = origin.offset(offset[0], 0, offset[1]);
            Entity guardian = guardianType.create(level, EntitySpawnReason.TRIGGERED);
            if (guardian == null) continue;

            guardian.setCustomName(net.minecraft.network.chat.Component.literal("Null Legion Guardian"));
            guardian.setCustomNameVisible(true);
            guardian.moveTo(pos, player.getYRot(), 0.0F);

            if (level.addFreshEntity(guardian)) spawned++;
        }

        if (spawned > 0) {
            player.getCooldowns().addCooldown(GOLEM_ID, 20 * 60);
            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.75F);
            player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                    "The Null Legion answers your call. " + spawned + " guardians summoned."
            ));
        }

        return InteractionResult.SUCCESS;
    }
}
