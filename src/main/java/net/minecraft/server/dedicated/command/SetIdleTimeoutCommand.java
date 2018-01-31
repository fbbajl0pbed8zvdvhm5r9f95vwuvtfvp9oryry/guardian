package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class SetIdleTimeoutCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("setidletimeout")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(
                    CommandManager.argument("minutes", IntegerArgumentType.integer(0))
                        .executes(commandContext -> setIdleTimeout(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "minutes")))
                )
        );
    }

    private static int setIdleTimeout(CommandSourceStack commandSourceStack, int i) {
        commandSourceStack.getServer().setPlayerIdleTimeout(i);
        commandSourceStack.sendSuccess(new TranslatableText("commands.setidletimeout.success", i), true);
        return i;
    }
}

