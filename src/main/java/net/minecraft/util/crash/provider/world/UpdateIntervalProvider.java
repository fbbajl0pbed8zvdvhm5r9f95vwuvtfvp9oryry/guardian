package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.entity.EntityTracker;

class UpdateIntervalProvider implements Callable {
    UpdateIntervalProvider(EntityTracker var1, int var2) {
        this.entityTracker = var1;
        this.ticks = var2;
    }

    public String call() {
        String var1 = "Once per " + this.ticks + " ticks";
        if (this.ticks == Integer.MAX_VALUE) {
            var1 = "Maximum (" + var1 + ")";
        }

        return var1;
    }
}

