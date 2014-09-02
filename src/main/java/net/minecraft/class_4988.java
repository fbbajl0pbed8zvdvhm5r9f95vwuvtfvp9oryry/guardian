package net.minecraft;

import java.nio.FloatBuffer;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_4988 implements Comparator {
    private float field_22415;
    private float field_22416;
    private float field_22417;
    private FloatBuffer field_22418;
    private int field_22419;

    public class_4988(FloatBuffer var1, float var2, float var3, float var4, int var5) {
        this.field_22418 = var1;
        this.field_22415 = var2;
        this.field_22416 = var3;
        this.field_22417 = var4;
        this.field_22419 = var5;
    }

    public int compare(Integer var1, Integer var2) {
        float var3 = this.field_22418.get(var1) - this.field_22415;
        float var4 = this.field_22418.get(var1 + 1) - this.field_22416;
        float var5 = this.field_22418.get(var1 + 2) - this.field_22417;
        float var6 = this.field_22418.get(var1 + this.field_22419 + 0) - this.field_22415;
        float var7 = this.field_22418.get(var1 + this.field_22419 + 1) - this.field_22416;
        float var8 = this.field_22418.get(var1 + this.field_22419 + 2) - this.field_22417;
        float var9 = this.field_22418.get(var1 + this.field_22419 * 2 + 0) - this.field_22415;
        float var10 = this.field_22418.get(var1 + this.field_22419 * 2 + 1) - this.field_22416;
        float var11 = this.field_22418.get(var1 + this.field_22419 * 2 + 2) - this.field_22417;
        float var12 = this.field_22418.get(var1 + this.field_22419 * 3 + 0) - this.field_22415;
        float var13 = this.field_22418.get(var1 + this.field_22419 * 3 + 1) - this.field_22416;
        float var14 = this.field_22418.get(var1 + this.field_22419 * 3 + 2) - this.field_22417;
        float var15 = this.field_22418.get(var2) - this.field_22415;
        float var16 = this.field_22418.get(var2 + 1) - this.field_22416;
        float var17 = this.field_22418.get(var2 + 2) - this.field_22417;
        float var18 = this.field_22418.get(var2 + this.field_22419 + 0) - this.field_22415;
        float var19 = this.field_22418.get(var2 + this.field_22419 + 1) - this.field_22416;
        float var20 = this.field_22418.get(var2 + this.field_22419 + 2) - this.field_22417;
        float var21 = this.field_22418.get(var2 + this.field_22419 * 2 + 0) - this.field_22415;
        float var22 = this.field_22418.get(var2 + this.field_22419 * 2 + 1) - this.field_22416;
        float var23 = this.field_22418.get(var2 + this.field_22419 * 2 + 2) - this.field_22417;
        float var24 = this.field_22418.get(var2 + this.field_22419 * 3 + 0) - this.field_22415;
        float var25 = this.field_22418.get(var2 + this.field_22419 * 3 + 1) - this.field_22416;
        float var26 = this.field_22418.get(var2 + this.field_22419 * 3 + 2) - this.field_22417;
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

