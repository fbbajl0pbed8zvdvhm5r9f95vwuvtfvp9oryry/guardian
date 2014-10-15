package net.minecraft.server.command;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;

public class AchievementCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "achievement";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.achievement.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.achievement.usage");
        }

        Stat var3 = Stats.byKey(var2[1]);
        if (var3 == null && !var2[1].equals("*")) {
            throw new CommandException("commands.achievement.unknownAchievement", var2[1]);
        }

        ServerPlayerEntity var4 = var2.length >= 3 ? parsePlayer(var1, var2[2]) : asPlayer(var1);
        boolean var5 = var2[0].equalsIgnoreCase("give");
        boolean var6 = var2[0].equalsIgnoreCase("take");
        if (var5 || var6) {
            if (var3 == null) {
                if (var5) {
                    for (AchievementStat var17 : Achievements.ALL) {
                        var4.incrementStat(var17);
                    }

                    sendSuccess(var1, this, "commands.achievement.give.success.all", var4.getName());
                } else if (var6) {
                    for (AchievementStat var18 : Lists.reverse(Achievements.ALL)) {
                        var4.clearStat(var18);
                    }

                    sendSuccess(var1, this, "commands.achievement.take.success.all", var4.getName());
                }
            } else {
                if (var3 instanceof AchievementStat) {
                    AchievementStat var7 = (AchievementStat)var3;
                    if (var5) {
                        if (var4.getStats().hasAchievement(var7)) {
                            throw new CommandException("commands.achievement.alreadyHave", var4.getName(), var3.getNameForChat());
                        }

                        ArrayList var8 = Lists.newArrayList();

                        while (var7.parent != null && !var4.getStats().hasAchievement(var7.parent)) {
                            var8.add(var7.parent);
                            var7 = var7.parent;
                        }

                        for (AchievementStat var10 : Lists.reverse(var8)) {
                            var4.incrementStat(var10);
                        }
                    } else if (var6) {
                        if (!var4.getStats().hasAchievement(var7)) {
                            throw new CommandException("commands.achievement.dontHave", var4.getName(), var3.getNameForChat());
                        }

                        ArrayList var16 = Lists.newArrayList(Iterators.filter(Achievements.ALL.iterator(), new AchievementCommand__94457752(this, var4, var3)));
                        ArrayList var19 = Lists.newArrayList(var16);

                        for (AchievementStat var11 : var16) {
                            AchievementStat var12 = var11;
                            boolean var13 = false;

                            while (var12 != null) {
                                if (var12 == var3) {
                                    var13 = true;
                                }

                                var12 = var12.parent;
                            }

                            if (!var13) {
                                for (AchievementStat var23 = var11; var23 != null; var23 = var23.parent) {
                                    var19.remove(var11);
                                }
                            }
                        }

                        for (AchievementStat var22 : var19) {
                            var4.clearStat(var22);
                        }
                    }
                }

                if (var5) {
                    var4.incrementStat(var3);
                    sendSuccess(var1, this, "commands.achievement.give.success.one", var4.getName(), var3.getNameForChat());
                } else if (var6) {
                    var4.clearStat(var3);
                    sendSuccess(var1, this, "commands.achievement.take.success.one", var3.getNameForChat(), var4.getName());
                }
            }
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, "give", "take");
        }

        if (var2.length != 2) {
            return var2.length == 3 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
        }

        ArrayList var4 = Lists.newArrayList();

        for (Stat var6 : Stats.ALL) {
            var4.add(var6.key);
        }

        return suggestMatching(var2, var4);
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 2;
    }
}

