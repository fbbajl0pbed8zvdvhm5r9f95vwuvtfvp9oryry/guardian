package net.minecraft.util;

import java.util.Random;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RandomVectorGenerator {
    private static Vec3d field_3660 = new Vec3d(0.0, 0.0, 0.0);

    public static Vec3d method_2799(PathAwareEntity var0, int var1, int var2) {
        return method_2802(var0, var1, var2, null);
    }

    public static Vec3d method_2800(PathAwareEntity var0, int var1, int var2, Vec3d var3) {
        field_3660 = var3.subtract(var0.x, var0.y, var0.z);
        return method_2802(var0, var1, var2, field_3660);
    }

    public static Vec3d method_2801(PathAwareEntity var0, int var1, int var2, Vec3d var3) {
        field_3660 = new Vec3d(var0.x, var0.y, var0.z).subtract(var3);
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
            double var11 = var0.getPositionTarget().squaredDistanceTo(MathHelper.floor(var0.x), MathHelper.floor(var0.y), MathHelper.floor(var0.z)) + 4.0;
            double var13 = var0.getPositionTargetRange() + var1;
            var10 = var11 < var13 * var13;
        } else {
            var10 = false;
        }

        for (int var17 = 0; var17 < 10; var17++) {
            int var12 = var4.nextInt(2 * var1 + 1) - var1;
            int var19 = var4.nextInt(2 * var2 + 1) - var2;
            int var14 = var4.nextInt(2 * var1 + 1) - var1;
            if (var3 == null || !(var12 * var3.x + var14 * var3.z < 0.0)) {
                if (var0.hasPositionTarget() && var1 > 1) {
                    BlockPos var15 = var0.getPositionTarget();
                    if (var0.x > var15.getX()) {
                        var12 -= var4.nextInt(var1 / 2);
                    } else {
                        var12 += var4.nextInt(var1 / 2);
                    }

                    if (var0.z > var15.getZ()) {
                        var14 -= var4.nextInt(var1 / 2);
                    } else {
                        var14 += var4.nextInt(var1 / 2);
                    }
                }

                var12 += MathHelper.floor(var0.x);
                var19 += MathHelper.floor(var0.y);
                var14 += MathHelper.floor(var0.z);
                BlockPos var22 = new BlockPos(var12, var19, var14);
                if (!var10 || var0.isInWalkTargetRange(var22)) {
                    float var16 = var0.getPathfindingFavor(var22);
                    if (var16 > var9) {
                        var9 = var16;
                        var6 = var12;
                        var7 = var19;
                        var8 = var14;
                        var5 = true;
                    }
                }
            }
        }

        return var5 ? new Vec3d(var6, var7, var8) : null;
    }
}

