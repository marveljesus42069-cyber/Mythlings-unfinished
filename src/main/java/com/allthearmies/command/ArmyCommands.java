package com.allthearmies.command;

import com.allthearmies.entity.ModEntities;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class ArmyCommands {
    private record SoldierProfile(double health, double damage, double speed, boolean wraith) {}

    private ArmyCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("unstableunits")
                .then(literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                        "Unstableunits: /unstableunits summon <null|general|commander|wraith> <amount>; " +
                        "or /unstableunits named <elytra|spoke|jamato|slicee|shelldon|all>. " +
                        "There is no configured unit-count cap."
                    ), false);
                    return 1;
                }))
                .then(literal("menu").executes(context -> {
                    openSummonMenu(context.getSource().getPlayerOrException());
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

    public static void openSummonMenu(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, ignored) -> new NullSummonMenu(id, inventory, player),
                Component.literal("Summon Null")
        ));
    }

    private static SimpleContainer createMenuItems() {
        SimpleContainer container = new SimpleContainer(9);
        net.minecraft.world.item.Item[] icons = {
                Items.NETHERITE_SWORD, Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE,
                Items.MACE, Items.ELYTRA, Items.PLAYER_HEAD, Items.GOLDEN_APPLE,
                Items.DIAMOND_SWORD, Items.SHIELD
        };
        String[] labels = {
                "Summon Null", "Summon General", "Summon Commander", "Summon Wraith",
                "Summon Elytra Commander", "Summon SpokeIsHere", "Summon JamatoP",
                "Summon _slicee", "Summon _Shelldon"
        };
        for (int i = 0; i < icons.length; i++) {
            ItemStack stack = new ItemStack(icons[i]);
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(labels[i]));
            container.setItem(i, stack);
        }
        return container;
    }

    private static final class NullSummonMenu extends ChestMenu {
        private final ServerPlayer owner;

        private NullSummonMenu(int id, Inventory inventory, ServerPlayer owner) {
            super(MenuType.GENERIC_9x1, id, inventory, createMenuItems(), 1);
            this.owner = owner;
        }

        @Override
        public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
            if (slotId >= 0 && slotId < 9 && player == owner) {
                switch (slotId) {
                    case 0 -> spawn(owner, "Null", profileFor("null"), 1);
                    case 1 -> spawn(owner, "General", profileFor("general"), 1);
                    case 2 -> spawn(owner, "Commander", profileFor("commander"), 1);
                    case 3 -> spawn(owner, "Wraith", profileFor("wraith"), 1);
                    case 4 -> summonOneNamed(owner, "_________", profileFor("elytra"));
                    case 5 -> summonOneNamed(owner, "SpokeIsHere", profileFor("spoke"));
                    case 6 -> summonOneNamed(owner, "JamatoP", profileFor("jamato"));
                    case 7 -> summonOneNamed(owner, "_slicee", profileFor("slicee"));
                    case 8 -> summonOneNamed(owner, "_Shelldon", profileFor("shelldon"));
                    default -> { }
                }
                owner.closeContainer();
                return;
            }
            super.clicked(slotId, button, clickType, player);
        }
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
        int spawned = spawn(player, display, profileFor(normalized), amount);
        player.sendSystemMessage(Component.literal("The Null Legion answers your call: " + spawned + " " + display + (spawned == 1 ? "" : "s") + "."));
        return spawned;
    }

    private static int summonNamed(ServerPlayer player, String character) {
        String[][] named = {
            {"elytra", "_________", "elytra"},
            {"spoke", "SpokeIsHere", "spoke"},
            {"jamato", "JamatoP", "jamato"},
            {"slicee", "_slicee", "slicee"},
            {"shelldon", "_Shelldon", "shelldon"}
        };
        if (character.equalsIgnoreCase("all")) {
            int total = 0;
            for (String[] entry : named) total += summonOneNamed(player, entry[1], profileFor(entry[2]));
            player.sendSystemMessage(Component.literal("Named Null characters summoned: " + total + " of 5."));
            return total;
        }
        for (String[] entry : named) {
            if (entry[0].equalsIgnoreCase(character)) return summonOneNamed(player, entry[1], profileFor(entry[2]));
        }
        player.sendSystemMessage(Component.literal("Named characters: elytra, spoke, jamato, slicee, shelldon, all."));
        return 0;
    }

    private static int summonOneNamed(ServerPlayer player, String name, SoldierProfile profile) {
        if (hasNamedEntity((ServerLevel) player.level(), name)) {
            player.sendSystemMessage(Component.literal(name + " already exists in this dimension (only one at a time)."));
            return 0;
        }
        return createSoldier(player, name, profile) == null ? 0 : 1;
    }

    private static int spawn(ServerPlayer player, String name, SoldierProfile profile, int amount) {
        int spawned = 0;
        for (int i = 0; i < amount; i++) {
            if (createSoldier(player, name, profile) != null) spawned++;
        }
        return spawned;
    }

    public static void summonFromTotem(ServerPlayer player) {
        Entity entity = createSoldier(player, "Null", profileFor("null"));
        player.sendSystemMessage(Component.literal(entity == null
                ? "The Totem of Null could not find a safe place to summon a soldier."
                : "The Totem of Null calls a Null soldier to your side."));
    }

    private static SoldierProfile profileFor(String type) {
        return switch (type) {
            case "general" -> new SoldierProfile(30.0, 7.0, 0.32, false);
            case "commander", "elytra" -> new SoldierProfile(40.0, 8.0, 0.34, false);
            case "wraith" -> new SoldierProfile(24.0, 7.0, 0.36, true);
            case "spoke", "jamato" -> new SoldierProfile(50.0, 9.0, 0.36, false);
            case "slicee" -> new SoldierProfile(40.0, 8.0, 0.32, false);
            case "shelldon" -> new SoldierProfile(40.0, 8.0, 0.34, false);
            default -> new SoldierProfile(20.0, 5.0, 0.30, false);
        };
    }

    private static Entity createSoldier(ServerPlayer player, String name, SoldierProfile profile) {
        ServerLevel level = (ServerLevel) player.level();
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 3);
        double angle = Math.random() * Math.PI * 2.0;
        Zombie entity = ModEntities.NULL_SOLDIER.create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) return null;

        entity.setCustomName(Component.literal(name));
        entity.setCustomNameVisible(true);
        // Put the owner and their soldiers on a private scoreboard team so the
        // soldier's vanilla targeting logic recognises its owner as an ally.
        String ownerTeamName = "uu" + player.getUUID().toString().replace("-", "").substring(0, 14);
        var scoreboard = level.getScoreboard();
        var ownerTeam = scoreboard.getPlayerTeam(ownerTeamName);
        if (ownerTeam == null) ownerTeam = scoreboard.addPlayerTeam(ownerTeamName);
        scoreboard.addPlayerToTeam(player.getScoreboardName(), ownerTeam);
        scoreboard.addPlayerToTeam(entity.getScoreboardName(), ownerTeam);
        entity.setPersistenceRequired();

        var maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        var attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        var movementSpeed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (maxHealth != null) maxHealth.setBaseValue(profile.health());
        if (attackDamage != null) attackDamage.setBaseValue(profile.damage());
        if (movementSpeed != null) movementSpeed.setBaseValue(profile.speed());
        entity.setHealth((float) profile.health());

        entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        entity.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        entity.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
        entity.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        entity.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(profile.wraith() ? Items.MACE : Items.NETHERITE_SWORD));
        if (!profile.wraith()) entity.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));

        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
        }) entity.setDropChance(slot, 0.0F);

        if (profile.wraith()) {
            entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1_000_000, 0, false, false, false));
        }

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
