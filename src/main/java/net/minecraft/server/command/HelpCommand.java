package net.minecraft.server.command;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import java.util.Map;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

public class HelpCommand {
    private static final SimpleCommandExceptionType NO_SUCH_COMMAND_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.help.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("help")
                .executes(commandContext -> {
                    Map<CommandNode<CommandSourceStack>, String> map = commandDispatcher.getSmartUsage(commandDispatcher.getRoot(), commandContext.getSource());

                    for (String string : map.values()) {
                        commandContext.getSource().sendSuccess(new LiteralText("/" + string), false);
                    }

                    return map.size();
                })
                .then(
                    CommandManager.argument("command", StringArgumentType.greedyString())
                        .executes(
                            commandContext -> {
                                ParseResults<CommandSourceStack> parseResults = commandDispatcher.parse(
                                    StringArgumentType.getString(commandContext, "command"), commandContext.getSource()
                                );
                                if (parseResults.getContext().getNodes().isEmpty()) {
                                    throw NO_SUCH_COMMAND_EXCEPTION.create();
                                }

                                Map<CommandNode<CommandSourceStack>, String> map = commandDispatcher.getSmartUsage(
                                    Iterables.getLast(parseResults.getContext().getNodes()).getNode(), commandContext.getSource()
                                );

                                for (String string : map.values()) {
                                    commandContext.getSource().sendSuccess(new LiteralText("/" + parseResults.getReader().getString() + " " + string), false);
                                }

                                return map.size();
                            }
                        )
                )
        );
    }
}

