package net.minecraft.client.render;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BufferElementComparator implements Comparator {
    private float x;
    private float y;
    private float z;
    private int[] buffer;

    public BufferElementComparator(int[] var1, float var2, float var3, float var4) {
        this.buffer = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    public int compare(Integer var1, Integer var2) {
        float var3 = Float.intBitsToFloat(this.buffer[var1]) - this.x;
        float var4 = Float.intBitsToFloat(this.buffer[var1 + 1]) - this.y;
        float var5 = Float.intBitsToFloat(this.buffer[var1 + 2]) - this.z;
        float var6 = Float.intBitsToFloat(this.buffer[var1 + 8]) - this.x;
        float var7 = Float.intBitsToFloat(this.buffer[var1 + 9]) - this.y;
        float var8 = Float.intBitsToFloat(this.buffer[var1 + 10]) - this.z;
        float var9 = Float.intBitsToFloat(this.buffer[var1 + 16]) - this.x;
        float var10 = Float.intBitsToFloat(this.buffer[var1 + 17]) - this.y;
        float var11 = Float.intBitsToFloat(this.buffer[var1 + 18]) - this.z;
        float var12 = Float.intBitsToFloat(this.buffer[var1 + 24]) - this.x;
        float var13 = Float.intBitsToFloat(this.buffer[var1 + 25]) - this.y;
        float var14 = Float.intBitsToFloat(this.buffer[var1 + 26]) - this.z;
        float var15 = Float.intBitsToFloat(this.buffer[var2]) - this.x;
        float var16 = Float.intBitsToFloat(this.buffer[var2 + 1]) - this.y;
        float var17 = Float.intBitsToFloat(this.buffer[var2 + 2]) - this.z;
        float var18 = Float.intBitsToFloat(this.buffer[var2 + 8]) - this.x;
        float var19 = Float.intBitsToFloat(this.buffer[var2 + 9]) - this.y;
        float var20 = Float.intBitsToFloat(this.buffer[var2 + 10]) - this.z;
        float var21 = Float.intBitsToFloat(this.buffer[var2 + 16]) - this.x;
        float var22 = Float.intBitsToFloat(this.buffer[var2 + 17]) - this.y;
        float var23 = Float.intBitsToFloat(this.buffer[var2 + 18]) - this.z;
        float var24 = Float.intBitsToFloat(this.buffer[var2 + 24]) - this.x;
        float var25 = Float.intBitsToFloat(this.buffer[var2 + 25]) - this.y;
        float var26 = Float.intBitsToFloat(this.buffer[var2 + 26]) - this.z;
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

