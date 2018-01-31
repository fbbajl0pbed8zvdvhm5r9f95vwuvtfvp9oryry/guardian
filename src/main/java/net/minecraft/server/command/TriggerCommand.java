package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.ObjectiveArgument;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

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
                .then(
                    CommandManager.argument("objective", ObjectiveArgument.objective())
                        .suggests((commandContext, suggestionsBuilder) -> suggestObjectives(commandContext.getSource(), suggestionsBuilder))
                        .executes(
                            commandContext -> incrementValue(
                                commandContext.getSource(),
                                getScore(commandContext.getSource().getPlayerOrThrow(), ObjectiveArgument.getObjective(commandContext, "objective"))
                            )
                        )
                        .then(
                            CommandManager.literal("add")
                                .then(
                                    CommandManager.argument("value", IntegerArgumentType.integer())
                                        .executes(
                                            commandContext -> addValue(
                                                commandContext.getSource(),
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
                                                commandContext.getSource(),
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

    public static CompletableFuture<Suggestions> suggestObjectives(CommandSourceStack commandSourceStack, SuggestionsBuilder suggestionsBuilder) {
        Entity entity = commandSourceStack.getEntity();
        List<String> list = Lists.newArrayList();
        if (entity != null) {
            Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
            String string = entity.getScoreboardName();

            for (ScoreboardObjective scoreboardObjective : scoreboard.getObjectives()) {
                if (scoreboardObjective.getCriterion() == ScoreboardCriterion.TRIGGER && scoreboard.hasScore(string, scoreboardObjective)) {
                    ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
                    if (!scoreboardScore.isLocked()) {
                        list.add(scoreboardObjective.getName());
                    }
                }
            }
        }

        return SuggestionProvider.suggestMatching(list, suggestionsBuilder);
    }

    private static int addValue(CommandSourceStack commandSourceStack, ScoreboardScore scoreboardScore, int i) {
        scoreboardScore.increase(i);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.trigger.add.success", scoreboardScore.getObjective().generateBracketedDisplayName(), i), true
        );
        return scoreboardScore.get();
    }

    private static int setValue(CommandSourceStack commandSourceStack, ScoreboardScore scoreboardScore, int i) {
        scoreboardScore.set(i);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.trigger.set.success", scoreboardScore.getObjective().generateBracketedDisplayName(), i), true
        );
        return i;
    }

    private static int incrementValue(CommandSourceStack commandSourceStack, ScoreboardScore scoreboardScore) {
        scoreboardScore.increase(1);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.trigger.simple.success", scoreboardScore.getObjective().generateBracketedDisplayName()), true
        );
        return scoreboardScore.get();
    }

    private static ScoreboardScore getScore(ServerPlayerEntity serverPlayerEntity, ScoreboardObjective scoreboardObjective) throws CommandSyntaxException {
        if (scoreboardObjective.getCriterion() != ScoreboardCriterion.TRIGGER) {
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

