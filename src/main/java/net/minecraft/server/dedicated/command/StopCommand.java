package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class StopCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("stop").requires(commandSourceStack -> commandSourceStack.hasPermissions(4)).executes(commandContext -> {
                commandContext.getSource().sendSuccess(new TranslatableText("commands.stop.stopping"), true);
                commandContext.getSource().getServer().stop(false);
                return 1;
            })
        );
    }
}

