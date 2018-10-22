package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.class_3915;
import net.minecraft.text.TranslatableText;

public class ReloadCommand {
    public static void method_20919(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(CommandManager.method_17529("reload").requires(lvt0 -> lvt0.method_17575(3)).executes(commandContext -> {
            commandContext.getSource().method_17459(new TranslatableText("commands.reload.success"), true);
            commandContext.getSource().method_17473().method_14912();
            return 0;
        }));
    }
}

