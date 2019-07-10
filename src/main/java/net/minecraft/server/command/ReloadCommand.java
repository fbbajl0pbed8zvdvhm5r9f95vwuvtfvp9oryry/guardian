package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class ReloadCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("reload").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).executes(commandContext -> {
                commandContext.getSource().sendSuccess(new TranslatableText("commands.reload.success"), true);
                commandContext.getSource().getServer().reloadResources();
                return 0;
            })
        );
    }
}

