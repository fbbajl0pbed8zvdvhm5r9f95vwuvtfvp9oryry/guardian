package net.minecraft;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class class_4426 {
    public static void method_20944(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("say")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17530("message", class_4102.method_18091())
                        .executes(
                            commandContext -> {
                                Text text = class_4102.method_18093(commandContext, "message");
                                commandContext.getSource()
                                    .method_17473()
                                    .getPlayerManager()
                                    .sendToAll(new TranslatableText("chat.type.announcement", commandContext.getSource().method_17461(), text));
                                return 1;
                            }
                        )
                )
        );
    }
}

