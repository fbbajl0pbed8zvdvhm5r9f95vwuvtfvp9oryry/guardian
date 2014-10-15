package net.minecraft.server.command;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_4629;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;

public class AchievementCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "achievement";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.achievement.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.achievement.usage");
        }

        Stat var3 = Stats.getAStat(var2[1]);
        if (var3 == null && !var2[1].equals("*")) {
            throw new CommandException("commands.achievement.unknownAchievement", var2[1]);
        }

        ServerPlayerEntity var4 = var2.length >= 3 ? getPlayer(var1, var2[2]) : getAsPlayer(var1);
        boolean var5 = var2[0].equalsIgnoreCase("give");
        boolean var6 = var2[0].equalsIgnoreCase("take");
        if (var5 || var6) {
            if (var3 == null) {
                if (var5) {
                    for (Achievement var17 : AchievementsAndCriterions.ACHIEVEMENTS) {
                        var4.incrementStat(var17);
                    }

                    run(var1, this, "commands.achievement.give.success.all", var4.getTranslationKey());
                } else if (var6) {
                    for (Achievement var18 : Lists.reverse(AchievementsAndCriterions.ACHIEVEMENTS)) {
                        var4.method_11238(var18);
                    }

                    run(var1, this, "commands.achievement.take.success.all", var4.getTranslationKey());
                }
            } else {
                if (var3 instanceof Achievement) {
                    Achievement var7 = (Achievement)var3;
                    if (var5) {
                        if (var4.getStatHandler().hasAchievement(var7)) {
                            throw new CommandException("commands.achievement.alreadyHave", var4.getTranslationKey(), var3.method_8281());
                        }

                        ArrayList var8 = Lists.newArrayList();

                        while (var7.parent != null && !var4.getStatHandler().hasAchievement(var7.parent)) {
                            var8.add(var7.parent);
                            var7 = var7.parent;
                        }

                        for (Achievement var10 : Lists.reverse(var8)) {
                            var4.incrementStat(var10);
                        }
                    } else if (var6) {
                        if (!var4.getStatHandler().hasAchievement(var7)) {
                            throw new CommandException("commands.achievement.dontHave", var4.getTranslationKey(), var3.method_8281());
                        }

                        ArrayList var16 = Lists.newArrayList(
                            Iterators.filter(AchievementsAndCriterions.ACHIEVEMENTS.iterator(), new class_4629(this, var4, var3))
                        );
                        ArrayList var19 = Lists.newArrayList(var16);

                        for (Achievement var11 : var16) {
                            Achievement var12 = var11;
                            boolean var13 = false;

                            while (var12 != null) {
                                if (var12 == var3) {
                                    var13 = true;
                                }

                                var12 = var12.parent;
                            }

                            if (!var13) {
                                for (Achievement var23 = var11; var23 != null; var23 = var23.parent) {
                                    var19.remove(var11);
                                }
                            }
                        }

                        for (Achievement var22 : var19) {
                            var4.method_11238(var22);
                        }
                    }
                }

                if (var5) {
                    var4.incrementStat(var3);
                    run(var1, this, "commands.achievement.give.success.one", var4.getTranslationKey(), var3.method_8281());
                } else if (var6) {
                    var4.method_11238(var3);
                    run(var1, this, "commands.achievement.take.success.one", var3.method_8281(), var4.getTranslationKey());
                }
            }
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, "give", "take");
        }

        if (var2.length != 2) {
            return var2.length == 3 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
        }

        ArrayList var4 = Lists.newArrayList();

        for (Stat var6 : Stats.ALL) {
            var4.add(var6.name);
        }

        return method_10708(var2, var4);
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 2;
    }
}

