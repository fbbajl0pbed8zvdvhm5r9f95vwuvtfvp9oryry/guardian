package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class ScoreboardCommand {
    private static final SimpleCommandExceptionType ERROR_OBJECTIVE_ALREADY_EXISTS = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.objectives.add.duplicate"));
    private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_EMPTY = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.objectives.display.alreadyEmpty"));
    private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_SET = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.objectives.display.alreadySet"));
    private static final SimpleCommandExceptionType ERROR_TRIGGER_ALREADY_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.players.enable.failed"));
    private static final SimpleCommandExceptionType ERROR_NOT_TRIGGER = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.players.enable.invalid"));
    private static final Dynamic2CommandExceptionType ERROR_NO_VALUE = new Dynamic2CommandExceptionType((object, object2) -> {
        return Component.translatableEscape("commands.scoreboard.players.get.null", object, object2);
    });

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("scoreboard").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("objectives").then(Commands.literal("list").executes((commandContext) -> {
            return listObjectives((CommandSourceStack)commandContext.getSource());
        }))).then(Commands.literal("add").then(Commands.argument("objective", StringArgumentType.word()).then(((RequiredArgumentBuilder)Commands.argument("criteria", ObjectiveCriteriaArgument.criteria()).executes((commandContext) -> {
            return addObjective((CommandSourceStack)commandContext.getSource(), StringArgumentType.getString(commandContext, "objective"), ObjectiveCriteriaArgument.getCriteria(commandContext, "criteria"), Component.literal(StringArgumentType.getString(commandContext, "objective")));
        })).then(Commands.argument("displayName", ComponentArgument.textComponent()).executes((commandContext) -> {
            return addObjective((CommandSourceStack)commandContext.getSource(), StringArgumentType.getString(commandContext, "objective"), ObjectiveCriteriaArgument.getCriteria(commandContext, "criteria"), ComponentArgument.getComponent(commandContext, "displayName"));
        })))))).then(Commands.literal("modify").then(((RequiredArgumentBuilder)Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.literal("displayname").then(Commands.argument("displayName", ComponentArgument.textComponent()).executes((commandContext) -> {
            return setDisplayName((CommandSourceStack)commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective"), ComponentArgument.getComponent(commandContext, "displayName"));
        })))).then(createRenderTypeModify())))).then(Commands.literal("remove").then(Commands.argument("objective", ObjectiveArgument.objective()).executes((commandContext) -> {
            return removeObjective((CommandSourceStack)commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective"));
        })))).then(Commands.literal("setdisplay").then(((RequiredArgumentBuilder)Commands.argument("slot", ScoreboardSlotArgument.displaySlot()).executes((commandContext) -> {
            return clearDisplaySlot((CommandSourceStack)commandContext.getSource(), ScoreboardSlotArgument.getDisplaySlot(commandContext, "slot"));
        })).then(Commands.argument("objective", ObjectiveArgument.objective()).executes((commandContext) -> {
            return setDisplaySlot((CommandSourceStack)commandContext.getSource(), ScoreboardSlotArgument.getDisplaySlot(commandContext, "slot"), ObjectiveArgument.getObjective(commandContext, "objective"));
        })))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("players").then(((LiteralArgumentBuilder)Commands.literal("list").executes((commandContext) -> {
            return listTrackedPlayers((CommandSourceStack)commandContext.getSource());
        })).then(Commands.argument("target", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes((commandContext) -> {
            return listTrackedPlayerScores((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getName(commandContext, "target"));
        })))).then(Commands.literal("set").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument("score", IntegerArgumentType.integer()).executes((commandContext) -> {
            return setScore((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), ObjectiveArgument.getWritableObjective(commandContext, "objective"), IntegerArgumentType.getInteger(commandContext, "score"));
        })))))).then(Commands.literal("get").then(Commands.argument("target", ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).executes((commandContext) -> {
            return getScore((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getName(commandContext, "target"), ObjectiveArgument.getObjective(commandContext, "objective"));
        }))))).then(Commands.literal("add").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument("score", IntegerArgumentType.integer(0)).executes((commandContext) -> {
            return addScore((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), ObjectiveArgument.getWritableObjective(commandContext, "objective"), IntegerArgumentType.getInteger(commandContext, "score"));
        })))))).then(Commands.literal("remove").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument("score", IntegerArgumentType.integer(0)).executes((commandContext) -> {
            return removeScore((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), ObjectiveArgument.getWritableObjective(commandContext, "objective"), IntegerArgumentType.getInteger(commandContext, "score"));
        })))))).then(Commands.literal("reset").then(((RequiredArgumentBuilder)Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes((commandContext) -> {
            return resetScores((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"));
        })).then(Commands.argument("objective", ObjectiveArgument.objective()).executes((commandContext) -> {
            return resetScore((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), ObjectiveArgument.getObjective(commandContext, "objective"));
        }))))).then(Commands.literal("enable").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).suggests((commandContext, suggestionsBuilder) -> {
            return suggestTriggers((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), suggestionsBuilder);
        }).executes((commandContext) -> {
            return enableTrigger((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), ObjectiveArgument.getObjective(commandContext, "objective"));
        }))))).then(Commands.literal("operation").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("targetObjective", ObjectiveArgument.objective()).then(Commands.argument("operation", OperationArgument.operation()).then(Commands.argument("source", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("sourceObjective", ObjectiveArgument.objective()).executes((commandContext) -> {
            return performOperation((CommandSourceStack)commandContext.getSource(), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "targets"), ObjectiveArgument.getWritableObjective(commandContext, "targetObjective"), OperationArgument.getOperation(commandContext, "operation"), ScoreHolderArgument.getNamesWithDefaultWildcard(commandContext, "source"), ObjectiveArgument.getObjective(commandContext, "sourceObjective"));
        })))))))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> createRenderTypeModify() {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("rendertype");
        ObjectiveCriteria.RenderType[] var1 = ObjectiveCriteria.RenderType.values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            ObjectiveCriteria.RenderType renderType = var1[var3];
            literalArgumentBuilder.then(Commands.literal(renderType.getId()).executes((commandContext) -> {
                return setRenderType((CommandSourceStack)commandContext.getSource(), ObjectiveArgument.getObjective(commandContext, "objective"), renderType);
            }));
        }

        return literalArgumentBuilder;
    }

    private static CompletableFuture<Suggestions> suggestTriggers(CommandSourceStack commandSourceStack, Collection<String> collection, SuggestionsBuilder suggestionsBuilder) {
        List<String> list = Lists.newArrayList();
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        Iterator var5 = scoreboard.getObjectives().iterator();

        while(true) {
            Objective objective;
            do {
                if (!var5.hasNext()) {
                    return SharedSuggestionProvider.suggest((Iterable)list, suggestionsBuilder);
                }

                objective = (Objective)var5.next();
            } while(objective.getCriteria() != ObjectiveCriteria.TRIGGER);

            boolean bl = false;
            Iterator var8 = collection.iterator();

            label32: {
                String string;
                do {
                    if (!var8.hasNext()) {
                        break label32;
                    }

                    string = (String)var8.next();
                } while(scoreboard.hasPlayerScore(string, objective) && !scoreboard.getOrCreatePlayerScore(string, objective).isLocked());

                bl = true;
            }

            if (bl) {
                list.add(objective.getName());
            }
        }
    }

    private static int getScore(CommandSourceStack commandSourceStack, String string, Objective objective) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (!scoreboard.hasPlayerScore(string, objective)) {
            throw ERROR_NO_VALUE.create(objective.getName(), string);
        } else {
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.get.success", string, score.getScore(), objective.getFormattedDisplayName());
            }, false);
            return score.getScore();
        }
    }

    private static int performOperation(CommandSourceStack commandSourceStack, Collection<String> collection, Objective objective, OperationArgument.Operation operation, Collection<String> collection2, Objective objective2) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int i = 0;

        Score score;
        for(Iterator var8 = collection.iterator(); var8.hasNext(); i += score.getScore()) {
            String string = (String)var8.next();
            score = scoreboard.getOrCreatePlayerScore(string, objective);
            Iterator var11 = collection2.iterator();

            while(var11.hasNext()) {
                String string2 = (String)var11.next();
                Score score2 = scoreboard.getOrCreatePlayerScore(string2, objective2);
                operation.apply(score, score2);
            }
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.operation.success.single", objective.getFormattedDisplayName(), collection.iterator().next(), i);
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.operation.success.multiple", objective.getFormattedDisplayName(), collection.size());
            }, true);
        }

        return i;
    }

    private static int enableTrigger(CommandSourceStack commandSourceStack, Collection<String> collection, Objective objective) throws CommandSyntaxException {
        if (objective.getCriteria() != ObjectiveCriteria.TRIGGER) {
            throw ERROR_NOT_TRIGGER.create();
        } else {
            Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
            int i = 0;
            Iterator var5 = collection.iterator();

            while(var5.hasNext()) {
                String string = (String)var5.next();
                Score score = scoreboard.getOrCreatePlayerScore(string, objective);
                if (score.isLocked()) {
                    score.setLocked(false);
                    ++i;
                }
            }

            if (i == 0) {
                throw ERROR_TRIGGER_ALREADY_ENABLED.create();
            } else {
                if (collection.size() == 1) {
                    commandSourceStack.sendSuccess(() -> {
                        return Component.translatable("commands.scoreboard.players.enable.success.single", objective.getFormattedDisplayName(), collection.iterator().next());
                    }, true);
                } else {
                    commandSourceStack.sendSuccess(() -> {
                        return Component.translatable("commands.scoreboard.players.enable.success.multiple", objective.getFormattedDisplayName(), collection.size());
                    }, true);
                }

                return i;
            }
        }
    }

    private static int resetScores(CommandSourceStack commandSourceStack, Collection<String> collection) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            String string = (String)var3.next();
            scoreboard.resetPlayerScore(string, (Objective)null);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.reset.all.single", collection.iterator().next());
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.reset.all.multiple", collection.size());
            }, true);
        }

        return collection.size();
    }

    private static int resetScore(CommandSourceStack commandSourceStack, Collection<String> collection, Objective objective) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            String string = (String)var4.next();
            scoreboard.resetPlayerScore(string, objective);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.reset.specific.single", objective.getFormattedDisplayName(), collection.iterator().next());
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.reset.specific.multiple", objective.getFormattedDisplayName(), collection.size());
            }, true);
        }

        return collection.size();
    }

    private static int setScore(CommandSourceStack commandSourceStack, Collection<String> collection, Objective objective, int i) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        Iterator var5 = collection.iterator();

        while(var5.hasNext()) {
            String string = (String)var5.next();
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            score.setScore(i);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.set.success.single", objective.getFormattedDisplayName(), collection.iterator().next(), i);
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.set.success.multiple", objective.getFormattedDisplayName(), collection.size(), i);
            }, true);
        }

        return i * collection.size();
    }

    private static int addScore(CommandSourceStack commandSourceStack, Collection<String> collection, Objective objective, int i) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int j = 0;

        Score score;
        for(Iterator var6 = collection.iterator(); var6.hasNext(); j += score.getScore()) {
            String string = (String)var6.next();
            score = scoreboard.getOrCreatePlayerScore(string, objective);
            score.setScore(score.getScore() + i);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.add.success.single", i, objective.getFormattedDisplayName(), collection.iterator().next(), j);
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.add.success.multiple", i, objective.getFormattedDisplayName(), collection.size());
            }, true);
        }

        return j;
    }

    private static int removeScore(CommandSourceStack commandSourceStack, Collection<String> collection, Objective objective, int i) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        int j = 0;

        Score score;
        for(Iterator var6 = collection.iterator(); var6.hasNext(); j += score.getScore()) {
            String string = (String)var6.next();
            score = scoreboard.getOrCreatePlayerScore(string, objective);
            score.setScore(score.getScore() - i);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.remove.success.single", i, objective.getFormattedDisplayName(), collection.iterator().next(), j);
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.remove.success.multiple", i, objective.getFormattedDisplayName(), collection.size());
            }, true);
        }

        return j;
    }

    private static int listTrackedPlayers(CommandSourceStack commandSourceStack) {
        Collection<String> collection = commandSourceStack.getServer().getScoreboard().getTrackedPlayers();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.empty");
            }, false);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.success", collection.size(), ComponentUtils.formatList(collection));
            }, false);
        }

        return collection.size();
    }

    private static int listTrackedPlayerScores(CommandSourceStack commandSourceStack, String string) {
        Map<Objective, Score> map = commandSourceStack.getServer().getScoreboard().getPlayerScores(string);
        if (map.isEmpty()) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.entity.empty", string);
            }, false);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.entity.success", string, map.size());
            }, false);
            Iterator var3 = map.entrySet().iterator();

            while(var3.hasNext()) {
                Map.Entry<Objective, Score> entry = (Map.Entry)var3.next();
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.scoreboard.players.list.entity.entry", ((Objective)entry.getKey()).getFormattedDisplayName(), ((Score)entry.getValue()).getScore());
                }, false);
            }
        }

        return map.size();
    }

    private static int clearDisplaySlot(CommandSourceStack commandSourceStack, DisplaySlot displaySlot) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(displaySlot) == null) {
            throw ERROR_DISPLAY_SLOT_ALREADY_EMPTY.create();
        } else {
            scoreboard.setDisplayObjective(displaySlot, (Objective)null);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.display.cleared", displaySlot.getSerializedName());
            }, true);
            return 0;
        }
    }

    private static int setDisplaySlot(CommandSourceStack commandSourceStack, DisplaySlot displaySlot, Objective objective) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(displaySlot) == objective) {
            throw ERROR_DISPLAY_SLOT_ALREADY_SET.create();
        } else {
            scoreboard.setDisplayObjective(displaySlot, objective);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.display.set", displaySlot.getSerializedName(), objective.getDisplayName());
            }, true);
            return 0;
        }
    }

    private static int setDisplayName(CommandSourceStack commandSourceStack, Objective objective, Component component) {
        if (!objective.getDisplayName().equals(component)) {
            objective.setDisplayName(component);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.modify.displayname", objective.getName(), objective.getFormattedDisplayName());
            }, true);
        }

        return 0;
    }

    private static int setRenderType(CommandSourceStack commandSourceStack, Objective objective, ObjectiveCriteria.RenderType renderType) {
        if (objective.getRenderType() != renderType) {
            objective.setRenderType(renderType);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.modify.rendertype", objective.getFormattedDisplayName());
            }, true);
        }

        return 0;
    }

    private static int removeObjective(CommandSourceStack commandSourceStack, Objective objective) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        scoreboard.removeObjective(objective);
        commandSourceStack.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.objectives.remove.success", objective.getFormattedDisplayName());
        }, true);
        return scoreboard.getObjectives().size();
    }

    private static int addObjective(CommandSourceStack commandSourceStack, String string, ObjectiveCriteria objectiveCriteria, Component component) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getObjective(string) != null) {
            throw ERROR_OBJECTIVE_ALREADY_EXISTS.create();
        } else {
            scoreboard.addObjective(string, objectiveCriteria, component, objectiveCriteria.getDefaultRenderType());
            Objective objective = scoreboard.getObjective(string);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.add.success", objective.getFormattedDisplayName());
            }, true);
            return scoreboard.getObjectives().size();
        }
    }

    private static int listObjectives(CommandSourceStack commandSourceStack) {
        Collection<Objective> collection = commandSourceStack.getServer().getScoreboard().getObjectives();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.list.empty");
            }, false);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.list.success", collection.size(), ComponentUtils.formatList(collection, Objective::getFormattedDisplayName));
            }, false);
        }

        return collection.size();
    }
}

