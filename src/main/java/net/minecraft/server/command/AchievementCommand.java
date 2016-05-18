package net.minecraft.server.command;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.achievement.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.achievement.usage");
        }

        final Stat stat = Stats.byKey(strings[1]);
        if ((stat != null || "*".equals(strings[1])) && (stat == null || stat.isAchievement())) {
            final ServerPlayerEntity serverPlayerEntity = strings.length >= 3
                ? parsePlayer(minecraftServer, commandSource, strings[2])
                : asPlayer(commandSource);
            boolean bl = "give".equalsIgnoreCase(strings[0]);
            boolean bl2 = "take".equalsIgnoreCase(strings[0]);
            if (bl || bl2) {
                if (stat == null) {
                    if (bl) {
                        for (AchievementStat achievementStat : Achievements.ALL) {
                            serverPlayerEntity.incrementStat(achievementStat);
                        }

                        sendSuccess(commandSource, this, "commands.achievement.give.success.all", serverPlayerEntity.getName());
                    } else if (bl2) {
                        for (AchievementStat achievementStat2 : Lists.reverse(Achievements.ALL)) {
                            serverPlayerEntity.clearStat(achievementStat2);
                        }

                        sendSuccess(commandSource, this, "commands.achievement.take.success.all", serverPlayerEntity.getName());
                    }
                } else {
                    if (stat instanceof AchievementStat) {
                        AchievementStat achievementStat3 = (AchievementStat)stat;
                        if (bl) {
                            if (serverPlayerEntity.getStats().hasAchievement(achievementStat3)) {
                                throw new CommandException("commands.achievement.alreadyHave", serverPlayerEntity.getName(), stat.getNameForChat());
                            }

                            List<AchievementStat> list = Lists.newArrayList();

                            while (achievementStat3.parent != null && !serverPlayerEntity.getStats().hasAchievement(achievementStat3.parent)) {
                                list.add(achievementStat3.parent);
                                achievementStat3 = achievementStat3.parent;
                            }

                            for (AchievementStat achievementStat4 : Lists.reverse(list)) {
                                serverPlayerEntity.incrementStat(achievementStat4);
                            }
                        } else if (bl2) {
                            if (!serverPlayerEntity.getStats().hasAchievement(achievementStat3)) {
                                throw new CommandException("commands.achievement.dontHave", serverPlayerEntity.getName(), stat.getNameForChat());
                            }

                            List<AchievementStat> list2 = Lists.newArrayList(Iterators.filter(Achievements.ALL.iterator(), new Predicate<AchievementStat>() {
                                public boolean apply(@Nullable AchievementStat achievementStat) {
                                    return serverPlayerEntity.getStats().hasAchievement(achievementStat) && achievementStat != stat;
                                }
                            }));
                            List<AchievementStat> list3 = Lists.newArrayList(list2);

                            for (AchievementStat achievementStat5 : list2) {
                                AchievementStat achievementStat6 = achievementStat5;
                                boolean bl3 = false;

                                while (achievementStat6 != null) {
                                    if (achievementStat6 == stat) {
                                        bl3 = true;
                                    }

                                    achievementStat6 = achievementStat6.parent;
                                }

                                if (!bl3) {
                                    for (AchievementStat var24 = achievementStat5; var24 != null; var24 = var24.parent) {
                                        list3.remove(achievementStat5);
                                    }
                                }
                            }

                            for (AchievementStat achievementStat7 : list3) {
                                serverPlayerEntity.clearStat(achievementStat7);
                            }
                        }
                    }

                    if (bl) {
                        serverPlayerEntity.incrementStat(stat);
                        sendSuccess(commandSource, this, "commands.achievement.give.success.one", serverPlayerEntity.getName(), stat.getNameForChat());
                    } else if (bl2) {
                        serverPlayerEntity.clearStat(stat);
                        sendSuccess(commandSource, this, "commands.achievement.take.success.one", stat.getNameForChat(), serverPlayerEntity.getName());
                    }
                }
            }
        } else {
            throw new CommandException("commands.achievement.unknownAchievement", strings[1]);
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "give", "take");
        }

        if (strings.length != 2) {
            return strings.length == 3 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
        }

        List<String> list = Lists.newArrayList();

        for (Stat stat : Achievements.ALL) {
            list.add(stat.key);
        }

        return suggestMatching(strings, list);
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 2;
    }
}

