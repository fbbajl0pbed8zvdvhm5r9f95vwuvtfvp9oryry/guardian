package net.minecraft;

import com.google.common.base.Predicate;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.server.MinecraftServer;

final class class_4601 implements Predicate {
    class_4601(Map var1) {
        this.field_11880 = var1;
    }

    public boolean apply(Entity var1) {
        Scoreboard var2 = MinecraftServer.getServer().getWorld(0).getScoreboard();

        for (Entry var4 : this.field_11880.entrySet()) {
            String var5 = (String)var4.getKey();
            boolean var6 = false;
            if (var5.endsWith("_min") && var5.length() > 4) {
                var6 = true;
                var5 = var5.substring(0, var5.length() - 4);
            }

            ScoreboardObjective var7 = var2.getNullableObjective(var5);
            if (var7 == null) {
                return false;
            }

            String var8 = var1 instanceof ServerPlayerEntity ? var1.getTranslationKey() : var1.getUuid().toString();
            if (!var2.playerHasObjective(var8, var7)) {
                return false;
            }

            ScoreboardPlayerScore var9 = var2.getPlayerScore(var8, var7);
            int var10 = var9.getScore();
            if (var10 < (Integer)var4.getValue() && var6) {
                return false;
            }

            if (var10 > (Integer)var4.getValue() && !var6) {
                return false;
            }
        }

        return true;
    }
}

