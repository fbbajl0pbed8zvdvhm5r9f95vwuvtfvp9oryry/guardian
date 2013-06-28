package net.minecraft.util;

import java.util.Random;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RandomVectorGenerator {
    private static Vec3d field_3660 = Vec3d.fromXYZ(0.0, 0.0, 0.0);

    public static Vec3d method_2799(PathAwareEntity var0, int var1, int var2) {
        return method_2802(var0, var1, var2, null);
    }

    public static Vec3d method_2800(PathAwareEntity var0, int var1, int var2, Vec3d var3) {
        field_3660.x = var3.x - var0.x;
        field_3660.y = var3.y - var0.y;
        field_3660.z = var3.z - var0.z;
        return method_2802(var0, var1, var2, field_3660);
    }

    public static Vec3d method_2801(PathAwareEntity var0, int var1, int var2, Vec3d var3) {
        field_3660.x = var0.x - var3.x;
        field_3660.y = var0.y - var3.y;
        field_3660.z = var0.z - var3.z;
        return method_2802(var0, var1, var2, field_3660);
    }

    private static Vec3d method_2802(PathAwareEntity var0, int var1, int var2, Vec3d var3) {
        Random var4 = var0.getRandom();
        boolean var5 = false;
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;
        float var9 = -99999.0F;
        boolean var10;
        if (var0.hasPositionTarget()) {
            double var11 = var0.method_6171().squaredDistanceTo(MathHelper.floor(var0.x), MathHelper.floor(var0.y), MathHelper.floor(var0.z)) + 4.0F;
            double var13 = var0.getPositionTargetRange() + var1;
            var10 = var11 < var13 * var13;
        } else {
            var10 = false;
        }

        for (int var16 = 0; var16 < 10; var16++) {
            int var12 = var4.nextInt(2 * var1) - var1;
            int var18 = var4.nextInt(2 * var2) - var2;
            int var14 = var4.nextInt(2 * var1) - var1;
            if (var3 == null || !(var12 * var3.x + var14 * var3.z < 0.0)) {
                var12 += MathHelper.floor(var0.x);
                var18 += MathHelper.floor(var0.y);
                var14 += MathHelper.floor(var0.z);
                if (!var10 || var0.method_6168(var12, var18, var14)) {
                    float var15 = var0.method_2683(var12, var18, var14);
                    if (var15 > var9) {
                        var9 = var15;
                        var6 = var12;
                        var7 = var18;
                        var8 = var14;
                        var5 = true;
                    }
                }
            }
        }

        return var5 ? var0.world.getVectorPool().getOrCreate(var6, var7, var8) : null;
    }
}

