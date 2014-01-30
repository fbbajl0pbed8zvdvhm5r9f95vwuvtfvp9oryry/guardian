package net.minecraft.server.command;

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
        if (var2.length >= 2) {
            Stat var3 = Stats.byKey(var2[1]);
            if (var3 == null && !var2[1].equals("*")) {
                throw new CommandException("commands.achievement.unknownAchievement", var2[1]);
            }

            ServerPlayerEntity var4;
            if (var2.length >= 3) {
                var4 = parsePlayer(var1, var2[2]);
            } else {
                var4 = asPlayer(var1);
            }

            if (var2[0].equalsIgnoreCase("give")) {
                if (var3 == null) {
                    for (AchievementStat var6 : Achievements.ALL) {
                        var4.incrementStat(var6);
                    }

                    sendSuccess(var1, this, "commands.achievement.give.success.all", var4.getName());
                } else {
                    if (var3 instanceof AchievementStat) {
                        AchievementStat var9 = (AchievementStat)var3;
                        ArrayList var10 = Lists.newArrayList();

                        while (var9.parent != null && !var4.getStats().hasAchievement(var9.parent)) {
                            var10.add(var9.parent);
                            var9 = var9.parent;
                        }

                        for (AchievementStat var8 : Lists.reverse(var10)) {
                            var4.incrementStat(var8);
                        }
                    }

                    var4.incrementStat(var3);
                    sendSuccess(var1, this, "commands.achievement.give.success.one", var4.getName(), var3.getNameForChat());
                }

                return;
            }
        }

        throw new IncorrectUsageException("commands.achievement.usage");
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, "give");
        }

        if (var2.length != 2) {
            return var2.length == 3 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
        }

        ArrayList var3 = Lists.newArrayList();

        for (Stat var5 : Stats.ALL) {
            var3.add(var5.key);
        }

        return suggestMatching(var2, var3);
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 2;
    }
}

