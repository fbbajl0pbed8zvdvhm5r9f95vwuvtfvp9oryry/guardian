package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.advancement.Achievement;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.command.AchievementCommand;
import net.minecraft.stat.Stat;

class class_4629 implements Predicate {
    class_4629(AchievementCommand var1, ServerPlayerEntity var2, Stat var3) {
        this.field_11892 = var1;
        this.field_11890 = var2;
        this.field_11891 = var3;
    }

    public boolean apply(Achievement var1) {
        return this.field_11890.getStatHandler().hasAchievement(var1) && var1 != this.field_11891;
    }
}

