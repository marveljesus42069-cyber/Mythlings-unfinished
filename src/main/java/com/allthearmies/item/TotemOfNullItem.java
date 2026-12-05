package com.allthearmies.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class TotemOfNullItem extends Item {
    public TotemOfNullItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            player.sendSystemMessage(Component.literal(
                "Totem of Null: use /allthearmies help. Summon Nulls, Generals, Commanders, Wraiths or named characters."
            ));
        }
        return InteractionResult.SUCCESS;
    }
}
