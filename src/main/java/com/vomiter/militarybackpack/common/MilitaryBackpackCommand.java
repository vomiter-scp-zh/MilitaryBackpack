package com.vomiter.militarybackpack.common;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.vomiter.militarybackpack.common.camouflage.Camouflage;
import com.vomiter.militarybackpack.common.camouflage.CamouflageUtil;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;

import java.util.Arrays;
import java.util.Locale;

public final class MilitaryBackpackCommand {
    private static final DynamicCommandExceptionType INVALID_CAMOUFLAGE =
            new DynamicCommandExceptionType(value ->
                    Component.literal("Unknown camouflage type: " + value));

    private MilitaryBackpackCommand() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("military_backpack")
                        .then(
                                Commands.literal("get")
                                        .executes(context ->
                                                getCamouflage(
                                                        context.getSource()
                                                                .getPlayerOrException()
                                                )
                                        )
                        )
                        .then(
                                Commands.literal("remove")
                                        .executes(context ->
                                                removeCamouflage(
                                                        context.getSource()
                                                                .getPlayerOrException()
                                                )
                                        )
                        )
                        .then(
                                Commands.literal("set")
                                        .requires(source -> source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.ADMINS)))
                                        .then(
                                                Commands.argument("camouflage", StringArgumentType.word())
                                                        .suggests((context, builder) ->
                                                                SharedSuggestionProvider.suggest(
                                                                        Arrays.stream(Camouflage.values())
                                                                                .map(camouflage ->
                                                                                        camouflage.name()
                                                                                                .toLowerCase(Locale.ROOT)
                                                                                ),
                                                                        builder
                                                                )
                                                        )
                                                        .executes(context ->
                                                                setCamouflage(
                                                                        context.getSource().getPlayerOrException(),
                                                                        StringArgumentType.getString(
                                                                                context,
                                                                                "camouflage"
                                                                        )
                                                                )
                                                        )
                                        )
                        )
        );
    }

    private static int setCamouflage(
            ServerPlayer player,
            String camouflageName
    ) throws CommandSyntaxException {
        ItemStack stack = getHeldBackpack(player);

        Camouflage camouflage;

        try {
            camouflage = Camouflage.valueOf(
                    camouflageName.toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {
            throw INVALID_CAMOUFLAGE.create(camouflageName);
        }

        CamouflageUtil.set(stack, camouflage);
        player.getInventory().setChanged();

        player.sendSystemMessage(
                Component.literal(
                        "Camouflage Type = " + camouflage.name()
                )
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int getCamouflage(ServerPlayer player)
            throws CommandSyntaxException {
        ItemStack stack = getHeldBackpack(player);

        String camouflageName = CamouflageUtil.get(stack)
                .map(Enum::name)
                .orElse("NONE");

        player.sendSystemMessage(
                Component.literal(
                        "Camouflage Type = " + camouflageName
                )
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int removeCamouflage(ServerPlayer player)
            throws CommandSyntaxException {
        ItemStack stack = getHeldBackpack(player);

        boolean removed = CamouflageUtil.clear(stack);
        player.getInventory().setChanged();

        if (removed) {
            player.sendSystemMessage(
                    Component.literal("Camouflage removed")
            );
        } else {
            player.sendSystemMessage(
                    Component.literal("Camouflage Type = NONE")
            );
        }

        return Command.SINGLE_SUCCESS;
    }

    private static ItemStack getHeldBackpack(ServerPlayer player)
            throws CommandSyntaxException {
        ItemStack stack = player.getMainHandItem();

        if (!(stack.getItem() instanceof BackpackItem)) {
            throw NOT_HOLDING_BACKPACK;
        }

        return stack;
    }

    private static final CommandSyntaxException NOT_HOLDING_BACKPACK =
            new CommandSyntaxException(
                    CommandSyntaxException.BUILT_IN_EXCEPTIONS
                            .dispatcherUnknownArgument(),
                    Component.literal(
                            "You must hold a Sophisticated Backpacks backpack"
                    )
            );
}