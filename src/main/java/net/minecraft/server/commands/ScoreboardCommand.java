package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.ScoreboardSlotArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class ScoreboardCommand {
    private static final SimpleCommandExceptionType ERROR_OBJECTIVE_ALREADY_EXISTS = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.scoreboard.objectives.add.duplicate")
    );
    private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_EMPTY = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.scoreboard.objectives.display.alreadyEmpty")
    );
    private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_SET = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.scoreboard.objectives.display.alreadySet")
    );
    private static final SimpleCommandExceptionType ERROR_TRIGGER_ALREADY_ENABLED = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.scoreboard.players.enable.failed")
    );
    private static final SimpleCommandExceptionType ERROR_NOT_TRIGGER = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.scoreboard.players.enable.invalid")
    );
    private static final Dynamic2CommandExceptionType ERROR_NO_VALUE = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableComponent("commands.scoreboard.players.get.null", object, object2)
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("scoreboard")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.literal("objectives")
                        .then(Commands.literal("list").executes(commandContext -> listObjectives(commandContext.getSource())))
                        .then(
                            Commands.literal("add")
                                .then(
                                    Commands.argument("objective", StringArgumentType.word())
                                        .then(
                                            Commands.argument("criteria", ObjectiveCriteriaArgument.criteria())
                                                .executes(
                                                    commandContext -> addObjective(
                                                        commandContext.getSource(),
                                                        StringArgumentType.getString(commandContext, "objective"),
                                                        ObjectiveCriteriaArgument.getCriteria(commandContext, "criteria"),
                                                        new TextComponent(StringArgumentType.getString(commandContext, "objective"))
                                                    )
                                                )
                                                .then(
                                                    Commands.argument("displayName", ComponentArgument.textComponent())
                                                        .executes(
                                                            commandContext -> addObjective(
                                                                commandContext.getSource(),
                                                                StringArgumentType.getString(commandContext, "objective"),
                                                                ObjectiveCriteriaArgument.getCriteria(commandContext, "criteria"),
                                                                ComponentArgument.getComponent(commandContext, "displayName")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("modify")
                                .then(
                                    Commands.argument("objective", ObjectiveArgument.objective())
                                        .then(
                                            Commands.literal("displayname")
                                                .then(
                                                    Commands.argument("displayName", ComponentArgument.textComponent())
                                                        .executes(
                                                            commandContext -> setDisplayName(
                                                                commandContext.getSource(),
                                                                ObjectiveArgument.getObjective(commandContext, "objective"),
                                                                ComponentArgument.getComponent(commandContext, "displayName")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(createRenderTypeModify())
                                )
                        )
                        .then(
                            Commands.literal("remove")
                                .then(
                                    Commands.argument("objective", ObjectiveArgument.objective())
                                        .executes(
                                            commandContext -> removeObjective(
                                                commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective")
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("setdisplay")
                                .then(
                                    Commands.argument("slot", ScoreboardSlotArgument.displaySlot())
                                        .executes(
                                            commandContext -> clearDisplaySlot(
                                                commandContext.getSource(), ScoreboardSlotArgument.getDisplaySlot(commandContext, "slot")
                                            )
                                        )
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .executes(
                                                    commandContext -> setDisplaySlot(
                                                        commandContext.getSource(),
                                                        ScoreboardSlotArgument.getDisplaySlot(commandContext, "slot"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    Commands.literal("players")
                        .then(
                            Commands.literal("list")
                                .executes(commandContext -> listTrackedPlayers(commandContext.getSource()))
                                .then(
                                    Commands.argument("target", ScoreHolderArgument.scoreHolder())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .executes(
                                            commandContext -> listTrackedPlayerScores(
                                                commandContext.getSource(), ScoreHolderArgument.getName(commandContext, "target")
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("set")
                                .then(
                                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .then(
                                                    Commands.argument("score", IntegerArgumentType.integer())
                                                        .executes(
                                                            commandContext -> setScore(
                                                                commandContext.getSource(),
                                                                ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                                ObjectiveArgument.getWritableObjective(commandContext, "objective"),
                                                                IntegerArgumentType.getInteger(commandContext, "score")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("get")
                                .then(
                                    Commands.argument("target", ScoreHolderArgument.scoreHolder())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .executes(
                                                    commandContext -> getScore(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getName(commandContext, "target"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("add")
                                .then(
                                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .then(
                                                    Commands.argument("score", IntegerArgumentType.integer(0))
                                                        .executes(
                                                            commandContext -> addScore(
                                                                commandContext.getSource(),
                                                                ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                                ObjectiveArgument.getWritableObjective(commandContext, "objective"),
                                                                IntegerArgumentType.getInteger(commandContext, "score")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("remove")
                                .then(
                                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .then(
                                                    Commands.argument("score", IntegerArgumentType.integer(0))
                                                        .executes(
                                                            commandContext -> removeScore(
                                                                commandContext.getSource(),
                                                                ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                                ObjectiveArgument.getWritableObjective(commandContext, "objective"),
                                                                IntegerArgumentType.getInteger(commandContext, "score")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("reset")
                                .then(
                                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .executes(
                                            commandContext -> resetScores(
                                                commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets")
                                            )
                                        )
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .executes(
                                                    commandContext -> resetScore(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("enable")
                                .then(
                                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .then(
                                            Commands.argument("objective", ObjectiveArgument.objective())
                                                .suggests(
                                                    (commandContext, suggestionsBuilder) -> suggestTriggers(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                        suggestionsBuilder
                                                    )
                                                )
                                                .executes(
                                                    commandContext -> enableTrigger(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("operation")
                                .then(
                                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                        .then(
                                            Commands.argument("targetObjective", ObjectiveArgument.objective())
                                                .then(
                                                    Commands.argument("operation", OperationArgument.operation())
                                                        .then(
                                                            Commands.argument("source", ScoreHolderArgument.scoreHolders())
                                                                .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                                .then(
                                                                    Commands.argument("sourceObjective", ObjectiveArgument.objective())
                                                                        .executes(
                                                                            commandContext -> performOperation(
                                                                                commandContext.getSource(),
                                                                                ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"),
                                                                                ObjectiveArgument.getWritableObjective(commandContext, "targetObjective"),
                                                                                OperationArgument.getOperation(commandContext, "operation"),
                                                                                ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "source"),
                                                                                ObjectiveArgument.getObjective(commandContext, "sourceObjective")
                                                                            )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> createRenderTypeModify() {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("rendertype");

        for (ObjectiveCriteria.RenderType renderType : ObjectiveCriteria.RenderType.values()) {
            literalArgumentBuilder.then(
                Commands.literal(renderType.getId())
                    .executes(
                        commandContext -> setRenderType(commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective"), renderType)
                    )
            );
        }

        return literalArgumentBuilder;
    }

    private static CompletableFuture<Suggestions> suggestTriggers(CommandSourceStack source, Collection<String> targets, SuggestionsBuilder suggestions) {
        List<String> list = Lists.newArrayList();
        Scoreboard scoreboard = source.getServer().getScoreboard();

        for (Objective objective : scoreboard.getObjectives()) {
            if (objective.getCriteria() == ObjectiveCriteria.TRIGGER) {
                boolean bl = false;

                for (String string : targets) {
                    if (!scoreboard.hasPlayerScore(string, objective) || scoreboard.getOrCreatePlayerScore(string, objective).isLocked()) {
                        bl = true;
                        break;
                    }
                }

                if (bl) {
                    list.add(objective.getName());
                }
            }
        }

        return SharedSuggestionProvider.suggest(list, suggestions);
    }

    private static int getScore(CommandSourceStack source, String player, Objective objective) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (!scoreboard.hasPlayerScore(player, objective)) {
            throw ERROR_NO_VALUE.create(objective.getName(), player);
        }

        Score score = scoreboard.getOrCreatePlayerScore(player, objective);
        source.sendSuccess(
            new TranslatableComponent("commands.scoreboard.players.get.success", player, score.getScore(), objective.getFormattedDisplayName()), false
        );
        return score.getScore();
    }

    private static int performOperation(
        CommandSourceStack source,
        Collection<String> targetEntities,
        Objective targetObjectives,
        OperationArgument.Operation operation,
        Collection<String> sourceEntities,
        Objective sourceObjective
    ) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        int i = 0;

        for (String string : targetEntities) {
            Score score = scoreboard.getOrCreatePlayerScore(string, targetObjectives);

            for (String string2 : sourceEntities) {
                Score score2 = scoreboard.getOrCreatePlayerScore(string2, sourceObjective);
                operation.apply(score, score2);
            }

            i += score.getScore();
        }

        if (targetEntities.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.scoreboard.players.operation.success.single", targetObjectives.getFormattedDisplayName(), targetEntities.iterator().next(), i
                ),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.scoreboard.players.operation.success.multiple", targetObjectives.getFormattedDisplayName(), targetEntities.size()
                ),
                true
            );
        }

        return i;
    }

    private static int enableTrigger(CommandSourceStack source, Collection<String> targets, Objective objective) throws CommandSyntaxException {
        if (objective.getCriteria() != ObjectiveCriteria.TRIGGER) {
            throw ERROR_NOT_TRIGGER.create();
        }

        Scoreboard scoreboard = source.getServer().getScoreboard();
        int i = 0;

        for (String string : targets) {
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            if (score.isLocked()) {
                score.setLocked(false);
                i++;
            }
        }

        if (i == 0) {
            throw ERROR_TRIGGER_ALREADY_ENABLED.create();
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.enable.success.single", objective.getFormattedDisplayName(), targets.iterator().next()),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.enable.success.multiple", objective.getFormattedDisplayName(), targets.size()), true
            );
        }

        return i;
    }

    private static int resetScores(CommandSourceStack source, Collection<String> targets) {
        Scoreboard scoreboard = source.getServer().getScoreboard();

        for (String string : targets) {
            scoreboard.resetPlayerScore(string, null);
        }

        if (targets.size() == 1) {
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.players.reset.all.single", targets.iterator().next()), true);
        } else {
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.players.reset.all.multiple", targets.size()), true);
        }

        return targets.size();
    }

    private static int resetScore(CommandSourceStack source, Collection<String> targets, Objective objective) {
        Scoreboard scoreboard = source.getServer().getScoreboard();

        for (String string : targets) {
            scoreboard.resetPlayerScore(string, objective);
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.reset.specific.single", objective.getFormattedDisplayName(), targets.iterator().next()),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.reset.specific.multiple", objective.getFormattedDisplayName(), targets.size()), true
            );
        }

        return targets.size();
    }

    private static int setScore(CommandSourceStack source, Collection<String> targets, Objective objective, int newValue) {
        Scoreboard scoreboard = source.getServer().getScoreboard();

        for (String string : targets) {
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            score.setScore(newValue);
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.scoreboard.players.set.success.single", objective.getFormattedDisplayName(), targets.iterator().next(), newValue
                ),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.set.success.multiple", objective.getFormattedDisplayName(), targets.size(), newValue),
                true
            );
        }

        return newValue * targets.size();
    }

    private static int addScore(CommandSourceStack source, Collection<String> targets, Objective objective, int amount) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        int i = 0;

        for (String string : targets) {
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            score.setScore(score.getScore() + amount);
            i += score.getScore();
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.scoreboard.players.add.success.single", amount, objective.getFormattedDisplayName(), targets.iterator().next(), i
                ),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.add.success.multiple", amount, objective.getFormattedDisplayName(), targets.size()),
                true
            );
        }

        return i;
    }

    private static int removeScore(CommandSourceStack source, Collection<String> targets, Objective objective, int amount) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        int i = 0;

        for (String string : targets) {
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            score.setScore(score.getScore() - amount);
            i += score.getScore();
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.scoreboard.players.remove.success.single", amount, objective.getFormattedDisplayName(), targets.iterator().next(), i
                ),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.remove.success.multiple", amount, objective.getFormattedDisplayName(), targets.size()),
                true
            );
        }

        return i;
    }

    private static int listTrackedPlayers(CommandSourceStack source) {
        Collection<String> collection = source.getServer().getScoreboard().getTrackedPlayers();
        if (collection.isEmpty()) {
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.players.list.empty"), false);
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.players.list.success", collection.size(), ComponentUtils.formatList(collection)), false
            );
        }

        return collection.size();
    }

    private static int listTrackedPlayerScores(CommandSourceStack source, String player) {
        Map<Objective, Score> map = source.getServer().getScoreboard().getPlayerScores(player);
        if (map.isEmpty()) {
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.players.list.entity.empty", player), false);
        } else {
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.players.list.entity.success", player, map.size()), false);

            for (Entry<Objective, Score> entry : map.entrySet()) {
                source.sendSuccess(
                    new TranslatableComponent(
                        "commands.scoreboard.players.list.entity.entry", entry.getKey().getFormattedDisplayName(), entry.getValue().getScore()
                    ),
                    false
                );
            }
        }

        return map.size();
    }

    private static int clearDisplaySlot(CommandSourceStack source, int slotId) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(slotId) == null) {
            throw ERROR_DISPLAY_SLOT_ALREADY_EMPTY.create();
        }

        scoreboard.setDisplayObjective(slotId, null);
        source.sendSuccess(new TranslatableComponent("commands.scoreboard.objectives.display.cleared", Scoreboard.getDisplaySlotNames()[slotId]), true);
        return 0;
    }

    private static int setDisplaySlot(CommandSourceStack source, int slotId, Objective objective) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(slotId) == objective) {
            throw ERROR_DISPLAY_SLOT_ALREADY_SET.create();
        }

        scoreboard.setDisplayObjective(slotId, objective);
        source.sendSuccess(
            new TranslatableComponent("commands.scoreboard.objectives.display.set", Scoreboard.getDisplaySlotNames()[slotId], objective.getDisplayName()), true
        );
        return 0;
    }

    private static int setDisplayName(CommandSourceStack source, Objective objective, Component displayName) {
        if (!objective.getDisplayName().equals(displayName)) {
            objective.setDisplayName(displayName);
            source.sendSuccess(
                new TranslatableComponent("commands.scoreboard.objectives.modify.displayname", objective.getName(), objective.getFormattedDisplayName()), true
            );
        }

        return 0;
    }

    private static int setRenderType(CommandSourceStack source, Objective objective, ObjectiveCriteria.RenderType renderType) {
        if (objective.getRenderType() != renderType) {
            objective.setRenderType(renderType);
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.objectives.modify.rendertype", objective.getFormattedDisplayName()), true);
        }

        return 0;
    }

    private static int removeObjective(CommandSourceStack source, Objective objective) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        scoreboard.removeObjective(objective);
        source.sendSuccess(new TranslatableComponent("commands.scoreboard.objectives.remove.success", objective.getFormattedDisplayName()), true);
        return scoreboard.getObjectives().size();
    }

    private static int addObjective(CommandSourceStack source, String name, ObjectiveCriteria criteria, Component displayName) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getObjective(name) != null) {
            throw ERROR_OBJECTIVE_ALREADY_EXISTS.create();
        }

        if (name.length() > 16) {
            throw ObjectiveArgument.ERROR_OBJECTIVE_NAME_TOO_LONG.create(16);
        }

        scoreboard.addObjective(name, criteria, displayName, criteria.getDefaultRenderType());
        Objective objective = scoreboard.getObjective(name);
        source.sendSuccess(new TranslatableComponent("commands.scoreboard.objectives.add.success", objective.getFormattedDisplayName()), true);
        return scoreboard.getObjectives().size();
    }

    private static int listObjectives(CommandSourceStack source) {
        Collection<Objective> collection = source.getServer().getScoreboard().getObjectives();
        if (collection.isEmpty()) {
            source.sendSuccess(new TranslatableComponent("commands.scoreboard.objectives.list.empty"), false);
        } else {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.scoreboard.objectives.list.success", collection.size(), ComponentUtils.formatList(collection, Objective::getFormattedDisplayName)
                ),
                false
            );
        }

        return collection.size();
    }
}

