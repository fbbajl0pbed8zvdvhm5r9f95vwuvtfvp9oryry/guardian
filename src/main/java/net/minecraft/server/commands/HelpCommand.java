package net.minecraft.server.commands;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

public class HelpCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(new TranslatableComponent("commands.help.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("help").executes((commandContext) -> {
            Map<CommandNode<CommandSourceStack>, String> map = commandDispatcher.getSmartUsage(commandDispatcher.getRoot(), (CommandSourceStack)commandContext.getSource());
            Iterator var3 = map.values().iterator();

            while(var3.hasNext()) {
                String string = (String)var3.next();
                ((CommandSourceStack)commandContext.getSource()).sendSuccess(new TextComponent("/" + string), false);
            }

            return map.size();
        })).then(Commands.argument("command", StringArgumentType.greedyString()).executes((commandContext) -> {
            ParseResults<CommandSourceStack> parseResults = commandDispatcher.parse((String)StringArgumentType.getString(commandContext, "command"), (CommandSourceStack)commandContext.getSource());
            if (parseResults.getContext().getNodes().isEmpty()) {
                throw ERROR_FAILED.create();
            } else {
                Map<CommandNode<CommandSourceStack>, String> map = commandDispatcher.getSmartUsage(((ParsedCommandNode)Iterables.getLast(parseResults.getContext().getNodes())).getNode(), (CommandSourceStack)commandContext.getSource());
                Iterator var4 = map.values().iterator();

                while(var4.hasNext()) {
                    String string = (String)var4.next();
                    CommandSourceStack var10000 = (CommandSourceStack)commandContext.getSource();
                    String var10003 = parseResults.getReader().getString();
                    var10000.sendSuccess(new TextComponent("/" + var10003 + " " + string), false);
                }

                return map.size();
            }
        })));
    }
}

