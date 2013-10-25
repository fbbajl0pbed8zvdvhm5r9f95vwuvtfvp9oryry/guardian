package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;

@Environment(EnvType.CLIENT)
class class_1882 implements Callable {
    class_1882(Sprite var1, int[][] var2) {
        this.field_8098 = var1;
        this.field_8097 = var2;
    }

    public String call() {
        StringBuilder var1 = new StringBuilder();

        for (int[] var5 : this.field_8097) {
            if (var1.length() > 0) {
                var1.append(", ");
            }

            var1.append(var5 == null ? "null" : var5.length);
        }

        return var1.toString();
    }
}

