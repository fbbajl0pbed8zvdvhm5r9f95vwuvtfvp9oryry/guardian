package net.minecraft.server.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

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
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1) {
            if (var2[0].equalsIgnoreCase("objectives")) {
                if (var2.length == 1 || var2[1].equalsIgnoreCase("list")) {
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

                return;
            }

            if (var2[0].equalsIgnoreCase("players")) {
                if (var2.length != 1 && !var2[1].equalsIgnoreCase("list")) {
                    if (var2[1].equalsIgnoreCase("add")) {
                        if (var2.length != 5) {
                            throw new IncorrectUsageException("commands.scoreboard.players.add.usage");
                        }

                        this.setScore(var1, var2, 2);
                    } else if (var2[1].equalsIgnoreCase("remove")) {
                        if (var2.length != 5) {
                            throw new IncorrectUsageException("commands.scoreboard.players.remove.usage");
                        }

                        this.setScore(var1, var2, 2);
                    } else if (var2[1].equalsIgnoreCase("set")) {
                        if (var2.length != 5) {
                            throw new IncorrectUsageException("commands.scoreboard.players.set.usage");
                        }

                        this.setScore(var1, var2, 2);
                    } else {
                        if (!var2[1].equalsIgnoreCase("reset")) {
                            throw new IncorrectUsageException("commands.scoreboard.players.usage");
                        }

                        if (var2.length != 3) {
                            throw new IncorrectUsageException("commands.scoreboard.players.reset.usage");
                        }

                        this.resetScore(var1, var2, 2);
                    }
                } else {
                    if (var2.length > 3) {
                        throw new IncorrectUsageException("commands.scoreboard.players.list.usage");
                    }

                    this.listPlayers(var1, var2, 2);
                }

                return;
            }
        }

        throw new IncorrectUsageException("commands.scoreboard.usage");
    }

    protected Scoreboard getScoreboard() {
        return MinecraftServer.getInstance().getWorld(0).getScoreboard();
    }

    protected ScoreboardObjective getObjective(String var1) {
        Scoreboard var2 = this.getScoreboard();
        ScoreboardObjective var3 = var2.getObjective(var1);
        if (var3 == null) {
            throw new CommandException("commands.scoreboard.objectiveNotFound", var1);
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
            String[] var12 = ScoreboardCriterion.BY_NAME.keySet().toArray(new String[0]);
            throw new IncorrectUsageException("commands.scoreboard.objectives.add.wrongType", listArgs(var12));
        }

        if (var6.getObjective(var4) != null) {
            throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new CommandSyntaxException("commands.scoreboard.objectives.add.tooLong", var4, 16);
        }

        ScoreboardObjective var8 = var6.createObjective(var4, var7);
        if (var2.length > var3) {
            String var9 = parseText(var1, var2, var3);
            if (var9.length() > 32) {
                throw new CommandSyntaxException("commands.scoreboard.objectives.add.displayTooLong", var9, 32);
            }

            if (var9.length() > 0) {
                var8.setDisplayName(var9);
            }
        }

        sendSuccess(var1, "commands.scoreboard.objectives.add.success", var4);
    }

    protected void removeObjective(CommandSource var1, String var2) {
        Scoreboard var3 = this.getScoreboard();
        ScoreboardObjective var4 = this.getObjective(var2);
        var3.removeObjective(var4);
        sendSuccess(var1, "commands.scoreboard.objectives.remove.success", var2);
    }

    protected void listObjectives(CommandSource var1) {
        Scoreboard var2 = this.getScoreboard();
        Collection var3 = var2.getObjectives();
        if (var3.size() <= 0) {
            throw new CommandException("commands.scoreboard.objectives.list.empty");
        }

        var1.sendMessage("§2" + var1.sendMessage("commands.scoreboard.objectives.list.count", var3.size()));

        for (ScoreboardObjective var5 : var3) {
            var1.sendMessage(
                var1.sendMessage("commands.scoreboard.objectives.list.entry", var5.getName(), var5.getDisplayName(), var5.getCriterion().getName())
            );
        }
    }

    protected void setDisplayObjective(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = var2[var3++];
        int var6 = Scoreboard.getDisplaySlot(var5);
        ScoreboardObjective var7 = null;
        if (var2.length == 4) {
            var7 = this.getObjective(var2[var3++]);
        }

        if (var6 < 0) {
            throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", var5);
        }

        var4.setDisplayObjective(var6, var7);
        if (var7 != null) {
            sendSuccess(var1, "commands.scoreboard.objectives.setdisplay.successSet", Scoreboard.getDisplayLocation(var6), var7.getName());
        } else {
            sendSuccess(var1, "commands.scoreboard.objectives.setdisplay.successCleared", Scoreboard.getDisplayLocation(var6));
        }
    }

    protected void listPlayers(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        if (var2.length > var3) {
            String var5 = var2[var3++];
            Map var6 = var4.getScores(var5);
            if (var6.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.player.empty", var5);
            }

            var1.sendMessage("§2" + var1.sendMessage("commands.scoreboard.players.list.player.count", var6.size(), var5));

            for (ScoreboardScore var8 : var6.values()) {
                var1.sendMessage(
                    var1.sendMessage(
                        "commands.scoreboard.players.list.player.entry", var8.get(), var8.getObjective().getDisplayName(), var8.getObjective().getName()
                    )
                );
            }
        } else {
            Collection var10 = this.getScoreboard().getScoreOwners();
            if (var10.size() <= 0) {
                throw new CommandException("commands.scoreboard.players.list.empty");
            }

            var1.sendMessage("§2" + var1.sendMessage("commands.scoreboard.players.list.count", var10.size()));
            var1.sendMessage(listArgs(var10.toArray()));
        }
    }

    protected void setScore(CommandSource var1, String[] var2, int var3) {
        String var4 = var2[var3 - 1];
        ServerPlayerEntity var5 = parsePlayer(var1, var2[var3++]);
        ScoreboardObjective var6 = this.getObjective(var2[var3++]);
        int var7 = var4.equalsIgnoreCase("set") ? parseInt(var1, var2[var3++]) : parseInt(var1, var2[var3++], 1);
        Scoreboard var8 = this.getScoreboard();
        ScoreboardScore var9 = var8.getScore(var5.getCommandSourceName(), var6);
        if (var4.equalsIgnoreCase("set")) {
            var9.set(var7);
        } else if (var4.equalsIgnoreCase("add")) {
            var9.increase(var7);
        } else {
            var9.decrease(var7);
        }

        sendSuccess(var1, "commands.scoreboard.players.set.success", var6.getName(), var5.getCommandSourceName(), var9.get());
    }

    protected void resetScore(CommandSource var1, String[] var2, int var3) {
        Scoreboard var4 = this.getScoreboard();
        String var5 = var2[var3++];
        var4.removeScores(var5);
        sendSuccess(var1, "commands.scoreboard.players.reset.success", var5);
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, "objectives", "players");
        }

        if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 2) {
                return suggestMatching(var2, "list", "add", "remove", "setdisplay");
            }

            if (var2[1].equalsIgnoreCase("add")) {
                if (var2.length == 4) {
                    return suggestMatching(var2, ScoreboardCriterion.BY_NAME.keySet());
                }
            } else if (var2[1].equalsIgnoreCase("remove")) {
                if (var2.length == 3) {
                    return suggestMatching(var2, this.getObjectives());
                }
            } else if (var2[1].equalsIgnoreCase("setdisplay")) {
                if (var2.length == 3) {
                    return suggestMatching(var2, "list", "sidebar");
                }

                if (var2.length == 4) {
                    return suggestMatching(var2, this.getObjectives());
                }
            }
        } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 2) {
                return suggestMatching(var2, "set", "add", "remove", "reset", "list");
            }

            if (!var2[1].equalsIgnoreCase("set") && !var2[1].equalsIgnoreCase("add") && !var2[1].equalsIgnoreCase("remove")) {
                if ((var2[1].equalsIgnoreCase("reset") || var2[1].equalsIgnoreCase("list")) && var2.length == 3) {
                    return suggestMatching(var2, this.getScoreboard().getScoreOwners());
                }
            } else {
                if (var2.length == 3) {
                    return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
                }

                if (var2.length == 4) {
                    return suggestMatching(var2, this.getObjectives());
                }
            }
        }

        return null;
    }

    protected List getObjectives() {
        Collection var1 = this.getScoreboard().getObjectives();
        ArrayList var2 = new ArrayList();

        for (ScoreboardObjective var4 : var1) {
            var2.add(var4.getName());
        }

        return var2;
    }
}

