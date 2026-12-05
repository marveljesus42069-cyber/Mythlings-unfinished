package com.allthearmies.item;

import com.allthearmies.command.ArmyCommands;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class TotemOfNullItem extends Item {
    public TotemOfNullItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            ArmyCommands.summonFromTotem(serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }
}
