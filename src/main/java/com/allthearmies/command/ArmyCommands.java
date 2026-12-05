package com.allthearmies.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class ArmyCommands {
    private static final int MAX_TOTAL_PER_COMMAND = 100;
    private static final int MAX_COMMANDERS = 27;
    private static final Identifier TEMPORARY_GUARDIAN =
            Identifier.fromNamespaceAndPath("minecraft", "iron_golem");

    private ArmyCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("allthearmies")
                .then(literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                        "All The Armies: /allthearmies summon <null|general|commander|wraith> <amount 1-100>; " +
                        "or /allthearmies named <elytra|spoke|jamato|slicee|shelldon|all>. " +
                        "The original summon menu allows up to 100 units total per summon and up to 27 Commanders."
                    ), false);
                    return 1;
                }))
                .then(literal("summon")
                    .then(argument("unit", StringArgumentType.word())
                        .then(argument("amount", IntegerArgumentType.integer(1, MAX_TOTAL_PER_COMMAND))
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
        if (normalized.startsWith("commander") && amount > MAX_COMMANDERS) {
            player.sendSystemMessage(Component.literal("The original summon menu allows up to 27 Commanders at once."));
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
            for (String[] entry : named) total += summonOneNamed(player, entry[0], entry[1]);
            player.sendSystemMessage(Component.literal("Named Null characters summoned: " + total + " of 5."));
            return total;
        }
        for (String[] entry : named) {
            if (entry[0].equals(normalized)) return summonOneNamed(player, entry[0], entry[1]);
        }
        player.sendSystemMessage(Component.literal("Named characters: elytra, spoke, jamato, slicee, shelldon, all."));
        return 0;
    }

    private static int summonOneNamed(ServerPlayer player, String key, String name) {
        if (hasNamedEntity(player.serverLevel(), name)) {
            player.sendSystemMessage(Component.literal(name + " already exists in this dimension (only one at a time)."));
            return 0;
        }
        Entity entity = createGuardian(player, name);
        if (entity == null) return 0;
        return 1;
    }

    private static int spawn(ServerPlayer player, String name, int amount) {
        int spawned = 0;
        for (int i = 0; i < amount; i++) {
            Entity entity = createGuardian(player, name);
            if (entity != null) spawned++;
        }
        return spawned;
    }

    private static Entity createGuardian(ServerPlayer player, String name) {
        ServerLevel level = player.serverLevel();
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(TEMPORARY_GUARDIAN)
            .orElseThrow(() -> new IllegalStateException("Missing temporary guardian entity type"))
            .value();
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 3);
        int index = level.getAllEntities().size() % 8;
        double angle = index * (Math.PI / 4.0);
        Entity entity = type.create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) return null;
        entity.setCustomName(Component.literal(name));
        entity.setCustomNameVisible(true);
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
