package net.minecraft.server.dedicated.command;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import net.minecraft.server.BanEntry;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class BanListCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("banlist")
                .requires(
                    commandSourceStack -> (
                            commandSourceStack.getServer().getPlayerManager().getBans().isEnabled()
                                || commandSourceStack.getServer().getPlayerManager().getIpBans().isEnabled()
                        )
                        && commandSourceStack.hasPermissions(3)
                )
                .executes(
                    commandContext -> {
                        PlayerManager playerManager = commandContext.getSource().getServer().getPlayerManager();
                        return listBans(
                            commandContext.getSource(),
                            Lists.newArrayList(Iterables.concat(playerManager.getBans().getUsers(), playerManager.getIpBans().getUsers()))
                        );
                    }
                )
                .then(
                    CommandManager.literal("ips")
                        .executes(
                            commandContext -> listBans(
                                commandContext.getSource(), commandContext.getSource().getServer().getPlayerManager().getIpBans().getUsers()
                            )
                        )
                )
                .then(
                    CommandManager.literal("players")
                        .executes(
                            commandContext -> listBans(
                                commandContext.getSource(), commandContext.getSource().getServer().getPlayerManager().getBans().getUsers()
                            )
                        )
                )
        );
    }

    private static int listBans(CommandSourceStack commandSourceStack, Collection<? extends BanEntry<?>> collection) {
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.banlist.none"), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.banlist.list", collection.size()), false);

            for (BanEntry<?> banEntry : collection) {
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.banlist.entry", banEntry.getDisplayName(), banEntry.getSource(), banEntry.getReason()), false
                );
            }
        }

        return collection.size();
    }
}

