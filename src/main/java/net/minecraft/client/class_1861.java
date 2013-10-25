package net.minecraft.client;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1861 implements Comparator {
    private float field_7977;
    private float field_7978;
    private float field_7979;
    private int[] field_7980;

    public class_1861(int[] var1, float var2, float var3, float var4) {
        this.field_7980 = var1;
        this.field_7977 = var2;
        this.field_7978 = var3;
        this.field_7979 = var4;
    }

    public int compare(Integer var1, Integer var2) {
        float var3 = Float.intBitsToFloat(this.field_7980[var1]) - this.field_7977;
        float var4 = Float.intBitsToFloat(this.field_7980[var1 + 1]) - this.field_7978;
        float var5 = Float.intBitsToFloat(this.field_7980[var1 + 2]) - this.field_7979;
        float var6 = Float.intBitsToFloat(this.field_7980[var1 + 8]) - this.field_7977;
        float var7 = Float.intBitsToFloat(this.field_7980[var1 + 9]) - this.field_7978;
        float var8 = Float.intBitsToFloat(this.field_7980[var1 + 10]) - this.field_7979;
        float var9 = Float.intBitsToFloat(this.field_7980[var1 + 16]) - this.field_7977;
        float var10 = Float.intBitsToFloat(this.field_7980[var1 + 17]) - this.field_7978;
        float var11 = Float.intBitsToFloat(this.field_7980[var1 + 18]) - this.field_7979;
        float var12 = Float.intBitsToFloat(this.field_7980[var1 + 24]) - this.field_7977;
        float var13 = Float.intBitsToFloat(this.field_7980[var1 + 25]) - this.field_7978;
        float var14 = Float.intBitsToFloat(this.field_7980[var1 + 26]) - this.field_7979;
        float var15 = Float.intBitsToFloat(this.field_7980[var2]) - this.field_7977;
        float var16 = Float.intBitsToFloat(this.field_7980[var2 + 1]) - this.field_7978;
        float var17 = Float.intBitsToFloat(this.field_7980[var2 + 2]) - this.field_7979;
        float var18 = Float.intBitsToFloat(this.field_7980[var2 + 8]) - this.field_7977;
        float var19 = Float.intBitsToFloat(this.field_7980[var2 + 9]) - this.field_7978;
        float var20 = Float.intBitsToFloat(this.field_7980[var2 + 10]) - this.field_7979;
        float var21 = Float.intBitsToFloat(this.field_7980[var2 + 16]) - this.field_7977;
        float var22 = Float.intBitsToFloat(this.field_7980[var2 + 17]) - this.field_7978;
        float var23 = Float.intBitsToFloat(this.field_7980[var2 + 18]) - this.field_7979;
        float var24 = Float.intBitsToFloat(this.field_7980[var2 + 24]) - this.field_7977;
        float var25 = Float.intBitsToFloat(this.field_7980[var2 + 25]) - this.field_7978;
        float var26 = Float.intBitsToFloat(this.field_7980[var2 + 26]) - this.field_7979;
        float var27 = (var3 + var6 + var9 + var12) * 0.25F;
        float var28 = (var4 + var7 + var10 + var13) * 0.25F;
        float var29 = (var5 + var8 + var11 + var14) * 0.25F;
        float var30 = (var15 + var18 + var21 + var24) * 0.25F;
        float var31 = (var16 + var19 + var22 + var25) * 0.25F;
        float var32 = (var17 + var20 + var23 + var26) * 0.25F;
        float var33 = var27 * var27 + var28 * var28 + var29 * var29;
        float var34 = var30 * var30 + var31 * var31 + var32 * var32;
        return Float.compare(var34, var33);
    }
}

