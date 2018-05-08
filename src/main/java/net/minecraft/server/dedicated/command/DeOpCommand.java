package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.GameProfileArgument;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class DeOpCommand {
    private static final SimpleCommandExceptionType PLAYER_IS_NOT_OP_EXCEPTION = new SimpleCommandExceptionType(
        "commands.deop.failed", "Nothing changed, the player is not an operator"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("deop")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(
                    CommandManager.argument("targets", GameProfileArgument.gameProfiles())
                        .suggests(
                            (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestMatching(
                                commandContext.getSource().getServer().getPlayerManager().getOpNames(), suggestionsBuilder
                            )
                        )
                        .executes(commandContext -> deop(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))
                )
        );
    }

    private static int deop(CommandSourceStack commandSourceStack, Collection<GameProfile> collection) throws CommandSyntaxException {
        PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (playerManager.isOp(gameProfile)) {
                playerManager.removeOp(gameProfile);
                i++;
                commandSourceStack.sendSuccess(new TranslatableText("commands.deop.success", collection.iterator().next().getName()), true);
            }
        }

        if (i == 0) {
            throw PLAYER_IS_NOT_OP_EXCEPTION.create();
        }

        commandSourceStack.getServer().kickNotWhitelistedPlayers(commandSourceStack);
        return i;
    }
}

