package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.class_3915;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ChatSerializer;
import net.minecraft.util.Formatting;

public class SeedCommand {
    public static void method_20989(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("seed")
                .requires(lvt0 -> lvt0.method_17473().isSinglePlayer() || lvt0.method_17575(2))
                .executes(
                    commandContext -> {
                        long l = commandContext.getSource().method_17468().method_3581();
                        Text text = ChatSerializer.method_20188(
                            new LiteralText(String.valueOf(l))
                                .styled(
                                    style -> style.setFormatting(Formatting.GREEN)
                                        .setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, String.valueOf(l)))
                                        .setInsertion(String.valueOf(l))
                                )
                        );
                        commandContext.getSource().method_17459(new TranslatableText("commands.seed.success", text), false);
                        return (int)l;
                    }
                )
        );
    }
}

