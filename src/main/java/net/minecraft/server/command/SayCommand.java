package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class SayCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("say")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("message", MessageArgument.message())
                        .executes(
                            commandContext -> {
                                Text text = MessageArgument.getMessage(commandContext, "message");
                                commandContext.getSource()
                                    .getServer()
                                    .getPlayerManager()
                                    .sendSystemMessage(new TranslatableText("chat.type.announcement", commandContext.getSource().getDisplayName(), text));
                                return 1;
                            }
                        )
                )
        );
    }
}

