package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Pair<A, B> {
    private final A left;
    private final B right;

    protected Pair(A var1, B var2) {
        this.left = (A)var1;
        this.right = (B)var2;
    }

    public static <A, B> Pair<A, B> of(A var0, B var1) {
        return new Pair<>((A)var0, (B)var1);
    }

    public String m_98728723(String var1) {
        return String.format("%s%s%s", this.left, var1, this.right);
    }
}

