package net.minecraft.stat;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.entity.living.player.PlayerEntity;

public class PlayerStats {
    protected final Map<Stat, StatCounter> counters = Maps.newConcurrentMap();

    public void increment(PlayerEntity playerEntity, Stat stat, int i) {
        this.set(playerEntity, stat, this.get(stat) + i);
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
}

