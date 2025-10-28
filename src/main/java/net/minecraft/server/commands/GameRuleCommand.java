package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;

public class GameRuleCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("gamerule")
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        new GameRules(commandBuildContext.enabledFeatures())
            .visitGameRuleTypes(
                new GameRuleTypeVisitor() {
                    @Override
                    public <T> void visit(GameRule<T> gameRule) {
                        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilderx = Commands.literal(gameRule.id());
                        literalArgumentBuilder.then(
                            literalArgumentBuilderx.executes(commandContext -> GameRuleCommand.queryRule(commandContext.getSource(), gameRule))
                                .then(
                                    Commands.argument("value", gameRule.argument())
                                        .executes(commandContext -> GameRuleCommand.setRule(commandContext, gameRule))
                                )
                        );
                    }
                }
            );
        commandDispatcher.register(literalArgumentBuilder);
    }

    static <T> int setRule(CommandContext<CommandSourceStack> commandContext, GameRule<T> gameRule) {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        T object = commandContext.getArgument("value", gameRule.valueClass());
        commandSourceStack.getLevel().getGameRules().set(gameRule, object, commandContext.getSource().getServer());
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.gamerule.set", gameRule.id(), gameRule.serialize(object)), true);
        return gameRule.getCommandResult(object);
    }

    static <T> int queryRule(CommandSourceStack commandSourceStack, GameRule<T> gameRule) {
        T object = commandSourceStack.getLevel().getGameRules().get(gameRule);
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.gamerule.query", gameRule.id(), gameRule.serialize(object)), false);
        return gameRule.getCommandResult(object);
    }
}

