package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class SeedCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("seed")
                .requires(commandSourceStack -> commandSourceStack.getServer().isSingleplayer() || commandSourceStack.hasPermissions(2))
                .executes(
                    commandContext -> {
                        long l = commandContext.getSource().getWorld().getSeed();
                        Text text = TextUtils.wrapInSquareBrackets(
                            new LiteralText(String.valueOf(l))
                                .withStyle(
                                    style -> style.setColor(Formatting.GREEN)
                                        .setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, String.valueOf(l)))
                                        .setInsertion(String.valueOf(l))
                                )
                        );
                        commandContext.getSource().sendSuccess(new TranslatableText("commands.seed.success", text), false);
                        return (int)l;
                    }
                )
        );
    }
}

