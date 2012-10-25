package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.World;

class class_5117 implements Callable {
    class_5117(World var1) {
        this.field_23099 = var1;
    }

    public String call() {
        return this.field_23099.playerEntities.size() + " total; " + this.field_23099.playerEntities.toString();
    }
}

