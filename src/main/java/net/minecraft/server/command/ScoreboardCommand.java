package net.minecraft.server.command;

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
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.ObjectiveArgument;
import net.minecraft.command.argument.OperationArgument;
import net.minecraft.command.argument.ScoreHolderArgument;
import net.minecraft.command.argument.ScoreboardCriterionArgument;
import net.minecraft.command.argument.ScoreboardDisplaySlotArgument;
import net.minecraft.command.argument.TextArgument;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class ScoreboardCommand {
    private static final SimpleCommandExceptionType OBJECTIVE_ALREADY_EXISTS_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.scoreboard.objectives.add.duplicate")
    );
    private static final SimpleCommandExceptionType DISPLAY_SLOT_ALREADY_EMPTY_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.scoreboard.objectives.display.alreadyEmpty")
    );
    private static final SimpleCommandExceptionType DISPLAY_SLOT_ALREADY_SET_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.scoreboard.objectives.display.alreadySet")
    );
    private static final SimpleCommandExceptionType TRIGGER_ALREADY_ENABLED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.scoreboard.players.enable.failed")
    );
    private static final SimpleCommandExceptionType INVALID_TRIGGER_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.scoreboard.players.enable.invalid")
    );
    private static final Dynamic2CommandExceptionType NO_SUCH_SCORE_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.scoreboard.players.get.null", object, object2)
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("scoreboard")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("objectives")
                        .then(CommandManager.literal("list").executes(commandContext -> listObjectives(commandContext.getSource())))
                        .then(
                            CommandManager.literal("add")
                                .then(
                                    CommandManager.argument("objective", StringArgumentType.word())
                                        .then(
                                            CommandManager.argument("criteria", ScoreboardCriterionArgument.criterion())
                                                .executes(
                                                    commandContext -> addObjective(
                                                        commandContext.getSource(),
                                                        StringArgumentType.getString(commandContext, "objective"),
                                                        ScoreboardCriterionArgument.getCriterion(commandContext, "criteria"),
                                                        new LiteralText(StringArgumentType.getString(commandContext, "objective"))
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("displayName", TextArgument.text())
                                                        .executes(
                                                            commandContext -> addObjective(
                                                                commandContext.getSource(),
                                                                StringArgumentType.getString(commandContext, "objective"),
                                                                ScoreboardCriterionArgument.getCriterion(commandContext, "criteria"),
                                                                TextArgument.getText(commandContext, "displayName")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("modify")
                                .then(
                                    CommandManager.argument("objective", ObjectiveArgument.objective())
                                        .then(
                                            CommandManager.literal("displayname")
                                                .then(
                                                    CommandManager.argument("displayName", TextArgument.text())
                                                        .executes(
                                                            commandContext -> setDisplayName(
                                                                commandContext.getSource(),
                                                                ObjectiveArgument.getObjective(commandContext, "objective"),
                                                                TextArgument.getText(commandContext, "displayName")
                                                            )
                                                        )
                                                )
                                        )
                                        .then(renderType())
                                )
                        )
                        .then(
                            CommandManager.literal("remove")
                                .then(
                                    CommandManager.argument("objective", ObjectiveArgument.objective())
                                        .executes(
                                            commandContext -> removeObjective(
                                                commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("setdisplay")
                                .then(
                                    CommandManager.argument("slot", ScoreboardDisplaySlotArgument.displaySlot())
                                        .executes(
                                            commandContext -> clearDisplay(
                                                commandContext.getSource(), ScoreboardDisplaySlotArgument.getDisplaySlot(commandContext, "slot")
                                            )
                                        )
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .executes(
                                                    commandContext -> setDisplay(
                                                        commandContext.getSource(),
                                                        ScoreboardDisplaySlotArgument.getDisplaySlot(commandContext, "slot"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("players")
                        .then(
                            CommandManager.literal("list")
                                .executes(commandContext -> listPlayers(commandContext.getSource()))
                                .then(
                                    CommandManager.argument("target", ScoreHolderArgument.scoreHolder())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .executes(
                                            commandContext -> listPlayerScores(
                                                commandContext.getSource(), ScoreHolderArgument.getName(commandContext, "target")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("set")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .then(
                                                    CommandManager.argument("score", IntegerArgumentType.integer())
                                                        .executes(
                                                            commandContext -> set(
                                                                commandContext.getSource(),
                                                                ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                                ObjectiveArgument.getWritableObjective(commandContext, "objective"),
                                                                IntegerArgumentType.getInteger(commandContext, "score")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("get")
                                .then(
                                    CommandManager.argument("target", ScoreHolderArgument.scoreHolder())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .executes(
                                                    commandContext -> query(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getName(commandContext, "target"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("add")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .then(
                                                    CommandManager.argument("score", IntegerArgumentType.integer(0))
                                                        .executes(
                                                            commandContext -> add(
                                                                commandContext.getSource(),
                                                                ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                                ObjectiveArgument.getWritableObjective(commandContext, "objective"),
                                                                IntegerArgumentType.getInteger(commandContext, "score")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("remove")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .then(
                                                    CommandManager.argument("score", IntegerArgumentType.integer(0))
                                                        .executes(
                                                            commandContext -> remove(
                                                                commandContext.getSource(),
                                                                ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                                ObjectiveArgument.getWritableObjective(commandContext, "objective"),
                                                                IntegerArgumentType.getInteger(commandContext, "score")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("reset")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .executes(
                                            commandContext -> resetAll(
                                                commandContext.getSource(), ScoreHolderArgument.getNamesOrDefault(commandContext, "targets")
                                            )
                                        )
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .executes(
                                                    commandContext -> reset(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("enable")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .suggests(
                                                    (commandContext, suggestionsBuilder) -> suggestTriggers(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                        suggestionsBuilder
                                                    )
                                                )
                                                .executes(
                                                    commandContext -> enableTrigger(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective")
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("operation")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .then(
                                            CommandManager.argument("targetObjective", ObjectiveArgument.objective())
                                                .then(
                                                    CommandManager.argument("operation", OperationArgument.operation())
                                                        .then(
                                                            CommandManager.argument("source", ScoreHolderArgument.scoreHolders())
                                                                .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                                                .then(
                                                                    CommandManager.argument("sourceObjective", ObjectiveArgument.objective())
                                                                        .executes(
                                                                            commandContext -> operation(
                                                                                commandContext.getSource(),
                                                                                ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                                                                ObjectiveArgument.getWritableObjective(commandContext, "targetObjective"),
                                                                                OperationArgument.getOperation(commandContext, "operation"),
                                                                                ScoreHolderArgument.getNamesOrDefault(commandContext, "source"),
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

    private static LiteralArgumentBuilder<CommandSourceStack> renderType() {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("rendertype");

        for (ScoreboardCriterion.RenderType renderType : ScoreboardCriterion.RenderType.values()) {
            literalArgumentBuilder.then(
                CommandManager.literal(renderType.getKey())
                    .executes(
                        commandContext -> setRenderType(commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective"), renderType)
                    )
            );
        }

        return literalArgumentBuilder;
    }

    private static CompletableFuture<Suggestions> suggestTriggers(
        CommandSourceStack commandSourceStack, Collection<String> collection, SuggestionsBuilder suggestionsBuilder
    ) {
        List<String> list = Lists.newArrayList();
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();

        for (ScoreboardObjective scoreboardObjective : scoreboard.getObjectives()) {
            if (scoreboardObjective.getCriterion() == ScoreboardCriterion.TRIGGER) {
                boolean bl = false;

                for (String string : collection) {
                    if (!scoreboard.hasScore(string, scoreboardObjective) || scoreboard.getScore(string, scoreboardObjective).isLocked()) {
                        bl = true;
                        break;
                    }
                }

                if (bl) {
                    list.add(scoreboardObjective.getName());
                }
            }
        }

        return SuggestionProvider.suggestMatching(list, suggestionsBuilder);
    }

    private static int query(CommandSourceStack commandSourceStack, String string, ScoreboardObjective scoreboardObjective) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (!scoreboard.hasScore(string, scoreboardObjective)) {
            throw NO_SUCH_SCORE_EXCEPTION.create(scoreboardObjective.getName(), string);
        }

        ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.scoreboard.players.get.success", string, scoreboardScore.get(), scoreboardObjective.generateBracketedDisplayName()),
            false
        );
        return scoreboardScore.get();
    }

    private static int operation(
        CommandSourceStack commandSourceStack,
        Collection<String> collection,
        ScoreboardObjective scoreboardObjective,
        OperationArgument.Operation operation,
        Collection<String> collection2,
        ScoreboardObjective scoreboardObjective2
    ) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int i = 0;

        for (String string : collection) {
            ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);

            for (String string2 : collection2) {
                ScoreboardScore scoreboardScore2 = scoreboard.getScore(string2, scoreboardObjective2);
                operation.apply(scoreboardScore, scoreboardScore2);
            }

            i += scoreboardScore.get();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.operation.success.single", scoreboardObjective.generateBracketedDisplayName(), collection.iterator().next(), i
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.operation.success.multiple", scoreboardObjective.generateBracketedDisplayName(), collection.size()
                ),
                true
            );
        }

        return i;
    }

    private static int enableTrigger(CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective) throws CommandSyntaxException {
        if (scoreboardObjective.getCriterion() != ScoreboardCriterion.TRIGGER) {
            throw INVALID_TRIGGER_EXCEPTION.create();
        }

        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int i = 0;

        for (String string : collection) {
            ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
            if (scoreboardScore.isLocked()) {
                scoreboardScore.setLocked(false);
                i++;
            }
        }

        if (i == 0) {
            throw TRIGGER_ALREADY_ENABLED_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.enable.success.single", scoreboardObjective.generateBracketedDisplayName(), collection.iterator().next()
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.enable.success.multiple", scoreboardObjective.generateBracketedDisplayName(), collection.size()
                ),
                true
            );
        }

        return i;
    }

    private static int resetAll(CommandSourceStack commandSourceStack, Collection<String> collection) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();

        for (String string : collection) {
            scoreboard.removeScore(string, null);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.players.reset.all.single", collection.iterator().next()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.players.reset.all.multiple", collection.size()), true);
        }

        return collection.size();
    }

    private static int reset(CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();

        for (String string : collection) {
            scoreboard.removeScore(string, scoreboardObjective);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.reset.specific.single", scoreboardObjective.generateBracketedDisplayName(), collection.iterator().next()
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.reset.specific.multiple", scoreboardObjective.generateBracketedDisplayName(), collection.size()
                ),
                true
            );
        }

        return collection.size();
    }

    private static int set(CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective, int i) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();

        for (String string : collection) {
            ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
            scoreboardScore.set(i);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.set.success.single", scoreboardObjective.generateBracketedDisplayName(), collection.iterator().next(), i
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.set.success.multiple", scoreboardObjective.generateBracketedDisplayName(), collection.size(), i
                ),
                true
            );
        }

        return i * collection.size();
    }

    private static int add(CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective, int i) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int j = 0;

        for (String string : collection) {
            ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
            scoreboardScore.set(scoreboardScore.get() + i);
            j += scoreboardScore.get();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.add.success.single", i, scoreboardObjective.generateBracketedDisplayName(), collection.iterator().next(), j
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.add.success.multiple", i, scoreboardObjective.generateBracketedDisplayName(), collection.size()
                ),
                true
            );
        }

        return j;
    }

    private static int remove(CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective, int i) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int j = 0;

        for (String string : collection) {
            ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
            scoreboardScore.set(scoreboardScore.get() - i);
            j += scoreboardScore.get();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.remove.success.single", i, scoreboardObjective.generateBracketedDisplayName(), collection.iterator().next(), j
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.players.remove.success.multiple", i, scoreboardObjective.generateBracketedDisplayName(), collection.size()
                ),
                true
            );
        }

        return j;
    }

    private static int listPlayers(CommandSourceStack commandSourceStack) {
        Collection<String> collection = commandSourceStack.getServer().getScoreboard().getScoreOwners();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.players.list.empty"), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.scoreboard.players.list.success", collection.size(), TextUtils.formatList(collection)), false
            );
        }

        return collection.size();
    }

    private static int listPlayerScores(CommandSourceStack commandSourceStack, String string) {
        Map<ScoreboardObjective, ScoreboardScore> map = commandSourceStack.getServer().getScoreboard().getScores(string);
        if (map.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.players.list.entity.empty", string), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.players.list.entity.success", string, map.size()), false);

            for (Entry<ScoreboardObjective, ScoreboardScore> entry : map.entrySet()) {
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.scoreboard.players.list.entity.entry", entry.getKey().generateBracketedDisplayName(), entry.getValue().get()),
                    false
                );
            }
        }

        return map.size();
    }

    private static int clearDisplay(CommandSourceStack commandSourceStack, int i) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(i) == null) {
            throw DISPLAY_SLOT_ALREADY_EMPTY_EXCEPTION.create();
        }

        scoreboard.setDisplayObjective(i, null);
        commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.objectives.display.cleared", Scoreboard.getDisplayLocations()[i]), true);
        return 0;
    }

    private static int setDisplay(CommandSourceStack commandSourceStack, int i, ScoreboardObjective scoreboardObjective) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(i) == scoreboardObjective) {
            throw DISPLAY_SLOT_ALREADY_SET_EXCEPTION.create();
        }

        scoreboard.setDisplayObjective(i, scoreboardObjective);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.scoreboard.objectives.display.set", Scoreboard.getDisplayLocations()[i], scoreboardObjective.getDisplayName()), true
        );
        return 0;
    }

    private static int setDisplayName(CommandSourceStack commandSourceStack, ScoreboardObjective scoreboardObjective, Text text) {
        if (!scoreboardObjective.getDisplayName().equals(text)) {
            scoreboardObjective.setDisplayName(text);
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.objectives.modify.displayname", scoreboardObjective.getName(), scoreboardObjective.generateBracketedDisplayName()
                ),
                true
            );
        }

        return 0;
    }

    private static int setRenderType(CommandSourceStack commandSourceStack, ScoreboardObjective scoreboardObjective, ScoreboardCriterion.RenderType renderType) {
        if (scoreboardObjective.getRenderType() != renderType) {
            scoreboardObjective.setRenderType(renderType);
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.scoreboard.objectives.modify.rendertype", scoreboardObjective.generateBracketedDisplayName()), true
            );
        }

        return 0;
    }

    private static int removeObjective(CommandSourceStack commandSourceStack, ScoreboardObjective scoreboardObjective) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        scoreboard.removeObjective(scoreboardObjective);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.scoreboard.objectives.remove.success", scoreboardObjective.generateBracketedDisplayName()), true
        );
        return scoreboard.getObjectives().size();
    }

    private static int addObjective(CommandSourceStack commandSourceStack, String string, ScoreboardCriterion scoreboardCriterion, Text text) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getObjective(string) != null) {
            throw OBJECTIVE_ALREADY_EXISTS_EXCEPTION.create();
        }

        if (string.length() > 16) {
            throw ObjectiveArgument.NAME_TOO_LONG_EXCEPTION.create(16);
        }

        scoreboard.createObjective(string, scoreboardCriterion, text, scoreboardCriterion.getRenderType());
        ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.scoreboard.objectives.add.success", scoreboardObjective.generateBracketedDisplayName()), true
        );
        return scoreboard.getObjectives().size();
    }

    private static int listObjectives(CommandSourceStack commandSourceStack) {
        Collection<ScoreboardObjective> collection = commandSourceStack.getServer().getScoreboard().getObjectives();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.scoreboard.objectives.list.empty"), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.scoreboard.objectives.list.success",
                    collection.size(),
                    TextUtils.join(collection, ScoreboardObjective::generateBracketedDisplayName)
                ),
                false
            );
        }

        return collection.size();
    }
}

