package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameRules;

public class GameRuleCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("gamerule")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));
        GameRules.visit(
            new GameRules.Visitor() {
                @Override
                public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                    literalArgumentBuilder.then(
                        CommandManager.literal(key.getName())
                            .executes(commandContext -> GameRuleCommand.query(commandContext.getSource(), key))
                            .then(type.argument("value").executes(commandContext -> GameRuleCommand.set(commandContext, key)))
                    );
                }
            }
        );
        commandDispatcher.register(literalArgumentBuilder);
    }

    private static <T extends GameRules.Value<T>> int set(CommandContext<CommandSourceStack> commandContext, GameRules.Key<T> key) {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        T value = commandSourceStack.getServer().getGameRules().get(key);
        value.setAndNotify(commandContext, "value");
        commandSourceStack.sendSuccess(new TranslatableText("commands.gamerule.set", key.getName(), value.toString()), true);
        return value.getCommandResult();
    }

    private static <T extends GameRules.Value<T>> int query(CommandSourceStack commandSourceStack, GameRules.Key<T> key) {
        T value = commandSourceStack.getServer().getGameRules().get(key);
        commandSourceStack.sendSuccess(new TranslatableText("commands.gamerule.query", key.getName(), value.toString()), false);
        return value.getCommandResult();
    }
}

