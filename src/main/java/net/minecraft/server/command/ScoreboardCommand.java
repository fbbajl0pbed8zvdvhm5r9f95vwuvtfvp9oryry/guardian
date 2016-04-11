package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class ScoreboardCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "scoreboard";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.scoreboard.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (!this.runWildcard(minecraftServer, commandSource, strings)) {
            if (strings.length < 1) {
                throw new IncorrectUsageException("commands.scoreboard.usage");
            }

            if (strings[0].equalsIgnoreCase("objectives")) {
                if (strings.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.objectives.usage");
                }

                if (strings[1].equalsIgnoreCase("list")) {
                    this.listObjectives(commandSource, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("add")) {
                    if (strings.length < 4) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.add.usage");
                    }

                    this.addObjective(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("remove")) {
                    if (strings.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.remove.usage");
                    }

                    this.removeObjective(commandSource, strings[2], minecraftServer);
                } else {
                    if (!strings[1].equalsIgnoreCase("setdisplay")) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.usage");
                    }

                    if (strings.length != 3 && strings.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.setdisplay.usage");
                    }

                    this.setDisplayObjective(commandSource, strings, 2, minecraftServer);
                }
            } else if (strings[0].equalsIgnoreCase("players")) {
                if (strings.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.players.usage");
                }

                if (strings[1].equalsIgnoreCase("list")) {
                    if (strings.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.players.list.usage");
                    }

                    this.listPlayers(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("add")) {
                    if (strings.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.add.usage");
                    }

                    this.setScore(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("remove")) {
                    if (strings.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.remove.usage");
                    }

                    this.setScore(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("set")) {
                    if (strings.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.set.usage");
                    }

                    this.setScore(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("reset")) {
                    if (strings.length != 3 && strings.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.reset.usage");
                    }

                    this.resetScore(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("enable")) {
                    if (strings.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.enable.usage");
                    }

                    this.enableTrigger(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("test")) {
                    if (strings.length != 5 && strings.length != 6) {
                        throw new IncorrectUsageException("commands.scoreboard.players.test.usage");
                    }

                    this.testScore(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("operation")) {
                    if (strings.length != 7) {
                        throw new IncorrectUsageException("commands.scoreboard.players.operation.usage");
                    }

                    this.modifyScore(commandSource, strings, 2, minecraftServer);
                } else {
                    if (!strings[1].equalsIgnoreCase("tag")) {
                        throw new IncorrectUsageException("commands.scoreboard.players.usage");
                    }

                    if (strings.length < 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.tag.usage");
                    }

                    this.runTag(minecraftServer, commandSource, strings, 2);
                }
            } else {
                if (!strings[0].equalsIgnoreCase("teams")) {
                    throw new IncorrectUsageException("commands.scoreboard.usage");
                }

                if (strings.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.usage");
                }

                if (strings[1].equalsIgnoreCase("list")) {
                    if (strings.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.list.usage");
                    }

                    this.listTeams(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("add")) {
                    if (strings.length < 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.add.usage");
                    }

                    this.addTeam(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("remove")) {
                    if (strings.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.remove.usage");
                    }

                    this.removeTeam(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("empty")) {
                    if (strings.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.empty.usage");
                    }

                    this.emptyTeam(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("join")) {
                    if (strings.length < 4 && (strings.length != 3 || !(commandSource instanceof PlayerEntity))) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.join.usage");
                    }

                    this.joinTeam(commandSource, strings, 2, minecraftServer);
                } else if (strings[1].equalsIgnoreCase("leave")) {
                    if (strings.length < 3 && !(commandSource instanceof PlayerEntity)) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.leave.usage");
                    }

                    this.leaveTeam(commandSource, strings, 2, minecraftServer);
                } else {
                    if (!strings[1].equalsIgnoreCase("option")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.usage");
                    }

                    if (strings.length != 4 && strings.length != 5) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                    }

                    this.updateTeam(commandSource, strings, 2, minecraftServer);
                }
            }
        }
    }

    private boolean runWildcard(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        int i = -1;

        for (int j = 0; j < strings.length; j++) {
            if (this.hasTargetSelectorAt(strings, j) && "*".equals(strings[j])) {
                if (i >= 0) {
                    throw new CommandException("commands.scoreboard.noMultiWildcard");
                }

                i = j;
            }
        }

        if (i < 0) {
            return false;
        }

        List<String> list = Lists.newArrayList(this.getScoreboard(minecraftServer).getScoreOwners());
        String string = strings[i];
        List<String> list2 = Lists.newArrayList();

        for (String string2 : list) {
            strings[i] = string2;

            try {
                this.run(minecraftServer, commandSource, strings);
                list2.add(string2);
            } catch (CommandException commandException) {
                TranslatableText translatableText = new TranslatableText(commandException.getMessage(), commandException.getArgs());
                translatableText.getStyle().setColor(Formatting.RED);
                commandSource.sendMessage(translatableText);
            }
        }

        strings[i] = string;
        commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, list2.size());
        if (list2.isEmpty()) {
            throw new IncorrectUsageException("commands.scoreboard.allMatchesFailed");
        } else {
            return true;
        }
    }

    protected Scoreboard getScoreboard(MinecraftServer minecraftServer) {
        return minecraftServer.getWorld(0).getScoreboard();
    }

    protected ScoreboardObjective getObjective(String string, boolean bl, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string);
        if (scoreboardObjective == null) {
            throw new CommandException("commands.scoreboard.objectiveNotFound", string);
        } else if (bl && scoreboardObjective.getCriterion().isReadOnly()) {
            throw new CommandException("commands.scoreboard.objectiveReadOnly", string);
        } else {
            return scoreboardObjective;
        }
    }

    protected Team getTeam(String string, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        Team team = scoreboard.getTeam(string);
        if (team == null) {
            throw new CommandException("commands.scoreboard.teamNotFound", string);
        } else {
            return team;
        }
    }

    protected void addObjective(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        String string = strings[i++];
        String string2 = strings[i++];
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.BY_NAME.get(string2);
        if (scoreboardCriterion == null) {
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.wrongType", string2);
        }

        if (scoreboard.getObjective(string) != null) {
            throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", string);
        }

        if (string.length() > 16) {
            throw new CommandSyntaxException("commands.scoreboard.objectives.add.tooLong", string, 16);
        }

        if (string.isEmpty()) {
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.usage");
        }

        if (strings.length > i) {
            String string3 = parseText(commandSource, strings, i).getString();
            if (string3.length() > 32) {
                throw new CommandSyntaxException("commands.scoreboard.objectives.add.displayTooLong", string3, 32);
            }

            if (!string3.isEmpty()) {
                scoreboard.createObjective(string, scoreboardCriterion).setDisplayName(string3);
            } else {
                scoreboard.createObjective(string, scoreboardCriterion);
            }
        } else {
            scoreboard.createObjective(string, scoreboardCriterion);
        }

        sendSuccess(commandSource, this, "commands.scoreboard.objectives.add.success", string);
    }

    protected void addTeam(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        String string = strings[i++];
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        if (scoreboard.getTeam(string) != null) {
            throw new CommandException("commands.scoreboard.teams.add.alreadyExists", string);
        }

        if (string.length() > 16) {
            throw new CommandSyntaxException("commands.scoreboard.teams.add.tooLong", string, 16);
        }

        if (string.isEmpty()) {
            throw new IncorrectUsageException("commands.scoreboard.teams.add.usage");
        }

        if (strings.length > i) {
            String string2 = parseText(commandSource, strings, i).getString();
            if (string2.length() > 32) {
                throw new CommandSyntaxException("commands.scoreboard.teams.add.displayTooLong", string2, 32);
            }

            if (!string2.isEmpty()) {
                scoreboard.addTeam(string).setDisplayName(string2);
            } else {
                scoreboard.addTeam(string);
            }
        } else {
            scoreboard.addTeam(string);
        }

        sendSuccess(commandSource, this, "commands.scoreboard.teams.add.success", string);
    }

    protected void updateTeam(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Team team = this.getTeam(strings[i++], minecraftServer);
        if (team != null) {
            String string = strings[i++].toLowerCase();
            if (!string.equalsIgnoreCase("color")
                && !string.equalsIgnoreCase("friendlyfire")
                && !string.equalsIgnoreCase("seeFriendlyInvisibles")
                && !string.equalsIgnoreCase("nametagVisibility")
                && !string.equalsIgnoreCase("deathMessageVisibility")
                && !string.equalsIgnoreCase("collisionRule")) {
                throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
            }

            if (strings.length == 4) {
                if (string.equalsIgnoreCase("color")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(Formatting.getNames(true, false)));
                } else if (string.equalsIgnoreCase("friendlyfire") || string.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(Arrays.asList("true", "false")));
                } else if (string.equalsIgnoreCase("nametagVisibility") || string.equalsIgnoreCase("deathMessageVisibility")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(AbstractTeam.Visibility.getKeys()));
                } else if (string.equalsIgnoreCase("collisionRule")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(AbstractTeam.CollisionRule.getKeys()));
                } else {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                }
            } else {
                String string2 = strings[i];
                if (string.equalsIgnoreCase("color")) {
                    Formatting formatting = Formatting.byName(string2);
                    if (formatting == null || formatting.isModifier()) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(Formatting.getNames(true, false)));
                    }

                    team.setColor(formatting);
                    team.setPrefix(formatting.toString());
                    team.setSuffix(Formatting.RESET.toString());
                } else if (string.equalsIgnoreCase("friendlyfire")) {
                    if (!string2.equalsIgnoreCase("true") && !string2.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(Arrays.asList("true", "false")));
                    }

                    team.setAllowFriendlyFire(string2.equalsIgnoreCase("true"));
                } else if (string.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    if (!string2.equalsIgnoreCase("true") && !string2.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(Arrays.asList("true", "false")));
                    }

                    team.setShowFriendlyInvisibles(string2.equalsIgnoreCase("true"));
                } else if (string.equalsIgnoreCase("nametagVisibility")) {
                    AbstractTeam.Visibility visibility = AbstractTeam.Visibility.byKey(string2);
                    if (visibility == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(AbstractTeam.Visibility.getKeys()));
                    }

                    team.setNameTagVisibility(visibility);
                } else if (string.equalsIgnoreCase("deathMessageVisibility")) {
                    AbstractTeam.Visibility visibility2 = AbstractTeam.Visibility.byKey(string2);
                    if (visibility2 == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(AbstractTeam.Visibility.getKeys()));
                    }

                    team.setDeathMessageVisibility(visibility2);
                } else if (string.equalsIgnoreCase("collisionRule")) {
                    AbstractTeam.CollisionRule collisionRule = AbstractTeam.CollisionRule.byKey(string2);
                    if (collisionRule == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", string, listArgs(AbstractTeam.CollisionRule.getKeys()));
                    }

                    team.setCollisionRule(collisionRule);
                }

                sendSuccess(commandSource, this, "commands.scoreboard.teams.option.success", string, team.getName(), string2);
            }
        }
    }

    protected void removeTeam(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        Team team = this.getTeam(strings[i], minecraftServer);
        if (team != null) {
            scoreboard.removeTeam(team);
            sendSuccess(commandSource, this, "commands.scoreboard.teams.remove.success", team.getName());
        }
    }

    protected void listTeams(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        if (strings.length > i) {
            Team team = this.getTeam(strings[i], minecraftServer);
            if (team == null) {
                return;
            }

            Collection<String> collection = team.getMembers();
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, collection.size());
            if (collection.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.list.player.empty", team.getName());
            }

            TranslatableText translatableText = new TranslatableText("commands.scoreboard.teams.list.player.count", collection.size(), team.getName());
            translatableText.getStyle().setColor(Formatting.DARK_GREEN);
            commandSource.sendMessage(translatableText);
            commandSource.sendMessage(new LiteralText(listArgs(collection.toArray())));
        } else {
            Collection<Team> collection2 = scoreboard.getTeams();
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, collection2.size());
            if (collection2.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.list.empty");
            }

            TranslatableText translatableText2 = new TranslatableText("commands.scoreboard.teams.list.count", collection2.size());
            translatableText2.getStyle().setColor(Formatting.DARK_GREEN);
            commandSource.sendMessage(translatableText2);

            for (Team team2 : collection2) {
                commandSource.sendMessage(
                    new TranslatableText("commands.scoreboard.teams.list.entry", team2.getName(), team2.getDisplayName(), team2.getMembers().size())
                );
            }
        }
    }

    protected void joinTeam(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        String string = strings[i++];
        Set<String> set = Sets.newHashSet();
        Set<String> set2 = Sets.newHashSet();
        if (commandSource instanceof PlayerEntity && i == strings.length) {
            String string2 = asPlayer(commandSource).getName();
            if (scoreboard.addMemberToTeam(string2, string)) {
                set.add(string2);
            } else {
                set2.add(string2);
            }
        } else {
            while (i < strings.length) {
                String string3 = strings[i++];
                if (string3.startsWith("@")) {
                    for (Entity entity : parseEntities(minecraftServer, commandSource, string3)) {
                        String string4 = parseEntityName(minecraftServer, commandSource, entity.getUuid().toString());
                        if (scoreboard.addMemberToTeam(string4, string)) {
                            set.add(string4);
                        } else {
                            set2.add(string4);
                        }
                    }
                } else {
                    String string5 = parseEntityName(minecraftServer, commandSource, string3);
                    if (scoreboard.addMemberToTeam(string5, string)) {
                        set.add(string5);
                    } else {
                        set2.add(string5);
                    }
                }
            }
        }

        if (!set.isEmpty()) {
            commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, set.size());
            sendSuccess(commandSource, this, "commands.scoreboard.teams.join.success", set.size(), string, listArgs(set.toArray(new String[set.size()])));
        }

        if (!set2.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.join.failure", set2.size(), string, listArgs(set2.toArray(new String[set2.size()])));
        }
    }

    protected void leaveTeam(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        Set<String> set = Sets.newHashSet();
        Set<String> set2 = Sets.newHashSet();
        if (commandSource instanceof PlayerEntity && i == strings.length) {
            String string = asPlayer(commandSource).getName();
            if (scoreboard.removeMemberFromTeam(string)) {
                set.add(string);
            } else {
                set2.add(string);
            }
        } else {
            while (i < strings.length) {
                String string2 = strings[i++];
                if (string2.startsWith("@")) {
                    for (Entity entity : parseEntities(minecraftServer, commandSource, string2)) {
                        String string3 = parseEntityName(minecraftServer, commandSource, entity.getUuid().toString());
                        if (scoreboard.removeMemberFromTeam(string3)) {
                            set.add(string3);
                        } else {
                            set2.add(string3);
                        }
                    }
                } else {
                    String string4 = parseEntityName(minecraftServer, commandSource, string2);
                    if (scoreboard.removeMemberFromTeam(string4)) {
                        set.add(string4);
                    } else {
                        set2.add(string4);
                    }
                }
            }
        }

        if (!set.isEmpty()) {
            commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, set.size());
            sendSuccess(commandSource, this, "commands.scoreboard.teams.leave.success", set.size(), listArgs(set.toArray(new String[set.size()])));
        }

        if (!set2.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.leave.failure", set2.size(), listArgs(set2.toArray(new String[set2.size()])));
        }
    }

    protected void emptyTeam(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        Team team = this.getTeam(strings[i], minecraftServer);
        if (team != null) {
            Collection<String> collection = Lists.newArrayList(team.getMembers());
            commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, collection.size());
            if (collection.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", team.getName());
            }

            for (String string : collection) {
                scoreboard.removeMemberFromTeam(string, team);
            }

            sendSuccess(commandSource, this, "commands.scoreboard.teams.empty.success", collection.size(), team.getName());
        }
    }

    protected void removeObjective(CommandSource commandSource, String string, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        ScoreboardObjective scoreboardObjective = this.getObjective(string, false, minecraftServer);
        scoreboard.removeObjective(scoreboardObjective);
        sendSuccess(commandSource, this, "commands.scoreboard.objectives.remove.success", string);
    }

    protected void listObjectives(CommandSource commandSource, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        Collection<ScoreboardObjective> collection = scoreboard.getObjectives();
        if (collection.isEmpty()) {
            throw new CommandException("commands.scoreboard.objectives.list.empty");
        }

        TranslatableText translatableText = new TranslatableText("commands.scoreboard.objectives.list.count", collection.size());
        translatableText.getStyle().setColor(Formatting.DARK_GREEN);
        commandSource.sendMessage(translatableText);

        for (ScoreboardObjective scoreboardObjective : collection) {
            commandSource.sendMessage(
                new TranslatableText(
                    "commands.scoreboard.objectives.list.entry",
                    scoreboardObjective.getName(),
                    scoreboardObjective.getDisplayName(),
                    scoreboardObjective.getCriterion().getName()
                )
            );
        }
    }

    protected void setDisplayObjective(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        String string = strings[i++];
        int j = Scoreboard.getDisplaySlot(string);
        ScoreboardObjective scoreboardObjective = null;
        if (strings.length == 4) {
            scoreboardObjective = this.getObjective(strings[i], false, minecraftServer);
        }

        if (j < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", string);
        }

        scoreboard.setDisplayObjective(j, scoreboardObjective);
        if (scoreboardObjective != null) {
            sendSuccess(
                commandSource, this, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getDisplayLocation(j), scoreboardObjective.getName()
            );
        } else {
            sendSuccess(commandSource, this, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getDisplayLocation(j));
        }
    }

    protected void listPlayers(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        if (strings.length > i) {
            String string = parseEntityName(minecraftServer, commandSource, strings[i]);
            Map<ScoreboardObjective, ScoreboardScore> map = scoreboard.getScores(string);
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, map.size());
            if (map.isEmpty()) {
                throw new CommandException("commands.scoreboard.players.list.player.empty", string);
            }

            TranslatableText translatableText = new TranslatableText("commands.scoreboard.players.list.player.count", map.size(), string);
            translatableText.getStyle().setColor(Formatting.DARK_GREEN);
            commandSource.sendMessage(translatableText);

            for (ScoreboardScore scoreboardScore : map.values()) {
                commandSource.sendMessage(
                    new TranslatableText(
                        "commands.scoreboard.players.list.player.entry",
                        scoreboardScore.get(),
                        scoreboardScore.getObjective().getDisplayName(),
                        scoreboardScore.getObjective().getName()
                    )
                );
            }
        } else {
            Collection<String> collection = scoreboard.getScoreOwners();
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, collection.size());
            if (collection.isEmpty()) {
                throw new CommandException("commands.scoreboard.players.list.empty");
            }

            TranslatableText translatableText2 = new TranslatableText("commands.scoreboard.players.list.count", collection.size());
            translatableText2.getStyle().setColor(Formatting.DARK_GREEN);
            commandSource.sendMessage(translatableText2);
            commandSource.sendMessage(new LiteralText(listArgs(collection.toArray())));
        }
    }

    protected void setScore(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        String string = strings[i - 1];
        int j = i;
        String string2 = parseEntityName(minecraftServer, commandSource, strings[i++]);
        if (string2.length() > 40) {
            throw new CommandSyntaxException("commands.scoreboard.players.name.tooLong", string2, 40);
        }

        ScoreboardObjective scoreboardObjective = this.getObjective(strings[i++], true, minecraftServer);
        int k = string.equalsIgnoreCase("set") ? parseInt(strings[i++]) : parseInt(strings[i++], 0);
        if (strings.length > i) {
            Entity entity = parseEntity(minecraftServer, commandSource, strings[j]);

            try {
                NbtCompound nbtCompound = SnbtParser.parse(parseString(strings, i));
                NbtCompound nbtCompound2 = getEntityNbt(entity);
                if (!NbtUtils.matches(nbtCompound, nbtCompound2, true)) {
                    throw new CommandException("commands.scoreboard.players.set.tagMismatch", string2);
                }
            } catch (NbtException nbtException) {
                throw new CommandException("commands.scoreboard.players.set.tagError", nbtException.getMessage());
            }
        }

        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        ScoreboardScore scoreboardScore = scoreboard.getScore(string2, scoreboardObjective);
        if (string.equalsIgnoreCase("set")) {
            scoreboardScore.set(k);
        } else if (string.equalsIgnoreCase("add")) {
            scoreboardScore.increase(k);
        } else {
            scoreboardScore.decrease(k);
        }

        sendSuccess(commandSource, this, "commands.scoreboard.players.set.success", scoreboardObjective.getName(), string2, scoreboardScore.get());
    }

    protected void resetScore(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        String string = parseEntityName(minecraftServer, commandSource, strings[i++]);
        if (strings.length > i) {
            ScoreboardObjective scoreboardObjective = this.getObjective(strings[i++], false, minecraftServer);
            scoreboard.removeScore(string, scoreboardObjective);
            sendSuccess(commandSource, this, "commands.scoreboard.players.resetscore.success", scoreboardObjective.getName(), string);
        } else {
            scoreboard.removeScore(string, null);
            sendSuccess(commandSource, this, "commands.scoreboard.players.reset.success", string);
        }
    }

    protected void enableTrigger(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        String string = parsePlayerName(minecraftServer, commandSource, strings[i++]);
        if (string.length() > 40) {
            throw new CommandSyntaxException("commands.scoreboard.players.name.tooLong", string, 40);
        }

        ScoreboardObjective scoreboardObjective = this.getObjective(strings[i], false, minecraftServer);
        if (scoreboardObjective.getCriterion() != ScoreboardCriterion.TRIGGER) {
            throw new CommandException("commands.scoreboard.players.enable.noTrigger", scoreboardObjective.getName());
        }

        ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
        scoreboardScore.setLocked(false);
        sendSuccess(commandSource, this, "commands.scoreboard.players.enable.success", scoreboardObjective.getName(), string);
    }

    protected void testScore(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        String string = parseEntityName(minecraftServer, commandSource, strings[i++]);
        if (string.length() > 40) {
            throw new CommandSyntaxException("commands.scoreboard.players.name.tooLong", string, 40);
        }

        ScoreboardObjective scoreboardObjective = this.getObjective(strings[i++], false, minecraftServer);
        if (!scoreboard.hasScore(string, scoreboardObjective)) {
            throw new CommandException("commands.scoreboard.players.test.notFound", scoreboardObjective.getName(), string);
        }

        int j = strings[i].equals("*") ? Integer.MIN_VALUE : parseInt(strings[i]);
        int k = ++i < strings.length && !strings[i].equals("*") ? parseInt(strings[i], j) : Integer.MAX_VALUE;
        ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
        if (scoreboardScore.get() >= j && scoreboardScore.get() <= k) {
            sendSuccess(commandSource, this, "commands.scoreboard.players.test.success", scoreboardScore.get(), j, k);
        } else {
            throw new CommandException("commands.scoreboard.players.test.failed", scoreboardScore.get(), j, k);
        }
    }

    protected void modifyScore(CommandSource commandSource, String[] strings, int i, MinecraftServer minecraftServer) throws CommandException {
        Scoreboard scoreboard = this.getScoreboard(minecraftServer);
        String string = parseEntityName(minecraftServer, commandSource, strings[i++]);
        ScoreboardObjective scoreboardObjective = this.getObjective(strings[i++], true, minecraftServer);
        String string2 = strings[i++];
        String string3 = parseEntityName(minecraftServer, commandSource, strings[i++]);
        ScoreboardObjective scoreboardObjective2 = this.getObjective(strings[i], false, minecraftServer);
        if (string.length() > 40) {
            throw new CommandSyntaxException("commands.scoreboard.players.name.tooLong", string, 40);
        }

        if (string3.length() > 40) {
            throw new CommandSyntaxException("commands.scoreboard.players.name.tooLong", string3, 40);
        }

        ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
        if (!scoreboard.hasScore(string3, scoreboardObjective2)) {
            throw new CommandException("commands.scoreboard.players.operation.notFound", scoreboardObjective2.getName(), string3);
        }

        ScoreboardScore scoreboardScore2 = scoreboard.getScore(string3, scoreboardObjective2);
        if (string2.equals("+=")) {
            scoreboardScore.set(scoreboardScore.get() + scoreboardScore2.get());
        } else if (string2.equals("-=")) {
            scoreboardScore.set(scoreboardScore.get() - scoreboardScore2.get());
        } else if (string2.equals("*=")) {
            scoreboardScore.set(scoreboardScore.get() * scoreboardScore2.get());
        } else if (string2.equals("/=")) {
            if (scoreboardScore2.get() != 0) {
                scoreboardScore.set(scoreboardScore.get() / scoreboardScore2.get());
            }
        } else if (string2.equals("%=")) {
            if (scoreboardScore2.get() != 0) {
                scoreboardScore.set(scoreboardScore.get() % scoreboardScore2.get());
            }
        } else if (string2.equals("=")) {
            scoreboardScore.set(scoreboardScore2.get());
        } else if (string2.equals("<")) {
            scoreboardScore.set(Math.min(scoreboardScore.get(), scoreboardScore2.get()));
        } else if (string2.equals(">")) {
            scoreboardScore.set(Math.max(scoreboardScore.get(), scoreboardScore2.get()));
        } else {
            if (!string2.equals("><")) {
                throw new CommandException("commands.scoreboard.players.operation.invalidOperation", string2);
            }

            int j = scoreboardScore.get();
            scoreboardScore.set(scoreboardScore2.get());
            scoreboardScore2.set(j);
        }

        sendSuccess(commandSource, this, "commands.scoreboard.players.operation.success");
    }

    protected void runTag(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, int i) throws CommandException {
        String string = parseEntityName(minecraftServer, commandSource, strings[i]);
        Entity entity = parseEntity(minecraftServer, commandSource, strings[i++]);
        String string2 = strings[i++];
        Set<String> set = entity.getCommandTags();
        if ("list".equals(string2)) {
            if (!set.isEmpty()) {
                TranslatableText translatableText = new TranslatableText("commands.scoreboard.players.tag.list", string);
                translatableText.getStyle().setColor(Formatting.DARK_GREEN);
                commandSource.sendMessage(translatableText);
                commandSource.sendMessage(new LiteralText(listArgs(set.toArray())));
            }

            commandSource.addResult(CommandResults.Type.QUERY_RESULT, set.size());
        } else {
            if (strings.length < 5) {
                throw new IncorrectUsageException("commands.scoreboard.players.tag.usage");
            }

            String string3 = strings[i++];
            if (strings.length > i) {
                try {
                    NbtCompound nbtCompound = SnbtParser.parse(parseString(strings, i));
                    NbtCompound nbtCompound2 = getEntityNbt(entity);
                    if (!NbtUtils.matches(nbtCompound, nbtCompound2, true)) {
                        throw new CommandException("commands.scoreboard.players.tag.tagMismatch", string);
                    }
                } catch (NbtException nbtException) {
                    throw new CommandException("commands.scoreboard.players.tag.tagError", nbtException.getMessage());
                }
            }

            if ("add".equals(string2)) {
                if (!entity.addCommandTag(string3)) {
                    throw new CommandException("commands.scoreboard.players.tag.tooMany", 1024);
                }

                sendSuccess(commandSource, this, "commands.scoreboard.players.tag.success.add", string3);
            } else {
                if (!"remove".equals(string2)) {
                    throw new IncorrectUsageException("commands.scoreboard.players.tag.usage");
                }

                if (!entity.removeScoreboardTag(string3)) {
                    throw new CommandException("commands.scoreboard.players.tag.notFound", string3);
                }

                sendSuccess(commandSource, this, "commands.scoreboard.players.tag.success.remove", string3);
            }
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "objectives", "players", "teams");
        }

        if (strings[0].equalsIgnoreCase("objectives")) {
            if (strings.length == 2) {
                return suggestMatching(strings, "list", "add", "remove", "setdisplay");
            }

            if (strings[1].equalsIgnoreCase("add")) {
                if (strings.length == 4) {
                    Set<String> set = ScoreboardCriterion.BY_NAME.keySet();
                    return suggestMatching(strings, set);
                }
            } else if (strings[1].equalsIgnoreCase("remove")) {
                if (strings.length == 3) {
                    return suggestMatching(strings, this.getObjectives(false, minecraftServer));
                }
            } else if (strings[1].equalsIgnoreCase("setdisplay")) {
                if (strings.length == 3) {
                    return suggestMatching(strings, Scoreboard.getDisplayLocations());
                }

                if (strings.length == 4) {
                    return suggestMatching(strings, this.getObjectives(false, minecraftServer));
                }
            }
        } else if (strings[0].equalsIgnoreCase("players")) {
            if (strings.length == 2) {
                return suggestMatching(strings, "set", "add", "remove", "reset", "list", "enable", "test", "operation", "tag");
            }

            if (!strings[1].equalsIgnoreCase("set")
                && !strings[1].equalsIgnoreCase("add")
                && !strings[1].equalsIgnoreCase("remove")
                && !strings[1].equalsIgnoreCase("reset")) {
                if (strings[1].equalsIgnoreCase("enable")) {
                    if (strings.length == 3) {
                        return suggestMatching(strings, minecraftServer.getPlayerNames());
                    }

                    if (strings.length == 4) {
                        return suggestMatching(strings, this.getTriggers(minecraftServer));
                    }
                } else if (!strings[1].equalsIgnoreCase("list") && !strings[1].equalsIgnoreCase("test")) {
                    if (strings[1].equalsIgnoreCase("operation")) {
                        if (strings.length == 3) {
                            return suggestMatching(strings, this.getScoreboard(minecraftServer).getScoreOwners());
                        }

                        if (strings.length == 4) {
                            return suggestMatching(strings, this.getObjectives(true, minecraftServer));
                        }

                        if (strings.length == 5) {
                            return suggestMatching(strings, "+=", "-=", "*=", "/=", "%=", "=", "<", ">", "><");
                        }

                        if (strings.length == 6) {
                            return suggestMatching(strings, minecraftServer.getPlayerNames());
                        }

                        if (strings.length == 7) {
                            return suggestMatching(strings, this.getObjectives(false, minecraftServer));
                        }
                    } else if (strings[1].equalsIgnoreCase("tag")) {
                        if (strings.length == 3) {
                            return suggestMatching(strings, this.getScoreboard(minecraftServer).getScoreOwners());
                        }

                        if (strings.length == 4) {
                            return suggestMatching(strings, "add", "remove", "list");
                        }
                    }
                } else {
                    if (strings.length == 3) {
                        return suggestMatching(strings, this.getScoreboard(minecraftServer).getScoreOwners());
                    }

                    if (strings.length == 4 && strings[1].equalsIgnoreCase("test")) {
                        return suggestMatching(strings, this.getObjectives(false, minecraftServer));
                    }
                }
            } else {
                if (strings.length == 3) {
                    return suggestMatching(strings, minecraftServer.getPlayerNames());
                }

                if (strings.length == 4) {
                    return suggestMatching(strings, this.getObjectives(true, minecraftServer));
                }
            }
        } else if (strings[0].equalsIgnoreCase("teams")) {
            if (strings.length == 2) {
                return suggestMatching(strings, "add", "remove", "join", "leave", "empty", "list", "option");
            }

            if (strings[1].equalsIgnoreCase("join")) {
                if (strings.length == 3) {
                    return suggestMatching(strings, this.getScoreboard(minecraftServer).getTeamNames());
                }

                if (strings.length >= 4) {
                    return suggestMatching(strings, minecraftServer.getPlayerNames());
                }
            } else {
                if (strings[1].equalsIgnoreCase("leave")) {
                    return suggestMatching(strings, minecraftServer.getPlayerNames());
                }

                if (!strings[1].equalsIgnoreCase("empty") && !strings[1].equalsIgnoreCase("list") && !strings[1].equalsIgnoreCase("remove")) {
                    if (strings[1].equalsIgnoreCase("option")) {
                        if (strings.length == 3) {
                            return suggestMatching(strings, this.getScoreboard(minecraftServer).getTeamNames());
                        }

                        if (strings.length == 4) {
                            return suggestMatching(
                                strings, "color", "friendlyfire", "seeFriendlyInvisibles", "nametagVisibility", "deathMessageVisibility", "collisionRule"
                            );
                        }

                        if (strings.length == 5) {
                            if (strings[3].equalsIgnoreCase("color")) {
                                return suggestMatching(strings, Formatting.getNames(true, false));
                            }

                            if (strings[3].equalsIgnoreCase("nametagVisibility") || strings[3].equalsIgnoreCase("deathMessageVisibility")) {
                                return suggestMatching(strings, AbstractTeam.Visibility.getKeys());
                            }

                            if (strings[3].equalsIgnoreCase("collisionRule")) {
                                return suggestMatching(strings, AbstractTeam.CollisionRule.getKeys());
                            }

                            if (strings[3].equalsIgnoreCase("friendlyfire") || strings[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                                return suggestMatching(strings, "true", "false");
                            }
                        }
                    }
                } else if (strings.length == 3) {
                    return suggestMatching(strings, this.getScoreboard(minecraftServer).getTeamNames());
                }
            }
        }

        return Collections.emptyList();
    }

    protected List<String> getObjectives(boolean bl, MinecraftServer minecraftServer) {
        Collection<ScoreboardObjective> collection = this.getScoreboard(minecraftServer).getObjectives();
        List<String> list = Lists.newArrayList();

        for (ScoreboardObjective scoreboardObjective : collection) {
            if (!bl || !scoreboardObjective.getCriterion().isReadOnly()) {
                list.add(scoreboardObjective.getName());
            }
        }

        return list;
    }

    protected List<String> getTriggers(MinecraftServer minecraftServer) {
        Collection<ScoreboardObjective> collection = this.getScoreboard(minecraftServer).getObjectives();
        List<String> list = Lists.newArrayList();

        for (ScoreboardObjective scoreboardObjective : collection) {
            if (scoreboardObjective.getCriterion() == ScoreboardCriterion.TRIGGER) {
                list.add(scoreboardObjective.getName());
            }
        }

        return list;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        if (!strings[0].equalsIgnoreCase("players")) {
            return strings[0].equalsIgnoreCase("teams") ? i == 2 : false;
        } else {
            return strings.length > 1 && strings[1].equalsIgnoreCase("operation") ? i == 2 || i == 5 : i == 2;
        }
    }
}

