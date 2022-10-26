package com.mojang.math;

import java.util.Arrays;
import net.minecraft.Util;
import org.joml.Matrix3f;

public enum SymmetricGroup3 {
    P123(0, 1, 2),
    P213(1, 0, 2),
    P132(0, 2, 1),
    P231(1, 2, 0),
    P312(2, 0, 1),
    P321(2, 1, 0);

    private final int[] permutation;
    private final Matrix3f transformation;
    private static final int ORDER = 3;
    private static final SymmetricGroup3[][] cayleyTable = (SymmetricGroup3[][])Util.make(new SymmetricGroup3[values().length][values().length], (symmetricGroup3s) -> {
        SymmetricGroup3[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            SymmetricGroup3 symmetricGroup3 = var1[var3];
            SymmetricGroup3[] var5 = values();
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                SymmetricGroup3 symmetricGroup32 = var5[var7];
                int[] is = new int[3];

                for(int i = 0; i < 3; ++i) {
                    is[i] = symmetricGroup3.permutation[symmetricGroup32.permutation[i]];
                }

                SymmetricGroup3 symmetricGroup33 = (SymmetricGroup3)Arrays.stream(values()).filter((symmetricGroup3x) -> {
                    return Arrays.equals(symmetricGroup3x.permutation, is);
                }).findFirst().get();
                symmetricGroup3s[symmetricGroup3.ordinal()][symmetricGroup32.ordinal()] = symmetricGroup33;
            }
        }

    });

    private SymmetricGroup3(int i, int j, int k) {
        this.permutation = new int[]{i, j, k};
        this.transformation = new Matrix3f();
        this.transformation.set(this.permutation(0), 0, 1.0F);
        this.transformation.set(this.permutation(1), 1, 1.0F);
        this.transformation.set(this.permutation(2), 2, 1.0F);
    }

    public SymmetricGroup3 compose(SymmetricGroup3 symmetricGroup3) {
        return cayleyTable[this.ordinal()][symmetricGroup3.ordinal()];
    }

    public int permutation(int i) {
        return this.permutation[i];
    }

    public Matrix3f transformation() {
        return this.transformation;
    }
}

