package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_2406 {
    private final int field_10737;
    private boolean field_10738 = false;

    public class_2406(int var1) {
        this.field_10737 = var1;
    }

    public void method_9859() {
        this.method_9860(false);
    }

    public void method_9861() {
        this.method_9860(true);
    }

    public void method_9860(boolean var1) {
        if (var1 != this.field_10738) {
            this.field_10738 = var1;
            if (var1) {
                GL11.glEnable(this.field_10737);
            } else {
                GL11.glDisable(this.field_10737);
            }
        }
    }
}

