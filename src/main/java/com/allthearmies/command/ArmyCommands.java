package com.allthearmies.command;

import com.allthearmies.entity.ModEntities;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class ArmyCommands {
    private ArmyCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("unstableunits")
                .then(literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                        "Unstableunits: /unstableunits summon <null|general|commander|wraith> <amount>; " +
                        "or /unstableunits named <elytra|spoke|jamato|slicee|shelldon|all>. " +
                        "There is no unit-count limit."
                    ), false);
                    return 1;
                }))
                .then(literal("summon")
                    .then(argument("unit", StringArgumentType.word())
                        .then(argument("amount", IntegerArgumentType.integer(1))
                            .executes(context -> summon(
                                context.getSource().getPlayerOrException(),
                                StringArgumentType.getString(context, "unit"),
                                IntegerArgumentType.getInteger(context, "amount")
                            ))
                        )
                    )
                )
                .then(literal("named")
                    .then(argument("character", StringArgumentType.word())
                        .executes(context -> summonNamed(
                            context.getSource().getPlayerOrException(),
                            StringArgumentType.getString(context, "character")
                        ))
                    )
                )
            )
        );
    }

    private static int summon(ServerPlayer player, String unit, int amount) {
        String normalized = unit.toLowerCase();
        String display = switch (normalized) {
            case "null", "nulls" -> "Null";
            case "general", "generals" -> "General";
            case "commander", "commanders" -> "Commander";
            case "wraith", "wraiths" -> "Wraith";
            default -> null;
        };
        if (display == null) {
            player.sendSystemMessage(Component.literal("Choose null, general, commander or wraith."));
            return 0;
        }
        int spawned = spawn(player, display, amount);
        player.sendSystemMessage(Component.literal("The Null Legion answers your call: " + spawned + " " + display + (spawned == 1 ? "" : "s") + "."));
        return spawned;
    }

    private static int summonNamed(ServerPlayer player, String character) {
        String normalized = character.toLowerCase();
        String[][] named = {
            {"elytra", "_________"},
            {"spoke", "SpokeIsHere"},
            {"jamato", "JamatoP"},
            {"slicee", "_slicee"},
            {"shelldon", "_Shelldon"}
        };
        if (normalized.equals("all")) {
            int total = 0;
            for (String[] entry : named) total += summonOneNamed(player, entry[1]);
            player.sendSystemMessage(Component.literal("Named Null characters summoned: " + total + " of 5."));
            return total;
        }
        for (String[] entry : named) {
            if (entry[0].equals(normalized)) return summonOneNamed(player, entry[1]);
        }
        player.sendSystemMessage(Component.literal("Named characters: elytra, spoke, jamato, slicee, shelldon, all."));
        return 0;
    }

    private static int summonOneNamed(ServerPlayer player, String name) {
        if (hasNamedEntity((ServerLevel) player.level(), name)) {
            player.sendSystemMessage(Component.literal(name + " already exists in this dimension (only one at a time)."));
            return 0;
        }
        return createSoldier(player, name) == null ? 0 : 1;
    }

    private static int spawn(ServerPlayer player, String name, int amount) {
        int spawned = 0;
        for (int i = 0; i < amount; i++) {
            if (createSoldier(player, name) != null) spawned++;
        }
        return spawned;
    }

    public static void summonFromTotem(ServerPlayer player) {
        Entity entity = createSoldier(player, "Null");
        player.sendSystemMessage(Component.literal(entity == null
                ? "The Totem of Null could not find a safe place to summon a soldier."
                : "The Totem of Null calls a Null soldier to your side."));
    }

    private static Entity createSoldier(ServerPlayer player, String name) {
        ServerLevel level = (ServerLevel) player.level();
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 3);
        double angle = Math.random() * Math.PI * 2.0;
        Zombie entity = ModEntities.NULL_SOLDIER.create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) return null;

        entity.setCustomName(Component.literal(name));
        entity.setCustomNameVisible(true);
        entity.setPersistenceRequired();
        entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        entity.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        entity.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
        entity.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        entity.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        entity.setDropChance(EquipmentSlot.HEAD, 0.0F);
        entity.setDropChance(EquipmentSlot.CHEST, 0.0F);
        entity.setDropChance(EquipmentSlot.LEGS, 0.0F);
        entity.setDropChance(EquipmentSlot.FEET, 0.0F);
        entity.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        entity.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        entity.setPos(origin.getX() + Math.cos(angle) * 2.5 + 0.5, origin.getY(), origin.getZ() + Math.sin(angle) * 2.5 + 0.5);
        entity.setYRot(player.getYRot());
        return level.addFreshEntity(entity) ? entity : null;
    }

    private static boolean hasNamedEntity(ServerLevel level, String name) {
        for (Entity entity : level.getAllEntities()) {
            Component customName = entity.getCustomName();
            if (customName != null && customName.getString().equals(name)) return true;
        }
        return false;
    }
}
