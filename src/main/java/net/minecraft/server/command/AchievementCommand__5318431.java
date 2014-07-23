package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stat;
import net.minecraft.stat.achievement.AchievementStat;

class AchievementCommand__5318431 implements Predicate {
    AchievementCommand__5318431(AchievementCommand var1, ServerPlayerEntity var2, Stat var3) {
        this.f_9423761 = var1;
        this.f_6894407 = var2;
        this.f_2521906 = var3;
    }

    public boolean apply(AchievementStat var1) {
        return this.f_6894407.getStats().hasAchievement(var1) && var1 != this.f_2521906;
    }
}

