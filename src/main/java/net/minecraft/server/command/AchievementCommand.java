package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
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
        if (var2.length >= 2) {
            Stat var3 = Stats.getAStat(var2[1]);
            if (var3 == null && !var2[1].equals("*")) {
                throw new CommandException("commands.achievement.unknownAchievement", var2[1]);
            }

            ServerPlayerEntity var4;
            if (var2.length >= 3) {
                var4 = getPlayer(var1, var2[2]);
            } else {
                var4 = getAsPlayer(var1);
            }

            if (var2[0].equalsIgnoreCase("give")) {
                if (var3 == null) {
                    for (Achievement var6 : AchievementsAndCriterions.ACHIEVEMENTS) {
                        var4.incrementStat(var6);
                    }

                    method_2890(var1, "commands.achievement.give.success.all", var4.getTranslationKey());
                } else {
                    if (var3 instanceof Achievement) {
                        Achievement var9 = (Achievement)var3;
                        ArrayList var10 = Lists.newArrayList();

                        while (var9.parent != null && !var4.getStatHandler().hasAchievement(var9.parent)) {
                            var10.add(var9.parent);
                            var9 = var9.parent;
                        }

                        for (Achievement var8 : Lists.reverse(var10)) {
                            var4.incrementStat(var8);
                        }
                    }

                    var4.incrementStat(var3);
                    method_2890(var1, "commands.achievement.give.success.one", var4.getTranslationKey(), var3.method_8281());
                }

                return;
            }
        }

        throw new IncorrectUsageException("commands.achievement.usage");
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, "give");
        }

        if (var2.length != 2) {
            return var2.length == 3 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
        }

        ArrayList var3 = Lists.newArrayList();

        for (Stat var5 : Stats.ALL) {
            var3.add(var5.name);
        }

        return method_2893(var2, var3);
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 2;
    }
}

