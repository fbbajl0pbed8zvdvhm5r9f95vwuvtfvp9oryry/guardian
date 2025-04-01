package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.players.PlayerUnlock;

public class UnlockCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register(
            Commands.literal("unlock")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("unlock", ResourceArgument.resource(commandBuildContext, Registries.PLAYER_UNLOCK))
                        .executes(
                            commandContext -> unlock(
                                commandContext.getSource(), ResourceArgument.getResource(commandContext, "unlock", Registries.PLAYER_UNLOCK)
                            )
                        )
                )
        );
    }

    private static int unlock(CommandSourceStack commandSourceStack, Holder<PlayerUnlock> holder) throws CommandSyntaxException {
        if (holder.value().parent().isPresent()) {
            unlock(commandSourceStack, holder.value().parent().get());
        }

        commandSourceStack.getPlayerOrException().forceUnlock(holder);
        return 1;
    }
}

