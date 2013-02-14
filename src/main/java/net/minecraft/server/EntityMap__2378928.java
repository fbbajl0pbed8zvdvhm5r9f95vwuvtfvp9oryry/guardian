package net.minecraft.server;

import java.util.concurrent.Callable;

class EntityMap__2378928 implements Callable<String> {
    EntityMap__2378928(EntityMap var1, int var2) {
        this.f_3942924 = var1;
        this.f_0723260 = var2;
    }

    public String call() {
        String var1 = "Once per " + this.f_0723260 + " ticks";
        if (this.f_0723260 == Integer.MAX_VALUE) {
            var1 = "Maximum (" + var1 + ")";
        }

        return var1;
    }
}

