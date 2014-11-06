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
import net.minecraft.class_2290;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.SyntaxException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

public class ScoreboardCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "scoreboard";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.scoreboard.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (!this.method_9646(var1, var2)) {
            if (var2.length < 1) {
                throw new IncorrectUsageException("commands.scoreboard.usage");
            }

            if (var2[0].equalsIgnoreCase("objectives")) {
                if (var2.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.objectives.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    this.method_5310(var1);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 4) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.add.usage");
                    }

                    this.method_5307(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.remove.usage");
                    }

                    this.method_5312(var1, var2[2]);
                } else {
                    if (!var2[1].equalsIgnoreCase("setdisplay")) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.usage");
                    }

                    if (var2.length != 3 && var2.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.objectives.setdisplay.usage");
                    }

                    this.method_5318(var1, var2, 2);
                }
            } else if (var2[0].equalsIgnoreCase("players")) {
                if (var2.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.players.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    if (var2.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.players.list.usage");
                    }

                    this.method_5319(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.add.usage");
                    }

                    this.method_5320(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.remove.usage");
                    }

                    this.method_5320(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("set")) {
                    if (var2.length < 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.set.usage");
                    }

                    this.method_5320(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("reset")) {
                    if (var2.length != 3 && var2.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.reset.usage");
                    }

                    this.method_5321(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("enable")) {
                    if (var2.length != 4) {
                        throw new IncorrectUsageException("commands.scoreboard.players.enable.usage");
                    }

                    this.method_9648(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("test")) {
                    if (var2.length != 5 && var2.length != 6) {
                        throw new IncorrectUsageException("commands.scoreboard.players.test.usage");
                    }

                    this.method_9649(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("operation")) {
                        throw new IncorrectUsageException("commands.scoreboard.players.usage");
                    }

                    if (var2.length != 7) {
                        throw new IncorrectUsageException("commands.scoreboard.players.operation.usage");
                    }

                    this.method_9650(var1, var2, 2);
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

                    this.method_5314(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.add.usage");
                    }

                    this.method_5308(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.remove.usage");
                    }

                    this.method_5313(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("empty")) {
                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.empty.usage");
                    }

                    this.method_5317(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("join")) {
                    if (var2.length < 4 && (var2.length != 3 || !(var1 instanceof PlayerEntity))) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.join.usage");
                    }

                    this.method_5315(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("leave")) {
                    if (var2.length < 3 && !(var1 instanceof PlayerEntity)) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.leave.usage");
                    }

                    this.method_5316(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("option")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.usage");
                    }

                    if (var2.length != 4 && var2.length != 5) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                    }

                    this.method_5311(var1, var2, 2);
                }
            }
        }
    }

    private boolean method_9646(CommandSource var1, String[] var2) {
        int var3 = -1;

        for (int var4 = 0; var4 < var2.length; var4++) {
            if (this.isUsernameAtIndex(var2, var4) && "*".equals(var2[var4])) {
                if (var3 >= 0) {
                    throw new CommandException("commands.scoreboard.noMultiWildcard");
                }

                var3 = var4;
            }
        }

        if (var3 < 0) {
            return false;
        }

        ArrayList var12 = Lists.newArrayList(this.method_5309().getKnownPlayers());
        String var5 = var2[var3];
        ArrayList var6 = Lists.newArrayList();

        for (String var8 : var12) {
            var2[var3] = var8;

            try {
                this.execute(var1, var2);
                var6.add(var8);
            } catch (CommandException var11) {
                TranslatableText var10 = new TranslatableText(var11.getMessage(), var11.getArgs());
                var10.getStyle().setFormatting(Formatting.RED);
                var1.sendMessage(var10);
            }
        }

        var2[var3] = var5;
        var1.method_10786(class_2599.AFFECTED_ENTITIES, var6.size());
        if (var6.size() == 0) {
            throw new IncorrectUsageException("commands.scoreboard.allMatchesFailed");
        } else {
            return true;
        }
    }

    protected Scoreboard method_5309() {
        return MinecraftServer.getServer().getWorld(0).getScoreboard();
    }

    protected ScoreboardObjective method_5305(String var1, boolean var2) {
        Scoreboard var3 = this.method_5309();
        ScoreboardObjective var4 = var3.getNullableObjective(var1);
        if (var4 == null) {
            throw new CommandException("commands.scoreboard.objectiveNotFound", var1);
        } else if (var2 && var4.getCriterion().isReadOnly()) {
            throw new CommandException("commands.scoreboard.objectiveReadOnly", var1);
        } else {
            return var4;
        }
    }

    protected Team method_5304(String var1) {
        Scoreboard var2 = this.method_5309();
        Team var3 = var2.getTeam(var1);
        if (var3 == null) {
            throw new CommandException("commands.scoreboard.teamNotFound", var1);
        } else {
            return var3;
        }
    }

    protected void method_5307(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3++];
        String var5 = var2[var3++];
        Scoreboard var6 = this.method_5309();
        ScoreboardCriterion var7 = (ScoreboardCriterion)ScoreboardCriterion.OBJECTIVES.get(var5);
        if (var7 == null) {
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.wrongType", var5);
        }

        if (var6.getNullableObjective(var4) != null) {
            throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new SyntaxException("commands.scoreboard.objectives.add.tooLong", var4, 16);
        }

        if (var4.length() == 0) {
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.usage");
        }

        if (var2.length > var3) {
            String var8 = method_4635(var1, var2, var3).asUnformattedString();
            if (var8.length() > 32) {
                throw new SyntaxException("commands.scoreboard.objectives.add.displayTooLong", var8, 32);
            }

            if (var8.length() > 0) {
                var6.method_4884(var4, var7).setDisplayName(var8);
            } else {
                var6.method_4884(var4, var7);
            }
        } else {
            var6.method_4884(var4, var7);
        }

        run(var1, this, "commands.scoreboard.objectives.add.success", var4);
    }

    protected void method_5308(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3++];
        Scoreboard var5 = this.method_5309();
        if (var5.getTeam(var4) != null) {
            throw new CommandException("commands.scoreboard.teams.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new SyntaxException("commands.scoreboard.teams.add.tooLong", var4, 16);
        }

        if (var4.length() == 0) {
            throw new IncorrectUsageException("commands.scoreboard.teams.add.usage");
        }

        if (var2.length > var3) {
            String var6 = method_4635(var1, var2, var3).asUnformattedString();
            if (var6.length() > 32) {
                throw new SyntaxException("commands.scoreboard.teams.add.displayTooLong", var6, 32);
            }

            if (var6.length() > 0) {
                var5.addTeam(var4).setDisplayName(var6);
            } else {
                var5.addTeam(var4);
            }
        } else {
            var5.addTeam(var4);
        }

        run(var1, this, "commands.scoreboard.teams.add.success", var4);
    }

    protected void method_5311(CommandSource var1, String[] var2, int var3) {
        Team var4 = this.method_5304(var2[var3++]);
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
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Formatting.getNames(true, false)));
                } else if (var5.equalsIgnoreCase("friendlyfire") || var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat((Collection)Arrays.asList("true", "false")));
                } else if (!var5.equalsIgnoreCase("nametagVisibility") && !var5.equalsIgnoreCase("deathMessageVisibility")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                } else {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(class_2290.method_9365()));
                }
            } else {
                String var6 = var2[var3];
                if (var5.equalsIgnoreCase("color")) {
                    Formatting var7 = Formatting.byName(var6);
                    if (var7 == null || var7.isModifier()) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Formatting.getNames(true, false)));
                    }

                    var4.setFormatting(var7);
                    var4.setPrefix(var7.toString());
                    var4.setSuffix(Formatting.RESET.toString());
                } else if (var5.equalsIgnoreCase("friendlyfire")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat((Collection)Arrays.asList("true", "false")));
                    }

                    var4.setFriendlyFireAllowed(var6.equalsIgnoreCase("true"));
                } else if (var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat((Collection)Arrays.asList("true", "false")));
                    }

                    var4.setShowFriendlyInvisibles(var6.equalsIgnoreCase("true"));
                } else if (var5.equalsIgnoreCase("nametagVisibility")) {
                    class_2290 var10 = class_2290.method_9366(var6);
                    if (var10 == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(class_2290.method_9365()));
                    }

                    var4.method_9353(var10);
                } else if (var5.equalsIgnoreCase("deathMessageVisibility")) {
                    class_2290 var11 = class_2290.method_9366(var6);
                    if (var11 == null) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(class_2290.method_9365()));
                    }

                    var4.method_9354(var11);
                }

                run(var1, this, "commands.scoreboard.teams.option.success", var5, var4.getName(), var6);
            }
        }
    }

    protected void method_5313(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        Team var5 = this.method_5304(var2[var3]);
        if (var5 != null) {
            var4.removeTeam(var5);
            run(var1, this, "commands.scoreboard.teams.remove.success", var5.getName());
        }
    }

    protected void method_5314(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        if (var2.length > var3) {
            Team var5 = this.method_5304(var2[var3]);
            if (var5 == null) {
                return;
            }

            Collection var6 = var5.getPlayerList();
            var1.method_10786(class_2599.QUERY_RESULT, var6.size());
            if (var6.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.player.empty", var5.getName());
            }

            TranslatableText var7 = new TranslatableText("commands.scoreboard.teams.list.player.count", var6.size(), var5.getName());
            var7.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var7);
            var1.sendMessage(new LiteralText(concat(var6.toArray())));
        } else {
            Collection var9 = var4.getTeams();
            var1.method_10786(class_2599.QUERY_RESULT, var9.size());
            if (var9.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.empty");
            }

            TranslatableText var10 = new TranslatableText("commands.scoreboard.teams.list.count", var9.size());
            var10.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var10);

            for (Team var8 : var9) {
                var1.sendMessage(
                    new TranslatableText("commands.scoreboard.teams.list.entry", var8.getName(), var8.getDisplayName(), var8.getPlayerList().size())
                );
            }
        }
    }

    protected void method_5315(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = var2[var3++];
        HashSet var6 = Sets.newHashSet();
        HashSet var7 = Sets.newHashSet();
        if (var1 instanceof PlayerEntity && var3 == var2.length) {
            String var14 = getAsPlayer(var1).getTranslationKey();
            if (var4.addPlayerToTeam(var14, var5)) {
                var6.add(var14);
            } else {
                var7.add(var14);
            }
        } else {
            while (var3 < var2.length) {
                String var8 = var2[var3++];
                if (var8.startsWith("@")) {
                    for (Entity var11 : getEntities(var1, var8)) {
                        String var12 = method_10714(var1, var11.getUuid().toString());
                        if (var4.addPlayerToTeam(var12, var5)) {
                            var6.add(var12);
                        } else {
                            var7.add(var12);
                        }
                    }
                } else {
                    String var9 = method_10714(var1, var8);
                    if (var4.addPlayerToTeam(var9, var5)) {
                        var6.add(var9);
                    } else {
                        var7.add(var9);
                    }
                }
            }
        }

        if (!var6.isEmpty()) {
            var1.method_10786(class_2599.AFFECTED_ENTITIES, var6.size());
            run(var1, this, "commands.scoreboard.teams.join.success", var6.size(), var5, concat(var6.toArray(new String[var6.size()])));
        }

        if (!var7.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.join.failure", var7.size(), var5, concat(var7.toArray(new String[var7.size()])));
        }
    }

    protected void method_5316(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        HashSet var5 = Sets.newHashSet();
        HashSet var6 = Sets.newHashSet();
        if (var1 instanceof PlayerEntity && var3 == var2.length) {
            String var12 = getAsPlayer(var1).getTranslationKey();
            if (var4.clearPlayerTeam(var12)) {
                var5.add(var12);
            } else {
                var6.add(var12);
            }
        } else {
            while (var3 < var2.length) {
                String var7 = var2[var3++];
                if (var7.startsWith("@")) {
                    for (Entity var10 : getEntities(var1, var7)) {
                        String var11 = method_10714(var1, var10.getUuid().toString());
                        if (var4.clearPlayerTeam(var11)) {
                            var5.add(var11);
                        } else {
                            var6.add(var11);
                        }
                    }
                } else {
                    String var8 = method_10714(var1, var7);
                    if (var4.clearPlayerTeam(var8)) {
                        var5.add(var8);
                    } else {
                        var6.add(var8);
                    }
                }
            }
        }

        if (!var5.isEmpty()) {
            var1.method_10786(class_2599.AFFECTED_ENTITIES, var5.size());
            run(var1, this, "commands.scoreboard.teams.leave.success", var5.size(), concat(var5.toArray(new String[var5.size()])));
        }

        if (!var6.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.leave.failure", var6.size(), concat(var6.toArray(new String[var6.size()])));
        }
    }

    protected void method_5317(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        Team var5 = this.method_5304(var2[var3]);
        if (var5 != null) {
            ArrayList var6 = Lists.newArrayList(var5.getPlayerList());
            var1.method_10786(class_2599.AFFECTED_ENTITIES, var6.size());
            if (var6.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", var5.getName());
            }

            for (String var8 : var6) {
                var4.removePlayerFromTeam(var8, var5);
            }

            run(var1, this, "commands.scoreboard.teams.empty.success", var6.size(), var5.getName());
        }
    }

    protected void method_5312(CommandSource var1, String var2) {
        Scoreboard var3 = this.method_5309();
        ScoreboardObjective var4 = this.method_5305(var2, false);
        var3.removeObjective(var4);
        run(var1, this, "commands.scoreboard.objectives.remove.success", var2);
    }

    protected void method_5310(CommandSource var1) {
        Scoreboard var2 = this.method_5309();
        Collection var3 = var2.getObjectives();
        if (var3.size() <= 0) {
            throw new CommandException("commands.scoreboard.objectives.list.empty");
        }

        TranslatableText var4 = new TranslatableText("commands.scoreboard.objectives.list.count", var3.size());
        var4.getStyle().setFormatting(Formatting.DARK_GREEN);
        var1.sendMessage(var4);

        for (ScoreboardObjective var6 : var3) {
            var1.sendMessage(
                new TranslatableText("commands.scoreboard.objectives.list.entry", var6.getName(), var6.getDisplayName(), var6.getCriterion().getName())
            );
        }
    }

    protected void method_5318(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = var2[var3++];
        int var6 = Scoreboard.getDisplaySlotId(var5);
        ScoreboardObjective var7 = null;
        if (var2.length == 4) {
            var7 = this.method_5305(var2[var3], false);
        }

        if (var6 < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", var5);
        }

        var4.setObjectiveSlot(var6, var7);
        if (var7 != null) {
            run(var1, this, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getDisplaySlotName(var6), var7.getName());
        } else {
            run(var1, this, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getDisplaySlotName(var6));
        }
    }

    protected void method_5319(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        if (var2.length > var3) {
            String var5 = method_10714(var1, var2[var3]);
            Map var6 = var4.getPlayerObjectives(var5);
            var1.method_10786(class_2599.QUERY_RESULT, var6.size());
            if (var6.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.player.empty", var5);
            }

            TranslatableText var7 = new TranslatableText("commands.scoreboard.players.list.player.count", var6.size(), var5);
            var7.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var7);

            for (ScoreboardPlayerScore var9 : var6.values()) {
                var1.sendMessage(
                    new TranslatableText(
                        "commands.scoreboard.players.list.player.entry", var9.getScore(), var9.getObjective().getDisplayName(), var9.getObjective().getName()
                    )
                );
            }
        } else {
            Collection var10 = var4.getKnownPlayers();
            var1.method_10786(class_2599.QUERY_RESULT, var10.size());
            if (var10.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.empty");
            }

            TranslatableText var11 = new TranslatableText("commands.scoreboard.players.list.count", var10.size());
            var11.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var11);
            var1.sendMessage(new LiteralText(concat(var10.toArray())));
        }
    }

    protected void method_5320(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3 - 1];
        int var5 = var3;
        String var6 = method_10714(var1, var2[var3++]);
        ScoreboardObjective var7 = this.method_5305(var2[var3++], true);
        int var8 = var4.equalsIgnoreCase("set") ? parseInt(var2[var3++]) : parseClampedInt(var2[var3++], 0);
        if (var2.length > var3) {
            Entity var9 = getEntity(var1, var2[var5]);

            try {
                NbtCompound var10 = StringNbtReader.parse(method_10706(var2, var3));
                NbtCompound var11 = new NbtCompound();
                var9.writePlayerData(var11);
                if (!NbtHelper.matches(var10, var11, true)) {
                    throw new CommandException("commands.scoreboard.players.set.tagMismatch", var6);
                }
            } catch (NbtException var12) {
                throw new CommandException("commands.scoreboard.players.set.tagError", var12.getMessage());
            }
        }

        Scoreboard var16 = this.method_5309();
        ScoreboardPlayerScore var17 = var16.getPlayerScore(var6, var7);
        if (var4.equalsIgnoreCase("set")) {
            var17.setScore(var8);
        } else if (var4.equalsIgnoreCase("add")) {
            var17.incrementScore(var8);
        } else {
            var17.decrementScore(var8);
        }

        run(var1, this, "commands.scoreboard.players.set.success", var7.getName(), var6, var17.getScore());
    }

    protected void method_5321(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = method_10714(var1, var2[var3++]);
        if (var2.length > var3) {
            ScoreboardObjective var6 = this.method_5305(var2[var3++], false);
            var4.resetPlayerScore(var5, var6);
            run(var1, this, "commands.scoreboard.players.resetscore.success", var6.getName(), var5);
        } else {
            var4.resetPlayerScore(var5, null);
            run(var1, this, "commands.scoreboard.players.reset.success", var5);
        }
    }

    protected void method_9648(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = method_5468(var1, var2[var3++]);
        ScoreboardObjective var6 = this.method_5305(var2[var3], false);
        if (var6.getCriterion() != ScoreboardCriterion.TRIGGER) {
            throw new CommandException("commands.scoreboard.players.enable.noTrigger", var6.getName());
        }

        ScoreboardPlayerScore var7 = var4.getPlayerScore(var5, var6);
        var7.setLocked(false);
        run(var1, this, "commands.scoreboard.players.enable.success", var6.getName(), var5);
    }

    protected void method_9649(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = method_10714(var1, var2[var3++]);
        ScoreboardObjective var6 = this.method_5305(var2[var3++], false);
        if (!var4.playerHasObjective(var5, var6)) {
            throw new CommandException("commands.scoreboard.players.test.notFound", var6.getName(), var5);
        }

        int var7 = var2[var3].equals("*") ? Integer.MIN_VALUE : parseInt(var2[var3]);
        int var8 = ++var3 < var2.length && !var2[var3].equals("*") ? parseClampedInt(var2[var3], var7) : Integer.MAX_VALUE;
        ScoreboardPlayerScore var9 = var4.getPlayerScore(var5, var6);
        if (var9.getScore() >= var7 && var9.getScore() <= var8) {
            run(var1, this, "commands.scoreboard.players.test.success", var9.getScore(), var7, var8);
        } else {
            throw new CommandException("commands.scoreboard.players.test.failed", var9.getScore(), var7, var8);
        }
    }

    protected void method_9650(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = method_10714(var1, var2[var3++]);
        ScoreboardObjective var6 = this.method_5305(var2[var3++], true);
        String var7 = var2[var3++];
        String var8 = method_10714(var1, var2[var3++]);
        ScoreboardObjective var9 = this.method_5305(var2[var3], false);
        ScoreboardPlayerScore var10 = var4.getPlayerScore(var5, var6);
        if (!var4.playerHasObjective(var8, var9)) {
            throw new CommandException("commands.scoreboard.players.operation.notFound", var9.getName(), var8);
        }

        ScoreboardPlayerScore var11 = var4.getPlayerScore(var8, var9);
        if (var7.equals("+=")) {
            var10.setScore(var10.getScore() + var11.getScore());
        } else if (var7.equals("-=")) {
            var10.setScore(var10.getScore() - var11.getScore());
        } else if (var7.equals("*=")) {
            var10.setScore(var10.getScore() * var11.getScore());
        } else if (var7.equals("/=")) {
            if (var11.getScore() != 0) {
                var10.setScore(var10.getScore() / var11.getScore());
            }
        } else if (var7.equals("%=")) {
            if (var11.getScore() != 0) {
                var10.setScore(var10.getScore() % var11.getScore());
            }
        } else if (var7.equals("=")) {
            var10.setScore(var11.getScore());
        } else if (var7.equals("<")) {
            var10.setScore(Math.min(var10.getScore(), var11.getScore()));
        } else if (var7.equals(">")) {
            var10.setScore(Math.max(var10.getScore(), var11.getScore()));
        } else {
            if (!var7.equals("><")) {
                throw new CommandException("commands.scoreboard.players.operation.invalidOperation", var7);
            }

            int var12 = var10.getScore();
            var10.setScore(var11.getScore());
            var11.setScore(var12);
        }

        run(var1, this, "commands.scoreboard.players.operation.success");
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, "objectives", "players", "teams");
        }

        if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 2) {
                return method_2894(var2, "list", "add", "remove", "setdisplay");
            }

            if (var2[1].equalsIgnoreCase("add")) {
                if (var2.length == 4) {
                    Set var4 = ScoreboardCriterion.OBJECTIVES.keySet();
                    return method_10708(var2, var4);
                }
            } else if (var2[1].equalsIgnoreCase("remove")) {
                if (var2.length == 3) {
                    return method_10708(var2, this.method_5306(false));
                }
            } else if (var2[1].equalsIgnoreCase("setdisplay")) {
                if (var2.length == 3) {
                    return method_2894(var2, Scoreboard.getDisplaySlotNames());
                }

                if (var2.length == 4) {
                    return method_10708(var2, this.method_5306(false));
                }
            }
        } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 2) {
                return method_2894(var2, "set", "add", "remove", "reset", "list", "enable", "test", "operation");
            }

            if (!var2[1].equalsIgnoreCase("set")
                && !var2[1].equalsIgnoreCase("add")
                && !var2[1].equalsIgnoreCase("remove")
                && !var2[1].equalsIgnoreCase("reset")) {
                if (var2[1].equalsIgnoreCase("enable")) {
                    if (var2.length == 3) {
                        return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
                    }

                    if (var2.length == 4) {
                        return method_10708(var2, this.method_9647());
                    }
                } else if (!var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("test")) {
                    if (var2[1].equalsIgnoreCase("operation")) {
                        if (var2.length == 3) {
                            return method_10708(var2, this.method_5309().getKnownPlayers());
                        }

                        if (var2.length == 4) {
                            return method_10708(var2, this.method_5306(true));
                        }

                        if (var2.length == 5) {
                            return method_2894(var2, "+=", "-=", "*=", "/=", "%=", "=", "<", ">", "><");
                        }

                        if (var2.length == 6) {
                            return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
                        }

                        if (var2.length == 7) {
                            return method_10708(var2, this.method_5306(false));
                        }
                    }
                } else {
                    if (var2.length == 3) {
                        return method_10708(var2, this.method_5309().getKnownPlayers());
                    }

                    if (var2.length == 4 && var2[1].equalsIgnoreCase("test")) {
                        return method_10708(var2, this.method_5306(false));
                    }
                }
            } else {
                if (var2.length == 3) {
                    return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
                }

                if (var2.length == 4) {
                    return method_10708(var2, this.method_5306(true));
                }
            }
        } else if (var2[0].equalsIgnoreCase("teams")) {
            if (var2.length == 2) {
                return method_2894(var2, "add", "remove", "join", "leave", "empty", "list", "option");
            }

            if (var2[1].equalsIgnoreCase("join")) {
                if (var2.length == 3) {
                    return method_10708(var2, this.method_5309().getTeamNames());
                }

                if (var2.length >= 4) {
                    return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
                }
            } else {
                if (var2[1].equalsIgnoreCase("leave")) {
                    return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
                }

                if (!var2[1].equalsIgnoreCase("empty") && !var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("remove")) {
                    if (var2[1].equalsIgnoreCase("option")) {
                        if (var2.length == 3) {
                            return method_10708(var2, this.method_5309().getTeamNames());
                        }

                        if (var2.length == 4) {
                            return method_2894(var2, "color", "friendlyfire", "seeFriendlyInvisibles", "nametagVisibility", "deathMessageVisibility");
                        }

                        if (var2.length == 5) {
                            if (var2[3].equalsIgnoreCase("color")) {
                                return method_10708(var2, Formatting.getNames(true, false));
                            }

                            if (var2[3].equalsIgnoreCase("nametagVisibility") || var2[3].equalsIgnoreCase("deathMessageVisibility")) {
                                return method_2894(var2, class_2290.method_9365());
                            }

                            if (var2[3].equalsIgnoreCase("friendlyfire") || var2[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                                return method_2894(var2, "true", "false");
                            }
                        }
                    }
                } else if (var2.length == 3) {
                    return method_10708(var2, this.method_5309().getTeamNames());
                }
            }
        }

        return null;
    }

    protected List method_5306(boolean var1) {
        Collection var2 = this.method_5309().getObjectives();
        ArrayList var3 = Lists.newArrayList();

        for (ScoreboardObjective var5 : var2) {
            if (!var1 || !var5.getCriterion().isReadOnly()) {
                var3.add(var5.getName());
            }
        }

        return var3;
    }

    protected List method_9647() {
        Collection var1 = this.method_5309().getObjectives();
        ArrayList var2 = Lists.newArrayList();

        for (ScoreboardObjective var4 : var1) {
            if (var4.getCriterion() == ScoreboardCriterion.TRIGGER) {
                var2.add(var4.getName());
            }
        }

        return var2;
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        if (!var1[0].equalsIgnoreCase("players")) {
            return var1[0].equalsIgnoreCase("teams") ? var2 == 2 : false;
        } else {
            return var1.length > 1 && var1[1].equalsIgnoreCase("operation") ? var2 == 2 || var2 == 5 : var2 == 2;
        }
    }
}

