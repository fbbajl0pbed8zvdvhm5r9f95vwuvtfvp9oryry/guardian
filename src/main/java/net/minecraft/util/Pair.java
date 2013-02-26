package net.minecraft.util;

public class Pair {
    private Object left;
    private Object right;

    public Pair(Object var1, Object var2) {
        this.left = var1;
        this.right = var2;
    }

    public Object getLeft() {
        return this.left;
    }

    public Object getRight() {
        return this.right;
    }
}

