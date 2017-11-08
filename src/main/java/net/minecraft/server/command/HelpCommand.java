package net.minecraft.server.command;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.LiteralText;

public class HelpCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("help")
                .executes(commandContext -> {
                    String[] strings = commandDispatcher.getAllUsage(commandDispatcher.getRoot(), commandContext.getSource(), false);

                    for (String string : strings) {
                        commandContext.getSource().sendSuccess(new LiteralText(string), false);
                    }

                    return strings.length;
                })
                .then(
                    CommandManager.argument("command", StringArgumentType.greedyString())
                        .executes(
                            commandContext -> {
                                ParseResults<CommandSourceStack> parseResults = commandDispatcher.parse(
                                    StringArgumentType.getString(commandContext, "command"), commandContext.getSource()
                                );
                                String[] strings = commandDispatcher.getAllUsage(
                                    Iterables.getLast(parseResults.getContext().getNodes().keySet()), commandContext.getSource(), false
                                );

                                for (String string : strings) {
                                    commandContext.getSource().sendSuccess(new LiteralText(string), false);
                                }

                                return strings.length;
                            }
                        )
                )
        );
    }
}

