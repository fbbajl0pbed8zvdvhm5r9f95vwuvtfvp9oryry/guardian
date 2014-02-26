package net.minecraft.stat;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.JsonElementProvider;
import net.minecraft.util.JsonIntSerializable;

public class StatHandler {
    protected final Map stats = Maps.newConcurrentMap();

    public boolean hasAchievement(Achievement var1) {
        return this.getStatLevel(var1) > 0;
    }

    public boolean hasParentAchievement(Achievement var1) {
        return var1.parent == null || this.hasAchievement(var1.parent);
    }

    @Environment(EnvType.CLIENT)
    public int getAchievementDepth(Achievement var1) {
        if (this.hasAchievement(var1)) {
            return 0;
        }

        int var2 = 0;

        for (Achievement var3 = var1.parent; var3 != null && !this.hasAchievement(var3); var2++) {
            var3 = var3.parent;
        }

        return var2;
    }

    public void addStatLevel(PlayerEntity var1, Stat var2, int var3) {
        if (!var2.isAchievement() || this.hasParentAchievement((Achievement)var2)) {
            this.setStatLevel(var1, var2, this.getStatLevel(var2) + var3);
        }
    }

    public void setStatLevel(PlayerEntity var1, Stat var2, int var3) {
        JsonIntSerializable var4 = (JsonIntSerializable)this.stats.get(var2);
        if (var4 == null) {
            var4 = new JsonIntSerializable();
            this.stats.put(var2, var4);
        }

        var4.setValue(var3);
    }

    public int getStatLevel(Stat var1) {
        JsonIntSerializable var2 = (JsonIntSerializable)this.stats.get(var1);
        return var2 == null ? 0 : var2.getValue();
    }

    public JsonElementProvider getStat(Stat var1) {
        JsonIntSerializable var2 = (JsonIntSerializable)this.stats.get(var1);
        return var2 != null ? var2.getJsonElementProvider() : null;
    }

    public JsonElementProvider setStat(Stat var1, JsonElementProvider var2) {
        JsonIntSerializable var3 = (JsonIntSerializable)this.stats.get(var1);
        if (var3 == null) {
            var3 = new JsonIntSerializable();
            this.stats.put(var1, var3);
        }

        var3.setJsonElementProvider(var2);
        return var2;
    }
}

