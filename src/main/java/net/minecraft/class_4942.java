package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.entity.EntityTracker;

class class_4942 implements Callable {
    class_4942(EntityTracker var1, int var2) {
        this.field_6083 = var1;
        this.field_6082 = var2;
    }

    public String call() {
        String var1 = "Once per " + this.field_6082 + " ticks";
        if (this.field_6082 == Integer.MAX_VALUE) {
            var1 = "Maximum (" + var1 + ")";
        }

        return var1;
    }
}

