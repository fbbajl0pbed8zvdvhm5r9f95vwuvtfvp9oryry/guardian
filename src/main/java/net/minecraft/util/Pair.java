package net.minecraft.util;

public class Pair<A, B> {
    private A left;
    private B right;

    public Pair(A var1, B var2) {
        this.left = (A)var1;
        this.right = (B)var2;
    }

    public A getLeft() {
        return this.left;
    }

    public B getRight() {
        return this.right;
    }
}

