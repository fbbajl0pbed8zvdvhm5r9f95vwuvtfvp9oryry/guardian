package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.command.argument.ObjectiveArgument;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class TriggerCommand {
    private static final SimpleCommandExceptionType TRIGGER_NOT_PRIMED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.trigger.failed.unprimed", "You cannot trigger this objective yet"
    );
    private static final SimpleCommandExceptionType INVALID_TRIGGER_EXCEPTION = new SimpleCommandExceptionType(
        "commands.trigger.failed.invalid", "You can only trigger objectives that are 'trigger' type"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("trigger")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("objective", ObjectiveArgument.objective())
                        .executes(
                            commandContext -> addValue(
                                getScore(commandContext.getSource().getPlayerOrThrow(), ObjectiveArgument.getObjective(commandContext, "objective")), 1
                            )
                        )
                        .then(
                            CommandManager.literal("add")
                                .then(
                                    CommandManager.argument("value", IntegerArgumentType.integer())
                                        .executes(
                                            commandContext -> addValue(
                                                getScore(
                                                    commandContext.getSource().getPlayerOrThrow(), ObjectiveArgument.getObjective(commandContext, "objective")
                                                ),
                                                IntegerArgumentType.getInteger(commandContext, "value")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("set")
                                .then(
                                    CommandManager.argument("value", IntegerArgumentType.integer())
                                        .executes(
                                            commandContext -> setValue(
                                                getScore(
                                                    commandContext.getSource().getPlayerOrThrow(), ObjectiveArgument.getObjective(commandContext, "objective")
                                                ),
                                                IntegerArgumentType.getInteger(commandContext, "value")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int addValue(ScoreboardScore scoreboardScore, int i) {
        scoreboardScore.increase(i);
        return scoreboardScore.get();
    }

    private static int setValue(ScoreboardScore scoreboardScore, int i) {
        scoreboardScore.set(i);
        return i;
    }

    private static ScoreboardScore getScore(ServerPlayerEntity serverPlayerEntity, ScoreboardObjective scoreboardObjective) throws CommandSyntaxException {
        if (scoreboardObjective.getCriterion() == ScoreboardCriterion.TRIGGER) {
            throw INVALID_TRIGGER_EXCEPTION.create();
        }

        Scoreboard scoreboard = serverPlayerEntity.getScoreboard();
        String string = serverPlayerEntity.getScoreboardName();
        if (!scoreboard.hasScore(string, scoreboardObjective)) {
            throw TRIGGER_NOT_PRIMED_EXCEPTION.create();
        }

        ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
        if (scoreboardScore.isLocked()) {
            throw TRIGGER_NOT_PRIMED_EXCEPTION.create();
        }

        scoreboardScore.setLocked(true);
        return scoreboardScore;
    }
}

