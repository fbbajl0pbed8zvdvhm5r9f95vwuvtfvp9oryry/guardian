package net.minecraft.stats;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Player;

public class StatsCounter {
    protected final Object2IntMap<Stat<?>> stats = Object2IntMaps.synchronize(new Object2IntOpenHashMap<>());

    public StatsCounter() {
        this.stats.defaultReturnValue(0);
    }

    public void increment(Player player, Stat<?> stat, int amount) {
        int i = (int)Math.min((long)this.getValue(stat) + amount, 2147483647L);
        this.setValue(player, stat, i);
    }

    /**
     * Triggers the logging of an achievement and attempts to announce to server
     */
    public void setValue(Player player, Stat<?> stat, int value) {
        this.stats.put(stat, value);
    }

    @Environment(EnvType.CLIENT)
    public <T> int getValue(StatType<T> type, T object) {
        return type.contains(object) ? this.getValue(type.get(object)) : 0;
    }

    /**
     * Reads the given stat and returns its value as an int.
     */
    public int getValue(Stat<?> stat) {
        return this.stats.getInt(stat);
    }
}

