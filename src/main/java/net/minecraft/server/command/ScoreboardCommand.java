package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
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
    public String getUsage(CommandSource var1) {
        return "commands.scoreboard.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (!this.runWildcard(var1, var2)) {
            if (var2.length < 1) {
                throw new IncorrectUsageException("commands.scoreboard.usage");
            }

            if (var2[0].equalsIgnoreCase("objectives")) {
                if (var2.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.objectives.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    this.listObjectives(var1);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 4) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.add.usage");
                    }

                    this.addObjective(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.remove.usage");
                    }

                    this.removeObjective(var1, var2[2]);
                } else {
                    if (!var2[1].equalsIgnoreCase("setdisplay")) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.usage");
                    }

                    if (var2.length != 3 && var2.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.setdisplay.usage");
                    }

                    this.setDisplayObjective(var1, var2, 2);
                }
            } else if (var2[0].equalsIgnoreCase("players")) {
                if (var2.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.players.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    if (var2.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.players.list.usage");
                    }

                    this.listPlayers(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.add.usage");
                    }

                    this.setScore(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.remove.usage");
                    }

                    this.setScore(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("set")) {
                    if (var2.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.set.usage");
                    }

                    this.setScore(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("reset")) {
                    if (var2.length != 3 && var2.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.reset.usage");
                    }

                    this.resetScore(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("enable")) {
                    if (var2.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.enable.usage");
                    }

                    this.enableTrigger(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("test")) {
                    if (var2.length != 5 && var2.length != 6) {
                        throw new IncorrectUsageException("commands.scoreboard.players.test.usage");
                    }

                    this.testScore(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("operation")) {
                        throw new IncorrectUsageException("commands.scoreboard.players.usage");
                    }

                    if (var2.length != 7) {
                        throw new IncorrectUsageException("commands.scoreboard.players.operation.usage");
                    }

                    this.modifyScore(var1, var2, 2);
                }
            } else {
                if (!var2[0].equalsIgnoreCase("teams")) {
                    throw new IncorrectUsageException("commands.scoreboard.usage");
                }

                if (var2.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    if (var2.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.list.usage");
                    }

                    this.listTeams(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.add.usage");
                    }

                    this.addTeam(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.remove.usage");
                    }

                    this.removeTeam(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("empty")) {
                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.empty.usage");
                    }

                    this.emptyTeam(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("join")) {
                    if (var2.length < 4 && (var2.length != 3 || !(var1 instanceof PlayerEntity))) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.join.usage");
                    }

                    this.joinTeam(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("leave")) {
                    if (var2.length < 3 && !(var1 instanceof PlayerEntity)) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.leave.usage");
                    }

                    this.leaveTeam(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("option")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.usage");
                    }

                    if (var2.length != 4 && var2.length != 5) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                    }

                    this.updateTeam(var1, var2, 2);
                }
            }
        }
    }

    private boolean runWildcard(CommandSource var1, String[] var2) {
        int var3 = -1;

        for (int var4 = 0; var4 < var2.length; var4++) {
            if (this.hasTargetSelectorAt(var2, var4) && "*".equals(var2[var4])) {
                if (var3 >= 0) {
                    throw new CommandException("commands.scoreboard.noMultiWildcard");
                }

                var3 = var4;
            }
        }

        if (var3 < 0) {
            return false;
        }

        ArrayList var12 = Lists.newArrayList(this.getScoreboard().getScoreOwners());
        String var5 = var2[var3];
        ArrayList var6 = Lists.newArrayList();

        for (String var8 : var12) {
            var2[var3] = var8;

            try {
                this.run(var1, var2);
                var6.add(var8);
            } catch (CommandException var11) {
                TranslatableText var10 = new TranslatableText(var11.getMessage(), var11.getArgs());
                var10.getStyle().setColor(Formatting.RED);
                var1.sendMessage(var10);
            }
        }

        var2[var3] = var5;
        var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, var6.size());
        if (var6.size() == 0) {
            throw new IncorrectUsageException("commands.scoreboard.allMatchesFailed");
        } else {
            return true;
        }
    }

    protected Scoreboard getScoreboard() {
        return MinecraftServer.getInstance().getWorld(0).getScoreboard();
    }

    protected ScoreboardObjective getObjective(String var1, boolean var2) {
        Scoreboard var3 = this.getScoreboard();
        ScoreboardObjective var4 = var3.getObjective(var1);
        if (var4 == null) {
            throw new CommandException("commands.scoreboard.objectiveNotFound", var1);
        } else if (var2 && var4.getCriterion().isReadOnly()) {
            throw new CommandException("commands.scoreboard.objectiveReadOnly", var1);
        } else {
            return var4;
        }
    }

    protected Team getTeam(String var1) {
        Scoreboard var2 = this.getScoreboard();
        Team var3 = var2.getTeam(var1);
        if (var3 == null) {
            throw new CommandException("commands.scoreboard.teamNotFound", var1);
        } else {
            return var3;
        }
    }

    protected void addObjective(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3++];
        String var5 = var2[var3++];
        Scoreboard var6 = this.getScoreboard();
        ScoreboardCriterion var7 = (ScoreboardCriterion)ScoreboardCriterion.BY_NAME.get(var5);
        if (var7 == null) {
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.wrongType", var5);
        }

        if (var6.getObjective(var4) != null) {
            throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new CommandSyntaxException("commands.scoreboard.objectives.add.tooLong", var4, 16);
        }

        if (var4.length() == 0) {
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.usage");
        }

        if (var2.length > var3) {
            String var8 = parseText(var1, var2, var3).getString();
            if (var8.length() > 32) {
                throw new CommandSyntaxException("commands.scoreboard.objectives.add.displayTooLong", var8, 32);
            }

            if (var8.length() > 0) {
                var6.createObjective(var4, var7).setDisplayName(var8);
            } else {
                var6.createObjective(var4, var7);
            }
        } else {
            var6.createObjective(var4, var7);
        }

        sendSuccess(var1, this, "commands.scoreboard.objectives.add.success", var4);
    }

    protected void addTeam(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3++];
        Scoreboard var5 = this.getScoreboard();
        if (var5.getTeam(var4) != null) {
            throw new CommandException("commands.scoreboard.teams.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new CommandSyntaxException("commands.scoreboard.teams.add.tooLong", var4, 16);
        }

        if (var4.length() == 0) {
            throw new IncorrectUsageException("commands.scoreboard.teams.add.usage");
        }

        if (var2.length > var3) {
            String var6 = parseText(var1, var2, var3).getString();
            if (var6.length() > 32) {
                throw new CommandSyntaxException("commands.scoreboard.teams.add.displayTooLong", var6, 32);
            }

            if (var6.length() > 0) {
                var5.addTeam(var4).setDisplayName(var6);
            } else {
                var5.addTeam(var4);
            }
        } else {
            var5.addTeam(var4);
        }

        sendSuccess(var1, this, "commands.scoreboard.teams.add.success", var4);
    }

    protected void updateTeam(CommandSource var1, String[] var2, int var3) {
        Team var4 = this.getTeam(var2[var3++]);
        if (var4 != null) {
            String var5 = var2[var3++].toLowerCase();
            if (!var5.equalsIgnoreCase("color")
                && !var5.equalsIgnoreCase("friendlyfire")
                && !var5.equalsIgnoreCase("seeFriendlyInvisibles")
                && !var5.equalsIgnoreCase("nametagVisibility")
                && !var5.equalsIgnoreCase("deathMessageVisibility")) {
                throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
            }

            if (var2.length == 4) {
                if (var5.equalsIgnoreCase("color")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(Formatting.getNames(true, false)));
                } else if (var5.equalsIgnoreCase("friendlyfire") || var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(Arrays.asList("true", "false")));
                } else if (!var5.equalsIgnoreCase("nametagVisibility") && !var5.equalsIgnoreCase("deathMessageVisibility")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                } else {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(AbstractTeam__Visibility.getKeys()));
                }
            } else {
                String var6 = var2[var3];
                if (var5.equalsIgnoreCase("color")) {
                    Formatting var7 = Formatting.byName(var6);
                    if (var7 == null || var7.isModifier()) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(Formatting.getNames(true, false)));
                    }

                    var4.setColor(var7);
                    var4.setPrefix(var7.toString());
                    var4.setSuffix(Formatting.RESET.toString());
                } else if (var5.equalsIgnoreCase("friendlyfire")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(Arrays.asList("true", "false")));
                    }

                    var4.setAllowFriendlyFire(var6.equalsIgnoreCase("true"));
                } else if (var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(Arrays.asList("true", "false")));
                    }

                    var4.setShowFriendlyInvisibles(var6.equalsIgnoreCase("true"));
                } else if (var5.equalsIgnoreCase("nametagVisibility")) {
                    AbstractTeam__Visibility var10 = AbstractTeam__Visibility.byKey(var6);
                    if (var10 == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(AbstractTeam__Visibility.getKeys()));
                    }

                    var4.setNameTagVisibility(var10);
                } else if (var5.equalsIgnoreCase("deathMessageVisibility")) {
                    AbstractTeam__Visibility var11 = AbstractTeam__Visibility.byKey(var6);
                    if (var11 == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, listArgs(AbstractTeam__Visibility.getKeys()));
                    }

                    var4.setDeathMessageVisibility(var11);
                }

                sendSuccess(var1, this, "commands.scoreboard.teams.option.success", var5, var4.getName(), var6);
            }
        }
    }

    protected void removeTeam(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        Team var5 = this.getTeam(var2[var3]);
        if (var5 != null) {
            var4.removeTeam(var5);
            sendSuccess(var1, this, "commands.scoreboard.teams.remove.success", var5.getName());
        }
    }

    protected void listTeams(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        if (var2.length > var3) {
            Team var5 = this.getTeam(var2[var3]);
            if (var5 == null) {
                return;
            }

            Collection var6 = var5.getMembers();
            var1.addResult(CommandResults__Type.QUERY_RESULT, var6.size());
            if (var6.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.player.empty", var5.getName());
            }

            TranslatableText var7 = new TranslatableText("commands.scoreboard.teams.list.player.count", var6.size(), var5.getName());
            var7.getStyle().setColor(Formatting.DARK_GREEN);
            var1.sendMessage(var7);
            var1.sendMessage(new LiteralText(listArgs(var6.toArray())));
        } else {
            Collection var9 = var4.getTeams();
            var1.addResult(CommandResults__Type.QUERY_RESULT, var9.size());
            if (var9.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.empty");
            }

            TranslatableText var10 = new TranslatableText("commands.scoreboard.teams.list.count", var9.size());
            var10.getStyle().setColor(Formatting.DARK_GREEN);
            var1.sendMessage(var10);

            for (Team var8 : var9) {
                var1.sendMessage(new TranslatableText("commands.scoreboard.teams.list.entry", var8.getName(), var8.getDisplayName(), var8.getMembers().size()));
            }
        }
    }

    protected void joinTeam(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = var2[var3++];
        HashSet var6 = Sets.newHashSet();
        HashSet var7 = Sets.newHashSet();
        if (var1 instanceof PlayerEntity && var3 == var2.length) {
            String var14 = asPlayer(var1).getName();
            if (var4.addMemberToTeam(var14, var5)) {
                var6.add(var14);
            } else {
                var7.add(var14);
            }
        } else {
            while (var3 < var2.length) {
                String var8 = var2[var3++];
                if (var8.startsWith("@")) {
                    for (Entity var11 : parseEntities(var1, var8)) {
                        String var12 = parseEntityName(var1, var11.getUuid().toString());
                        if (var4.addMemberToTeam(var12, var5)) {
                            var6.add(var12);
                        } else {
                            var7.add(var12);
                        }
                    }
                } else {
                    String var9 = parseEntityName(var1, var8);
                    if (var4.addMemberToTeam(var9, var5)) {
                        var6.add(var9);
                    } else {
                        var7.add(var9);
                    }
                }
            }
        }

        if (!var6.isEmpty()) {
            var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, var6.size());
            sendSuccess(var1, this, "commands.scoreboard.teams.join.success", var6.size(), var5, listArgs(var6.toArray(new String[var6.size()])));
        }

        if (!var7.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.join.failure", var7.size(), var5, listArgs(var7.toArray(new String[var7.size()])));
        }
    }

    protected void leaveTeam(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        HashSet var5 = Sets.newHashSet();
        HashSet var6 = Sets.newHashSet();
        if (var1 instanceof PlayerEntity && var3 == var2.length) {
            String var12 = asPlayer(var1).getName();
            if (var4.removeMemberFromTeam(var12)) {
                var5.add(var12);
            } else {
                var6.add(var12);
            }
        } else {
            while (var3 < var2.length) {
                String var7 = var2[var3++];
                if (var7.startsWith("@")) {
                    for (Entity var10 : parseEntities(var1, var7)) {
                        String var11 = parseEntityName(var1, var10.getUuid().toString());
                        if (var4.removeMemberFromTeam(var11)) {
                            var5.add(var11);
                        } else {
                            var6.add(var11);
                        }
                    }
                } else {
                    String var8 = parseEntityName(var1, var7);
                    if (var4.removeMemberFromTeam(var8)) {
                        var5.add(var8);
                    } else {
                        var6.add(var8);
                    }
                }
            }
        }

        if (!var5.isEmpty()) {
            var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, var5.size());
            sendSuccess(var1, this, "commands.scoreboard.teams.leave.success", var5.size(), listArgs(var5.toArray(new String[var5.size()])));
        }

        if (!var6.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.leave.failure", var6.size(), listArgs(var6.toArray(new String[var6.size()])));
        }
    }

    protected void emptyTeam(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        Team var5 = this.getTeam(var2[var3]);
        if (var5 != null) {
            ArrayList var6 = Lists.newArrayList(var5.getMembers());
            var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, var6.size());
            if (var6.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", var5.getName());
            }

            for (String var8 : var6) {
                var4.removeMemberFromTeam(var8, var5);
            }

            sendSuccess(var1, this, "commands.scoreboard.teams.empty.success", var6.size(), var5.getName());
        }
    }

    protected void removeObjective(CommandSource var1, String var2) {
        Scoreboard var3 = this.getScoreboard();
        ScoreboardObjective var4 = this.getObjective(var2, false);
        var3.removeObjective(var4);
        sendSuccess(var1, this, "commands.scoreboard.objectives.remove.success", var2);
    }

    protected void listObjectives(CommandSource var1) {
        Scoreboard var2 = this.getScoreboard();
        Collection var3 = var2.getObjectives();
        if (var3.size() <= 0) {
            throw new CommandException("commands.scoreboard.objectives.list.empty");
        }

        TranslatableText var4 = new TranslatableText("commands.scoreboard.objectives.list.count", var3.size());
        var4.getStyle().setColor(Formatting.DARK_GREEN);
        var1.sendMessage(var4);

        for (ScoreboardObjective var6 : var3) {
            var1.sendMessage(
                new TranslatableText("commands.scoreboard.objectives.list.entry", var6.getName(), var6.getDisplayName(), var6.getCriterion().getName())
            );
        }
    }

    protected void setDisplayObjective(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = var2[var3++];
        int var6 = Scoreboard.getDisplaySlot(var5);
        ScoreboardObjective var7 = null;
        if (var2.length == 4) {
            var7 = this.getObjective(var2[var3], false);
        }

        if (var6 < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", var5);
        }

        var4.setDisplayObjective(var6, var7);
        if (var7 != null) {
            sendSuccess(var1, this, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getDisplayLocation(var6), var7.getName());
        } else {
            sendSuccess(var1, this, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getDisplayLocation(var6));
        }
    }

    protected void listPlayers(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        if (var2.length > var3) {
            String var5 = parseEntityName(var1, var2[var3]);
            Map var6 = var4.getScores(var5);
            var1.addResult(CommandResults__Type.QUERY_RESULT, var6.size());
            if (var6.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.player.empty", var5);
            }

            TranslatableText var7 = new TranslatableText("commands.scoreboard.players.list.player.count", var6.size(), var5);
            var7.getStyle().setColor(Formatting.DARK_GREEN);
            var1.sendMessage(var7);

            for (ScoreboardScore var9 : var6.values()) {
                var1.sendMessage(
                    new TranslatableText(
                        "commands.scoreboard.players.list.player.entry", var9.get(), var9.getObjective().getDisplayName(), var9.getObjective().getName()
                    )
                );
            }
        } else {
            Collection var10 = var4.getScoreOwners();
            var1.addResult(CommandResults__Type.QUERY_RESULT, var10.size());
            if (var10.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.empty");
            }

            TranslatableText var11 = new TranslatableText("commands.scoreboard.players.list.count", var10.size());
            var11.getStyle().setColor(Formatting.DARK_GREEN);
            var1.sendMessage(var11);
            var1.sendMessage(new LiteralText(listArgs(var10.toArray())));
        }
    }

    protected void setScore(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3 - 1];
        int var5 = var3;
        String var6 = parseEntityName(var1, var2[var3++]);
        ScoreboardObjective var7 = this.getObjective(var2[var3++], true);
        int var8 = var4.equalsIgnoreCase("set") ? parseInt(var2[var3++]) : parseInt(var2[var3++], 0);
        if (var2.length > var3) {
            Entity var9 = parseEntity(var1, var2[var5]);

            try {
                NbtCompound var10 = SnbtParser.parse(parseString(var2, var3));
                NbtCompound var11 = new NbtCompound();
                var9.writeNbtWithoutId(var11);
                if (!NbtUtils.matches(var10, var11, true)) {
                    throw new CommandException("commands.scoreboard.players.set.tagMismatch", var6);
                }
            } catch (NbtException var12) {
                throw new CommandException("commands.scoreboard.players.set.tagError", var12.getMessage());
            }
        }

        Scoreboard var16 = this.getScoreboard();
        ScoreboardScore var17 = var16.getScore(var6, var7);
        if (var4.equalsIgnoreCase("set")) {
            var17.set(var8);
        } else if (var4.equalsIgnoreCase("add")) {
            var17.increase(var8);
        } else {
            var17.decrease(var8);
        }

        sendSuccess(var1, this, "commands.scoreboard.players.set.success", var7.getName(), var6, var17.get());
    }

    protected void resetScore(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = parseEntityName(var1, var2[var3++]);
        if (var2.length > var3) {
            ScoreboardObjective var6 = this.getObjective(var2[var3++], false);
            var4.removeScore(var5, var6);
            sendSuccess(var1, this, "commands.scoreboard.players.resetscore.success", var6.getName(), var5);
        } else {
            var4.removeScore(var5, null);
            sendSuccess(var1, this, "commands.scoreboard.players.reset.success", var5);
        }
    }

    protected void enableTrigger(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = parsePlayerName(var1, var2[var3++]);
        ScoreboardObjective var6 = this.getObjective(var2[var3], false);
        if (var6.getCriterion() != ScoreboardCriterion.TRIGGER) {
            throw new CommandException("commands.scoreboard.players.enable.noTrigger", var6.getName());
        }

        ScoreboardScore var7 = var4.getScore(var5, var6);
        var7.setLocked(false);
        sendSuccess(var1, this, "commands.scoreboard.players.enable.success", var6.getName(), var5);
    }

    protected void testScore(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = parseEntityName(var1, var2[var3++]);
        ScoreboardObjective var6 = this.getObjective(var2[var3++], false);
        if (!var4.hasScore(var5, var6)) {
            throw new CommandException("commands.scoreboard.players.test.notFound", var6.getName(), var5);
        }

        int var7 = var2[var3].equals("*") ? Integer.MIN_VALUE : parseInt(var2[var3]);
        int var8 = ++var3 < var2.length && !var2[var3].equals("*") ? parseInt(var2[var3], var7) : Integer.MAX_VALUE;
        ScoreboardScore var9 = var4.getScore(var5, var6);
        if (var9.get() >= var7 && var9.get() <= var8) {
            sendSuccess(var1, this, "commands.scoreboard.players.test.success", var9.get(), var7, var8);
        } else {
            throw new CommandException("commands.scoreboard.players.test.failed", var9.get(), var7, var8);
        }
    }

    protected void modifyScore(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = parseEntityName(var1, var2[var3++]);
        ScoreboardObjective var6 = this.getObjective(var2[var3++], true);
        String var7 = var2[var3++];
        String var8 = parseEntityName(var1, var2[var3++]);
        ScoreboardObjective var9 = this.getObjective(var2[var3], false);
        ScoreboardScore var10 = var4.getScore(var5, var6);
        if (!var4.hasScore(var8, var9)) {
            throw new CommandException("commands.scoreboard.players.operation.notFound", var9.getName(), var8);
        }

        ScoreboardScore var11 = var4.getScore(var8, var9);
        if (var7.equals("+=")) {
            var10.set(var10.get() + var11.get());
        } else if (var7.equals("-=")) {
            var10.set(var10.get() - var11.get());
        } else if (var7.equals("*=")) {
            var10.set(var10.get() * var11.get());
        } else if (var7.equals("/=")) {
            if (var11.get() != 0) {
                var10.set(var10.get() / var11.get());
            }
        } else if (var7.equals("%=")) {
            if (var11.get() != 0) {
                var10.set(var10.get() % var11.get());
            }
        } else if (var7.equals("=")) {
            var10.set(var11.get());
        } else if (var7.equals("<")) {
            var10.set(Math.min(var10.get(), var11.get()));
        } else if (var7.equals(">")) {
            var10.set(Math.max(var10.get(), var11.get()));
        } else {
            if (!var7.equals("><")) {
                throw new CommandException("commands.scoreboard.players.operation.invalidOperation", var7);
            }

            int var12 = var10.get();
            var10.set(var11.get());
            var11.set(var12);
        }

        sendSuccess(var1, this, "commands.scoreboard.players.operation.success");
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, "objectives", "players", "teams");
        }

        if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 2) {
                return suggestMatching(var2, "list", "add", "remove", "setdisplay");
            }

            if (var2[1].equalsIgnoreCase("add")) {
                if (var2.length == 4) {
                    Set var4 = ScoreboardCriterion.BY_NAME.keySet();
                    return suggestMatching(var2, var4);
                }
            } else if (var2[1].equalsIgnoreCase("remove")) {
                if (var2.length == 3) {
                    return suggestMatching(var2, this.getObjectives(false));
                }
            } else if (var2[1].equalsIgnoreCase("setdisplay")) {
                if (var2.length == 3) {
                    return suggestMatching(var2, Scoreboard.getDisplayLocations());
                }

                if (var2.length == 4) {
                    return suggestMatching(var2, this.getObjectives(false));
                }
            }
        } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 2) {
                return suggestMatching(var2, "set", "add", "remove", "reset", "list", "enable", "test", "operation");
            }

            if (!var2[1].equalsIgnoreCase("set")
                && !var2[1].equalsIgnoreCase("add")
                && !var2[1].equalsIgnoreCase("remove")
                && !var2[1].equalsIgnoreCase("reset")) {
                if (var2[1].equalsIgnoreCase("enable")) {
                    if (var2.length == 3) {
                        return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
                    }

                    if (var2.length == 4) {
                        return suggestMatching(var2, this.getTriggers());
                    }
                } else if (!var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("test")) {
                    if (var2[1].equalsIgnoreCase("operation")) {
                        if (var2.length == 3) {
                            return suggestMatching(var2, this.getScoreboard().getScoreOwners());
                        }

                        if (var2.length == 4) {
                            return suggestMatching(var2, this.getObjectives(true));
                        }

                        if (var2.length == 5) {
                            return suggestMatching(var2, "+=", "-=", "*=", "/=", "%=", "=", "<", ">", "><");
                        }

                        if (var2.length == 6) {
                            return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
                        }

                        if (var2.length == 7) {
                            return suggestMatching(var2, this.getObjectives(false));
                        }
                    }
                } else {
                    if (var2.length == 3) {
                        return suggestMatching(var2, this.getScoreboard().getScoreOwners());
                    }

                    if (var2.length == 4 && var2[1].equalsIgnoreCase("test")) {
                        return suggestMatching(var2, this.getObjectives(false));
                    }
                }
            } else {
                if (var2.length == 3) {
                    return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
                }

                if (var2.length == 4) {
                    return suggestMatching(var2, this.getObjectives(true));
                }
            }
        } else if (var2[0].equalsIgnoreCase("teams")) {
            if (var2.length == 2) {
                return suggestMatching(var2, "add", "remove", "join", "leave", "empty", "list", "option");
            }

            if (var2[1].equalsIgnoreCase("join")) {
                if (var2.length == 3) {
                    return suggestMatching(var2, this.getScoreboard().getTeamNames());
                }

                if (var2.length >= 4) {
                    return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
                }
            } else {
                if (var2[1].equalsIgnoreCase("leave")) {
                    return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
                }

                if (!var2[1].equalsIgnoreCase("empty") && !var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("remove")) {
                    if (var2[1].equalsIgnoreCase("option")) {
                        if (var2.length == 3) {
                            return suggestMatching(var2, this.getScoreboard().getTeamNames());
                        }

                        if (var2.length == 4) {
                            return suggestMatching(var2, "color", "friendlyfire", "seeFriendlyInvisibles", "nametagVisibility", "deathMessageVisibility");
                        }

                        if (var2.length == 5) {
                            if (var2[3].equalsIgnoreCase("color")) {
                                return suggestMatching(var2, Formatting.getNames(true, false));
                            }

                            if (var2[3].equalsIgnoreCase("nametagVisibility") || var2[3].equalsIgnoreCase("deathMessageVisibility")) {
                                return suggestMatching(var2, AbstractTeam__Visibility.getKeys());
                            }

                            if (var2[3].equalsIgnoreCase("friendlyfire") || var2[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                                return suggestMatching(var2, "true", "false");
                            }
                        }
                    }
                } else if (var2.length == 3) {
                    return suggestMatching(var2, this.getScoreboard().getTeamNames());
                }
            }
        }

        return null;
    }

    protected List getObjectives(boolean var1) {
        Collection var2 = this.getScoreboard().getObjectives();
        ArrayList var3 = Lists.newArrayList();

        for (ScoreboardObjective var5 : var2) {
            if (!var1 || !var5.getCriterion().isReadOnly()) {
                var3.add(var5.getName());
            }
        }

        return var3;
    }

    protected List getTriggers() {
        Collection var1 = this.getScoreboard().getObjectives();
        ArrayList var2 = Lists.newArrayList();

        for (ScoreboardObjective var4 : var1) {
            if (var4.getCriterion() == ScoreboardCriterion.TRIGGER) {
                var2.add(var4.getName());
            }
        }

        return var2;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        if (!var1[0].equalsIgnoreCase("players")) {
            return var1[0].equalsIgnoreCase("teams") ? var2 == 2 : false;
        } else {
            return var1.length > 1 && var1[1].equalsIgnoreCase("operation") ? var2 == 2 || var2 == 5 : var2 == 2;
        }
    }
}

