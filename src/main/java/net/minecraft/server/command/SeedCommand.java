package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class SeedCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("seed")
                .requires(commandSourceStack -> commandSourceStack.getServer().isSingleplayer() || commandSourceStack.hasPermissions(2))
                .executes(commandContext -> {
                    long l = commandContext.getSource().getWorld().getSeed();
                    commandContext.getSource().sendSuccess(new TranslatableText("commands.seed.success", l), false);
                    return (int)l;
                })
        );
    }
}

