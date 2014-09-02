package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.World;

class class_4606 implements Callable {
    class_4606(World var1) {
        this.field_4563 = var1;
    }

    public String call() {
        return this.field_4563.playerEntities.size() + " total; " + this.field_4563.playerEntities.toString();
    }
}

