package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class TriggerCommand {
    private static final SimpleCommandExceptionType ERROR_NOT_PRIMED = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.trigger.failed.unprimed")
    );
    private static final SimpleCommandExceptionType ERROR_INVALID_OBJECTIVE = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.trigger.failed.invalid")
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("trigger")
                .then(
                    Commands.argument("objective", ObjectiveArgument.objective())
                        .suggests((commandContext, suggestionsBuilder) -> suggestObjectives(commandContext.getSource(), suggestionsBuilder))
                        .executes(
                            commandContext -> simpleTrigger(
                                commandContext.getSource(),
                                getScore(commandContext.getSource().getPlayerOrException(), ObjectiveArgument.getObjective(commandContext, "objective"))
                            )
                        )
                        .then(
                            Commands.literal("add")
                                .then(
                                    Commands.argument("value", IntegerArgumentType.integer())
                                        .executes(
                                            commandContext -> addValue(
                                                commandContext.getSource(),
                                                getScore(
                                                    commandContext.getSource().getPlayerOrException(),
                                                    ObjectiveArgument.getObjective(commandContext, "objective")
                                                ),
                                                IntegerArgumentType.getInteger(commandContext, "value")
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("set")
                                .then(
                                    Commands.argument("value", IntegerArgumentType.integer())
                                        .executes(
                                            commandContext -> setValue(
                                                commandContext.getSource(),
                                                getScore(
                                                    commandContext.getSource().getPlayerOrException(),
                                                    ObjectiveArgument.getObjective(commandContext, "objective")
                                                ),
                                                IntegerArgumentType.getInteger(commandContext, "value")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    public static CompletableFuture<Suggestions> suggestObjectives(CommandSourceStack source, SuggestionsBuilder builder) {
        Entity entity = source.getEntity();
        List<String> list = Lists.newArrayList();
        if (entity != null) {
            Scoreboard scoreboard = source.getServer().getScoreboard();
            String string = entity.getScoreboardName();

            for (Objective objective : scoreboard.getObjectives()) {
                if (objective.getCriteria() == ObjectiveCriteria.TRIGGER && scoreboard.hasPlayerScore(string, objective)) {
                    Score score = scoreboard.getOrCreatePlayerScore(string, objective);
                    if (!score.isLocked()) {
                        list.add(objective.getName());
                    }
                }
            }
        }

        return SharedSuggestionProvider.suggest(list, builder);
    }

    private static int addValue(CommandSourceStack source, Score objective, int amount) {
        objective.add(amount);
        source.sendSuccess(new TranslatableComponent("commands.trigger.add.success", objective.getObjective().getFormattedDisplayName(), amount), true);
        return objective.getScore();
    }

    private static int setValue(CommandSourceStack source, Score objective, int value) {
        objective.setScore(value);
        source.sendSuccess(new TranslatableComponent("commands.trigger.set.success", objective.getObjective().getFormattedDisplayName(), value), true);
        return value;
    }

    private static int simpleTrigger(CommandSourceStack source, Score objectives) {
        objectives.add(1);
        source.sendSuccess(new TranslatableComponent("commands.trigger.simple.success", objectives.getObjective().getFormattedDisplayName()), true);
        return objectives.getScore();
    }

    private static Score getScore(ServerPlayer player, Objective objective) throws CommandSyntaxException {
        if (objective.getCriteria() != ObjectiveCriteria.TRIGGER) {
            throw ERROR_INVALID_OBJECTIVE.create();
        }

        Scoreboard scoreboard = player.getScoreboard();
        String string = player.getScoreboardName();
        if (!scoreboard.hasPlayerScore(string, objective)) {
            throw ERROR_NOT_PRIMED.create();
        }

        Score score = scoreboard.getOrCreatePlayerScore(string, objective);
        if (score.isLocked()) {
            throw ERROR_NOT_PRIMED.create();
        }

        score.setLocked(true);
        return score;
    }
}

