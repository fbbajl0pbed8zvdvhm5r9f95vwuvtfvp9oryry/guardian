package net.minecraft.server;

import java.util.concurrent.Callable;

class EntityMap__87668808 implements Callable<String> {
    EntityMap__87668808(EntityMap var1, int var2) {
        this.f_22774015 = var1;
        this.f_58856910 = var2;
    }

    public String call() {
        String var1 = "Once per " + this.f_58856910 + " ticks";
        if (this.f_58856910 == Integer.MAX_VALUE) {
            var1 = "Maximum (" + var1 + ")";
        }

        return var1;
    }
}

