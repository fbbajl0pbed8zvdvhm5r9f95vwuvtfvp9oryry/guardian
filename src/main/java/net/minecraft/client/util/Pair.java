package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Pair {
    private final Object left;
    private final Object right;

    protected Pair(Object var1, Object var2) {
        this.left = var1;
        this.right = var2;
    }

    public static Pair of(Object var0, Object var1) {
        return new Pair(var0, var1);
    }

    public Object getLeft() {
        return this.left;
    }

    public Object getRight() {
        return this.right;
    }
}

