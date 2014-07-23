package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stat;
import net.minecraft.stat.achievement.AchievementStat;

class AchievementCommand__94457752 implements Predicate {
    AchievementCommand__94457752(AchievementCommand var1, ServerPlayerEntity var2, Stat var3) {
        this.f_45967141 = var1;
        this.f_11737476 = var2;
        this.f_45704245 = var3;
    }

    public boolean apply(AchievementStat var1) {
        return this.f_11737476.getStats().hasAchievement(var1) && var1 != this.f_45704245;
    }
}

