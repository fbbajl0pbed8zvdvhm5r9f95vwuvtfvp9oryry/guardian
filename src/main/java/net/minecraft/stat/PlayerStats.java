package net.minecraft.stat;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.achievement.AchievementStat;

public class PlayerStats {
    protected final Map counters = Maps.newConcurrentMap();

    public boolean hasAchievement(AchievementStat var1) {
        return this.get((Stat)var1) > 0;
    }

    public boolean hasParentAchievement(AchievementStat var1) {
        return var1.parent == null || this.hasAchievement(var1.parent);
    }

    @Environment(EnvType.CLIENT)
    public int get(AchievementStat var1) {
        if (this.hasAchievement(var1)) {
            return 0;
        }

        int var2 = 0;

        for (AchievementStat var3 = var1.parent; var3 != null && !this.hasAchievement(var3); var2++) {
            var3 = var3.parent;
        }

        return var2;
    }

    public void increment(PlayerEntity var1, Stat var2, int var3) {
        if (!var2.isAchievement() || this.hasParentAchievement((AchievementStat)var2)) {
            this.set(var1, var2, this.get(var2) + var3);
        }
    }

    public void set(PlayerEntity var1, Stat var2, int var3) {
        StatCounter var4 = (StatCounter)this.counters.get(var2);
        if (var4 == null) {
            var4 = new StatCounter();
            this.counters.put(var2, var4);
        }

        var4.setValue(var3);
    }

    public int get(Stat var1) {
        StatCounter var2 = (StatCounter)this.counters.get(var1);
        return var2 == null ? 0 : var2.getValue();
    }

    public StatProgress getProgress(Stat var1) {
        StatCounter var2 = (StatCounter)this.counters.get(var1);
        return var2 != null ? var2.getProgress() : null;
    }

    public StatProgress setProgress(Stat var1, StatProgress var2) {
        StatCounter var3 = (StatCounter)this.counters.get(var1);
        if (var3 == null) {
            var3 = new StatCounter();
            this.counters.put(var1, var3);
        }

        var3.setProgress(var2);
        return var2;
    }
}

