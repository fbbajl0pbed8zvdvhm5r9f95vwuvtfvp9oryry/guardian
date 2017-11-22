package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.GameProfileArgument;
import net.minecraft.server.PlayerBans;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class PardonCommand {
    private static final SimpleCommandExceptionType PLAYER_IS_NOT_BANNED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.pardon.failed", "Nothing changed, the player isn't banned"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("pardon")
                .requires(
                    commandSourceStack -> commandSourceStack.getServer().getPlayerManager().getIpBans().isEnabled() && commandSourceStack.hasPermissions(3)
                )
                .then(
                    CommandManager.argument("targets", GameProfileArgument.gameProfiles())
                        .suggests(
                            (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestMatching(
                                commandContext.getSource().getServer().getPlayerManager().getBans().getNames(), suggestionsBuilder
                            )
                        )
                        .executes(commandContext -> pardon(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))
                )
        );
    }

    private static int pardon(CommandSourceStack commandSourceStack, Collection<GameProfile> collection) throws CommandSyntaxException {
        PlayerBans playerBans = commandSourceStack.getServer().getPlayerManager().getBans();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (playerBans.isBanned(gameProfile)) {
                playerBans.remove(gameProfile);
                i++;
                commandSourceStack.sendSuccess(new TranslatableText("commands.pardon.success", TextUtils.getDisplayName(gameProfile)), true);
            }
        }

        if (i == 0) {
            throw PLAYER_IS_NOT_BANNED_EXCEPTION.create();
        } else {
            return i;
        }
    }
}

