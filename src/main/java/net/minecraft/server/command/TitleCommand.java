package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.TextArgument;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class TitleCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("title")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .then(
                            CommandManager.literal("clear")
                                .executes(commandContext -> clear(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets")))
                        )
                        .then(
                            CommandManager.literal("reset")
                                .executes(commandContext -> reset(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets")))
                        )
                        .then(
                            CommandManager.literal("title")
                                .then(
                                    CommandManager.argument("title", TextArgument.text())
                                        .executes(
                                            commandContext -> show(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                TextArgument.getText(commandContext, "title"),
                                                TitlesS2CPacket.Type.TITLE
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("subtitle")
                                .then(
                                    CommandManager.argument("title", TextArgument.text())
                                        .executes(
                                            commandContext -> show(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                TextArgument.getText(commandContext, "title"),
                                                TitlesS2CPacket.Type.SUBTITLE
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("actionbar")
                                .then(
                                    CommandManager.argument("title", TextArgument.text())
                                        .executes(
                                            commandContext -> show(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                TextArgument.getText(commandContext, "title"),
                                                TitlesS2CPacket.Type.ACTIONBAR
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("times")
                                .then(
                                    CommandManager.argument("fadeIn", IntegerArgumentType.integer(0))
                                        .then(
                                            CommandManager.argument("stay", IntegerArgumentType.integer(0))
                                                .then(
                                                    CommandManager.argument("fadeOut", IntegerArgumentType.integer(0))
                                                        .executes(
                                                            commandContext -> times(
                                                                commandContext.getSource(),
                                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                                IntegerArgumentType.getInteger(commandContext, "fadeIn"),
                                                                IntegerArgumentType.getInteger(commandContext, "stay"),
                                                                IntegerArgumentType.getInteger(commandContext, "fadeOut")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int clear(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection) {
        TitlesS2CPacket titlesS2CPacket = new TitlesS2CPacket(TitlesS2CPacket.Type.CLEAR, null);

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.networkHandler.sendPacket(titlesS2CPacket);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.title.cleared.single", collection.iterator().next().getDisplayName()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.title.cleared.multiple", collection.size()), true);
        }

        return collection.size();
    }

    private static int reset(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection) {
        TitlesS2CPacket titlesS2CPacket = new TitlesS2CPacket(TitlesS2CPacket.Type.RESET, null);

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.networkHandler.sendPacket(titlesS2CPacket);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.title.reset.single", collection.iterator().next().getDisplayName()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.title.reset.multiple", collection.size()), true);
        }

        return collection.size();
    }

    private static int show(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, Text text, TitlesS2CPacket.Type type) throws CommandSyntaxException {
        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.networkHandler.sendPacket(new TitlesS2CPacket(type, TextUtils.updateForEntity(commandSourceStack, text, serverPlayerEntity)));
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.title.show." + type.name().toLowerCase(Locale.ROOT) + ".single", collection.iterator().next().getDisplayName()),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.title.show." + type.name().toLowerCase(Locale.ROOT) + ".multiple", collection.size()), true
            );
        }

        return collection.size();
    }

    private static int times(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, int i, int j, int k) {
        TitlesS2CPacket titlesS2CPacket = new TitlesS2CPacket(i, j, k);

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.networkHandler.sendPacket(titlesS2CPacket);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.title.times.single", collection.iterator().next().getDisplayName()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.title.times.multiple", collection.size()), true);
        }

        return collection.size();
    }
}

