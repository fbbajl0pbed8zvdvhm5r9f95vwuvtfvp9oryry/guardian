package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Map.Entry;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameRules;

public class GameRuleCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("gamerule")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));

        for (Entry<String, GameRules.GameRule> entry : GameRules.getAll().entrySet()) {
            literalArgumentBuilder.then(
                CommandManager.literal(entry.getKey())
                    .executes(commandContext -> query(commandContext.getSource(), entry.getKey()))
                    .then(
                        entry.getValue()
                            .getType()
                            .argument("value")
                            .executes(commandContext -> set(commandContext.getSource(), entry.getKey(), commandContext))
                    )
            );
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static int set(CommandSourceStack commandSourceStack, String string, CommandContext<CommandSourceStack> commandContext) {
        GameRules.Value value = commandSourceStack.getServer().getGameRules().getValue(string);
        value.getType().set(commandContext, "value", value);
        commandSourceStack.sendSuccess(new TranslatableText("commands.gamerule.set", string, value.get()), true);
        return value.getInt();
    }

    private static int query(CommandSourceStack commandSourceStack, String string) {
        GameRules.Value value = commandSourceStack.getServer().getGameRules().getValue(string);
        commandSourceStack.sendSuccess(new TranslatableText("commands.gamerule.query", string, value.get()), false);
        return value.getInt();
    }
}

