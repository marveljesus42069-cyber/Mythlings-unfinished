package com.allthearmies.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class ArmyCommands {
    private static final int MAX_PER_SUMMON = 100;
    private static final Identifier GOLEM_ID = Identifier.fromNamespaceAndPath("minecraft", "iron_golem");

    private ArmyCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("allthearmies")
                .then(literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                        "All The Armies: /allthearmies summon <null|general|commander|wraith> <1-100> " +
                        "or /allthearmies named <elytra|spoke|jamato|slicee|shelldon>"
                    ), false);
                    return 1;
                }))
                .then(literal("summon")
                    .then(argument("unit", StringArgumentType.word())
                        .then(argument("amount", IntegerArgumentType.integer(1, MAX_PER_SUMMON))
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
        String name = switch (normalized) {
            case "elytra" -> "_________";
            case "spoke" -> "SpokeIsHere";
            case "jamato" -> "JamatoP";
            case "slicee" -> "_slicee";
            case "shelldon" -> "_Shelldon";
            default -> null;
        };
        if (name == null) {
            player.sendSystemMessage(Component.literal("Named characters: elytra, spoke, jamato, slicee, shelldon."));
            return 0;
        }
        int spawned = spawn(player, name, 1);
        player.sendSystemMessage(Component.literal(spawned == 1 ? name + " answers your call." : name + " could not be summoned."));
        return spawned;
    }

    private static int spawn(ServerPlayer player, String name, int amount) {
        Level level = player.level();
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(GOLEM_ID)
            .orElseThrow(() -> new IllegalStateException("Missing temporary guardian entity type"))
            .value();
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 3);
        int spawned = 0;
        for (int i = 0; i < amount; i++) {
            int ring = i / 8;
            double angle = (i % 8) * (Math.PI / 4.0);
            int dx = (int) Math.round(Math.cos(angle) * (2 + ring * 1.5));
            int dz = (int) Math.round(Math.sin(angle) * (2 + ring * 1.5));
            Entity entity = type.create(level, EntitySpawnReason.TRIGGERED);
            if (entity == null) continue;
            entity.setCustomName(Component.literal(name));
            entity.setCustomNameVisible(true);
            entity.setPos(origin.getX() + dx + 0.5, origin.getY(), origin.getZ() + dz + 0.5);
            entity.setYRot(player.getYRot());
            if (level.addFreshEntity(entity)) spawned++;
        }
        return spawned;
    }
}
