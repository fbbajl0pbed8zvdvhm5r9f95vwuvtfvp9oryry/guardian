package net.minecraft.stat;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.achievement.AchievementStat;

public class PlayerStats {
    protected final Map<Stat, StatCounter> counters = Maps.newConcurrentMap();

    public boolean hasAchievement(AchievementStat achievementStat) {
        return this.get((Stat)achievementStat) > 0;
    }

    public boolean hasParentAchievement(AchievementStat achievementStat) {
        return achievementStat.parent == null || this.hasAchievement(achievementStat.parent);
    }

    @Environment(EnvType.CLIENT)
    public int get(AchievementStat achievementStat) {
        if (this.hasAchievement(achievementStat)) {
            return 0;
        }

        int i = 0;

        for (AchievementStat achievementStat2 = achievementStat.parent; achievementStat2 != null && !this.hasAchievement(achievementStat2); i++) {
            achievementStat2 = achievementStat2.parent;
        }

        return i;
    }

    public void increment(PlayerEntity playerEntity, Stat stat, int i) {
        if (!stat.isAchievement() || this.hasParentAchievement((AchievementStat)stat)) {
            this.set(playerEntity, stat, this.get(stat) + i);
        }
    }

    public void set(PlayerEntity playerEntity, Stat stat, int i) {
        StatCounter statCounter = this.counters.get(stat);
        if (statCounter == null) {
            statCounter = new StatCounter();
            this.counters.put(stat, statCounter);
        }

        statCounter.setValue(i);
    }

    public int get(Stat stat) {
        StatCounter statCounter = this.counters.get(stat);
        return statCounter == null ? 0 : statCounter.getValue();
    }

    public <T extends StatProgress> T getProgress(Stat stat) {
        StatCounter statCounter = this.counters.get(stat);
        return statCounter != null ? statCounter.getProgress() : null;
    }

    public <T extends StatProgress> T setProgress(Stat stat, T statProgress) {
        StatCounter statCounter = this.counters.get(stat);
        if (statCounter == null) {
            statCounter = new StatCounter();
            this.counters.put(stat, statCounter);
        }

        statCounter.setProgress(statProgress);
        return statProgress;
    }
}

