package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.GameProfileArgument;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.Whitelist;
import net.minecraft.server.WhitelistEntry;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class WhitelistCommand {
    private static final SimpleCommandExceptionType ALREADY_ENABLED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.whitelist.alreadyOn", "Whitelist is already turned on"
    );
    private static final SimpleCommandExceptionType ALREADY_DISABLED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.whitelist.alreadyOff", "Whitelist is already turned off"
    );
    private static final SimpleCommandExceptionType ALREADY_WHITELISTED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.whitelist.add.failed", "Player is already whitelisted"
    );
    private static final SimpleCommandExceptionType NOT_WHITELISTED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.whitelist.remove.failed", "Player is not whitelisted"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("whitelist")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(CommandManager.literal("on").executes(commandContext -> enable(commandContext.getSource())))
                .then(CommandManager.literal("off").executes(commandContext -> disable(commandContext.getSource())))
                .then(CommandManager.literal("list").executes(commandContext -> listWhitelist(commandContext.getSource())))
                .then(
                    CommandManager.literal("add")
                        .then(
                            CommandManager.argument("targets", GameProfileArgument.gameProfiles())
                                .suggests(
                                    (commandContext, suggestionsBuilder) -> {
                                        PlayerManager playerManager = commandContext.getSource().getServer().getPlayerManager();
                                        return SuggestionProvider.suggestMatching(
                                            playerManager.getAll()
                                                .stream()
                                                .filter(serverPlayerEntity -> !playerManager.getWhitelist().isWhitelisted(serverPlayerEntity.getGameProfile()))
                                                .map(serverPlayerEntity -> serverPlayerEntity.getGameProfile().getName()),
                                            suggestionsBuilder
                                        );
                                    }
                                )
                                .executes(commandContext -> add(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))
                        )
                )
                .then(
                    CommandManager.literal("remove")
                        .then(
                            CommandManager.argument("targets", GameProfileArgument.gameProfiles())
                                .suggests(
                                    (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestMatching(
                                        commandContext.getSource().getServer().getPlayerManager().getWhitelistNames(), suggestionsBuilder
                                    )
                                )
                                .executes(commandContext -> remove(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))
                        )
                )
                .then(CommandManager.literal("reload").executes(commandContext -> reload(commandContext.getSource())))
        );
    }

    private static int reload(CommandSourceStack commandSourceStack) {
        commandSourceStack.getServer().getPlayerManager().reloadWhitelist();
        commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.reloaded"), true);
        commandSourceStack.getServer().kickNotWhitelistedPlayers(commandSourceStack);
        return 1;
    }

    private static int add(CommandSourceStack commandSourceStack, Collection<GameProfile> collection) throws CommandSyntaxException {
        Whitelist whitelist = commandSourceStack.getServer().getPlayerManager().getWhitelist();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (!whitelist.isWhitelisted(gameProfile)) {
                WhitelistEntry whitelistEntry = new WhitelistEntry(gameProfile);
                whitelist.add(whitelistEntry);
                commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.add.success", TextUtils.getDisplayName(gameProfile)), true);
                i++;
            }
        }

        if (i == 0) {
            throw ALREADY_WHITELISTED_EXCEPTION.create();
        } else {
            return i;
        }
    }

    private static int remove(CommandSourceStack commandSourceStack, Collection<GameProfile> collection) throws CommandSyntaxException {
        Whitelist whitelist = commandSourceStack.getServer().getPlayerManager().getWhitelist();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (whitelist.isWhitelisted(gameProfile)) {
                WhitelistEntry whitelistEntry = new WhitelistEntry(gameProfile);
                whitelist.remove(whitelistEntry);
                commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.remove.success", TextUtils.getDisplayName(gameProfile)), true);
                i++;
            }
        }

        if (i == 0) {
            throw NOT_WHITELISTED_EXCEPTION.create();
        }

        commandSourceStack.getServer().kickNotWhitelistedPlayers(commandSourceStack);
        return i;
    }

    private static int enable(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
        if (playerManager.isWhitelistEnforced()) {
            throw ALREADY_ENABLED_EXCEPTION.create();
        }

        playerManager.setEnforceWhitelist(true);
        commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.enabled"), true);
        commandSourceStack.getServer().kickNotWhitelistedPlayers(commandSourceStack);
        return 1;
    }

    private static int disable(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
        if (!playerManager.isWhitelistEnforced()) {
            throw ALREADY_DISABLED_EXCEPTION.create();
        }

        playerManager.setEnforceWhitelist(false);
        commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.disabled"), true);
        return 1;
    }

    private static int listWhitelist(CommandSourceStack commandSourceStack) {
        String[] strings = commandSourceStack.getServer().getPlayerManager().getWhitelistNames();
        if (strings.length == 0) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.none"), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.whitelist.list", strings.length, String.join(", ", strings)), false);
        }

        return strings.length;
    }
}

