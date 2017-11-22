package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.GameProfileArgument;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class OpCommand {
    private static final SimpleCommandExceptionType PLAYER_IS_ALREADY_OP_EXCEPTION = new SimpleCommandExceptionType(
        "commands.op.failed", "Nothing changed, the player is already an operator"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("op")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(
                    CommandManager.argument("targets", GameProfileArgument.gameProfiles())
                        .suggests(
                            (commandContext, suggestionsBuilder) -> {
                                PlayerManager playerManager = commandContext.getSource().getServer().getPlayerManager();
                                return SuggestionProvider.suggestMatching(
                                    playerManager.getAll()
                                        .stream()
                                        .filter(serverPlayerEntity -> !playerManager.isOp(serverPlayerEntity.getGameProfile()))
                                        .map(PlayerEntity::getName),
                                    suggestionsBuilder
                                );
                            }
                        )
                        .executes(commandContext -> op(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))
                )
        );
    }

    private static int op(CommandSourceStack commandSourceStack, Collection<GameProfile> collection) throws CommandSyntaxException {
        PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (!playerManager.isOp(gameProfile)) {
                playerManager.addOp(gameProfile);
                i++;
                commandSourceStack.sendSuccess(new TranslatableText("commands.op.success", collection.iterator().next().getName()), true);
            }
        }

        if (i == 0) {
            throw PLAYER_IS_ALREADY_OP_EXCEPTION.create();
        } else {
            return i;
        }
    }
}

