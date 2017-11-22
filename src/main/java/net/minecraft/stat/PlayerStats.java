package net.minecraft.stat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;

public class PlayerStats {
    protected final Object2IntMap<Stat<?>> stats = Object2IntMaps.synchronize(new Object2IntOpenHashMap<>());

    public PlayerStats() {
        this.stats.defaultReturnValue(0);
    }

    public void increment(PlayerEntity playerEntity, Stat<?> stat, int i) {
        this.set(playerEntity, stat, this.get(stat) + i);
    }

    public void set(PlayerEntity playerEntity, Stat<?> stat, int i) {
        this.stats.put(stat, i);
    }

    @Environment(EnvType.CLIENT)
    public <T> int get(StatType<T> statType, T object) {
        return statType.contains(object) ? this.get(statType.get(object)) : 0;
    }

    public int get(Stat<?> stat) {
        return this.stats.getInt(stat);
    }
}

