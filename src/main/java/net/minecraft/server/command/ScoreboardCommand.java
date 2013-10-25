package net.minecraft.server.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.SyntaxException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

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
        if (var2.length >= 1) {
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

                return;
            }

            if (var2[0].equalsIgnoreCase("players")) {
                if (var2.length == 1) {
                    throw new IncorrectUsageException("commands.scoreboard.players.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    if (var2.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.players.list.usage");
                    }

                    this.method_5319(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length != 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.add.usage");
                    }

                    this.method_5320(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.remove.usage");
                    }

                    this.method_5320(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("set")) {
                    if (var2.length != 5) {
                        throw new IncorrectUsageException("commands.scoreboard.players.set.usage");
                    }

                    this.method_5320(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("reset")) {
                        throw new IncorrectUsageException("commands.scoreboard.players.usage");
                    }

                    if (var2.length != 3) {
                        throw new IncorrectUsageException("commands.scoreboard.players.reset.usage");
                    }

                    this.method_5321(var1, var2, 2);
                }

                return;
            }

            if (var2[0].equalsIgnoreCase("teams")) {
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

                return;
            }
        }

        throw new IncorrectUsageException("commands.scoreboard.usage");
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

        method_2890(var1, "commands.scoreboard.objectives.add.success", var4);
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

        method_2890(var1, "commands.scoreboard.teams.add.success", var4);
    }

    protected void method_5311(CommandSource var1, String[] var2, int var3) {
        Team var4 = this.method_5304(var2[var3++]);
        if (var4 != null) {
            String var5 = var2[var3++].toLowerCase();
            if (!var5.equalsIgnoreCase("color") && !var5.equalsIgnoreCase("friendlyfire") && !var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
            }

            if (var2.length == 4) {
                if (var5.equalsIgnoreCase("color")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Formatting.getNames(true, false)));
                } else if (!var5.equalsIgnoreCase("friendlyfire") && !var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.usage");
                } else {
                    throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Arrays.asList("true", "false")));
                }
            } else {
                String var6 = var2[var3++];
                if (var5.equalsIgnoreCase("color")) {
                    Formatting var7 = Formatting.byName(var6);
                    if (var7 == null || var7.isModifier()) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Formatting.getNames(true, false)));
                    }

                    var4.setPrefix(var7.toString());
                    var4.setSuffix(Formatting.RESET.toString());
                } else if (var5.equalsIgnoreCase("friendlyfire")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Arrays.asList("true", "false")));
                    }

                    var4.setFriendlyFireAllowed(var6.equalsIgnoreCase("true"));
                } else if (var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new IncorrectUsageException("commands.scoreboard.teams.option.noValue", var5, concat(Arrays.asList("true", "false")));
                    }

                    var4.setShowFriendlyInvisibles(var6.equalsIgnoreCase("true"));
                }

                method_2890(var1, "commands.scoreboard.teams.option.success", var5, var4.getName(), var6);
            }
        }
    }

    protected void method_5313(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        Team var5 = this.method_5304(var2[var3++]);
        if (var5 != null) {
            var4.removeTeam(var5);
            method_2890(var1, "commands.scoreboard.teams.remove.success", var5.getName());
        }
    }

    protected void method_5314(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        if (var2.length > var3) {
            Team var5 = this.method_5304(var2[var3++]);
            if (var5 == null) {
                return;
            }

            Collection var6 = var5.getPlayerList();
            if (var6.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.player.empty", var5.getName());
            }

            TranslatableText var7 = new TranslatableText("commands.scoreboard.teams.list.player.count", var6.size(), var5.getName());
            var7.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var7);
            var1.sendMessage(new LiteralText(concat(var6.toArray())));
        } else {
            Collection var10 = var4.getTeams();
            if (var10.size() <= 0) {
                throw new CommandException("commands.scoreboard.teams.list.empty");
            }

            TranslatableText var11 = new TranslatableText("commands.scoreboard.teams.list.count", var10.size());
            var11.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var11);

            for (Team var8 : var10) {
                var1.sendMessage(
                    new TranslatableText("commands.scoreboard.teams.list.entry", var8.getName(), var8.getDisplayName(), var8.getPlayerList().size())
                );
            }
        }
    }

    protected void method_5315(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = var2[var3++];
        HashSet var6 = new HashSet();
        HashSet var7 = new HashSet();
        if (var1 instanceof PlayerEntity && var3 == var2.length) {
            String var10 = getAsPlayer(var1).getTranslationKey();
            if (var4.addPlayerToTeam(var10, var5)) {
                var6.add(var10);
            } else {
                var7.add(var10);
            }
        } else {
            while (var3 < var2.length) {
                String var8 = method_5468(var1, var2[var3++]);
                if (var4.addPlayerToTeam(var8, var5)) {
                    var6.add(var8);
                } else {
                    var7.add(var8);
                }
            }
        }

        if (!var6.isEmpty()) {
            method_2890(var1, "commands.scoreboard.teams.join.success", var6.size(), var5, concat(var6.toArray(new String[0])));
        }

        if (!var7.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.join.failure", var7.size(), var5, concat(var7.toArray(new String[0])));
        }
    }

    protected void method_5316(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        HashSet var5 = new HashSet();
        HashSet var6 = new HashSet();
        if (var1 instanceof PlayerEntity && var3 == var2.length) {
            String var8 = getAsPlayer(var1).getTranslationKey();
            if (var4.clearPlayerTeam(var8)) {
                var5.add(var8);
            } else {
                var6.add(var8);
            }
        } else {
            while (var3 < var2.length) {
                String var7 = method_5468(var1, var2[var3++]);
                if (var4.clearPlayerTeam(var7)) {
                    var5.add(var7);
                } else {
                    var6.add(var7);
                }
            }
        }

        if (!var5.isEmpty()) {
            method_2890(var1, "commands.scoreboard.teams.leave.success", var5.size(), concat(var5.toArray(new String[0])));
        }

        if (!var6.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.leave.failure", var6.size(), concat(var6.toArray(new String[0])));
        }
    }

    protected void method_5317(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        Team var5 = this.method_5304(var2[var3++]);
        if (var5 != null) {
            ArrayList var6 = new ArrayList(var5.getPlayerList());
            if (var6.isEmpty()) {
                throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", var5.getName());
            }

            for (String var8 : var6) {
                var4.removePlayerFromTeam(var8, var5);
            }

            method_2890(var1, "commands.scoreboard.teams.empty.success", var6.size(), var5.getName());
        }
    }

    protected void method_5312(CommandSource var1, String var2) {
        Scoreboard var3 = this.method_5309();
        ScoreboardObjective var4 = this.method_5305(var2, false);
        var3.removeObjective(var4);
        method_2890(var1, "commands.scoreboard.objectives.remove.success", var2);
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
            var7 = this.method_5305(var2[var3++], false);
        }

        if (var6 < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", var5);
        }

        var4.setObjectiveSlot(var6, var7);
        if (var7 != null) {
            method_2890(var1, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getDisplaySlotName(var6), var7.getName());
        } else {
            method_2890(var1, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getDisplaySlotName(var6));
        }
    }

    protected void method_5319(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        if (var2.length > var3) {
            String var5 = method_5468(var1, var2[var3++]);
            Map var6 = var4.getPlayerObjectives(var5);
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
            Collection var11 = var4.getKnownPlayers();
            if (var11.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.empty");
            }

            TranslatableText var12 = new TranslatableText("commands.scoreboard.players.list.count", var11.size());
            var12.getStyle().setFormatting(Formatting.DARK_GREEN);
            var1.sendMessage(var12);
            var1.sendMessage(new LiteralText(concat(var11.toArray())));
        }
    }

    protected void method_5320(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3 - 1];
        String var5 = method_5468(var1, var2[var3++]);
        ScoreboardObjective var6 = this.method_5305(var2[var3++], true);
        int var7 = var4.equalsIgnoreCase("set") ? getInt(var1, var2[var3++]) : method_2888(var1, var2[var3++], 1);
        Scoreboard var8 = this.method_5309();
        ScoreboardPlayerScore var9 = var8.getPlayerScore(var5, var6);
        if (var4.equalsIgnoreCase("set")) {
            var9.setScore(var7);
        } else if (var4.equalsIgnoreCase("add")) {
            var9.incrementScore(var7);
        } else {
            var9.decrementScore(var7);
        }

        method_2890(var1, "commands.scoreboard.players.set.success", var6.getName(), var5, var9.getScore());
    }

    protected void method_5321(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.method_5309();
        String var5 = method_5468(var1, var2[var3++]);
        var4.method_4893(var5);
        method_2890(var1, "commands.scoreboard.players.reset.success", var5);
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, "objectives", "players", "teams");
        }

        if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 2) {
                return method_2894(var2, "list", "add", "remove", "setdisplay");
            }

            if (var2[1].equalsIgnoreCase("add")) {
                if (var2.length == 4) {
                    Set var3 = ScoreboardCriterion.OBJECTIVES.keySet();
                    return method_2893(var2, var3);
                }
            } else if (var2[1].equalsIgnoreCase("remove")) {
                if (var2.length == 3) {
                    return method_2893(var2, this.method_5306(false));
                }
            } else if (var2[1].equalsIgnoreCase("setdisplay")) {
                if (var2.length == 3) {
                    return method_2894(var2, "list", "sidebar", "belowName");
                }

                if (var2.length == 4) {
                    return method_2893(var2, this.method_5306(false));
                }
            }
        } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 2) {
                return method_2894(var2, "set", "add", "remove", "reset", "list");
            }

            if (!var2[1].equalsIgnoreCase("set") && !var2[1].equalsIgnoreCase("add") && !var2[1].equalsIgnoreCase("remove")) {
                if ((var2[1].equalsIgnoreCase("reset") || var2[1].equalsIgnoreCase("list")) && var2.length == 3) {
                    return method_2893(var2, this.method_5309().getKnownPlayers());
                }
            } else {
                if (var2.length == 3) {
                    return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
                }

                if (var2.length == 4) {
                    return method_2893(var2, this.method_5306(true));
                }
            }
        } else if (var2[0].equalsIgnoreCase("teams")) {
            if (var2.length == 2) {
                return method_2894(var2, "add", "remove", "join", "leave", "empty", "list", "option");
            }

            if (var2[1].equalsIgnoreCase("join")) {
                if (var2.length == 3) {
                    return method_2893(var2, this.method_5309().getTeamNames());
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
                            return method_2893(var2, this.method_5309().getTeamNames());
                        }

                        if (var2.length == 4) {
                            return method_2894(var2, "color", "friendlyfire", "seeFriendlyInvisibles");
                        }

                        if (var2.length == 5) {
                            if (var2[3].equalsIgnoreCase("color")) {
                                return method_2893(var2, Formatting.getNames(true, false));
                            }

                            if (var2[3].equalsIgnoreCase("friendlyfire") || var2[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                                return method_2894(var2, "true", "false");
                            }
                        }
                    }
                } else if (var2.length == 3) {
                    return method_2893(var2, this.method_5309().getTeamNames());
                }
            }
        }

        return null;
    }

    protected List method_5306(boolean var1) {
        Collection var2 = this.method_5309().getObjectives();
        ArrayList var3 = new ArrayList();

        for (ScoreboardObjective var5 : var2) {
            if (!var1 || !var5.getCriterion().isReadOnly()) {
                var3.add(var5.getName());
            }
        }

        return var3;
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        if (var1[0].equalsIgnoreCase("players")) {
            return var2 == 2;
        } else {
            return !var1[0].equalsIgnoreCase("teams") ? false : var2 == 2 || var2 == 3;
        }
    }
}

