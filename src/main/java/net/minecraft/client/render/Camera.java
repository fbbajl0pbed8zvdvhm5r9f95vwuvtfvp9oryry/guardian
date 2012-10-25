package net.minecraft.client.render;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Camera {
    public static float field_887 = 0.0F;
    public static float field_888 = 0.0F;
    public static float field_889 = 0.0F;
    private static IntBuffer VIEWPORT = GlAllocationUtils.allocateIntBuffer(16);
    private static FloatBuffer MODEL_MATRIX = GlAllocationUtils.allocateFloatBuffer(16);
    private static FloatBuffer PROJECTION_MATRIX = GlAllocationUtils.allocateFloatBuffer(16);
    private static FloatBuffer OBJECT_POS = GlAllocationUtils.allocateFloatBuffer(3);
    public static float rotationX;
    public static float rotationXZ;
    public static float rotationZ;
    public static float rotationYZ;
    public static float rotationXY;

    public static void update(PlayerEntity var0, boolean var1) {
        GL11.glGetFloat(2982, MODEL_MATRIX);
        GL11.glGetFloat(2983, PROJECTION_MATRIX);
        GL11.glGetInteger(2978, VIEWPORT);
        float var2 = (VIEWPORT.get(0) + VIEWPORT.get(2)) / 2;
        float var3 = (VIEWPORT.get(1) + VIEWPORT.get(3)) / 2;
        GLU.gluUnProject(var2, var3, 0.0F, MODEL_MATRIX, PROJECTION_MATRIX, VIEWPORT, OBJECT_POS);
        field_887 = OBJECT_POS.get(0);
        field_888 = OBJECT_POS.get(1);
        field_889 = OBJECT_POS.get(2);
        int var4 = var1 ? 1 : 0;
        float var5 = var0.pitch;
        float var6 = var0.yaw;
        rotationX = MathHelper.cos(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationZ = MathHelper.sin(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationYZ = -rotationZ * MathHelper.sin(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationXY = rotationX * MathHelper.sin(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationXZ = MathHelper.cos(var5 * (float) Math.PI / 180.0F);
    }

    public static Vec3d method_806(MobEntity var0, double var1) {
        double var3 = var0.prevX + (var0.x - var0.prevX) * var1;
        double var5 = var0.prevY + (var0.y - var0.prevY) * var1 + var0.getEyeHeight();
        double var7 = var0.prevZ + (var0.z - var0.prevZ) * var1;
        double var9 = var3 + field_887 * 1.0F;
        double var11 = var5 + field_888 * 1.0F;
        double var13 = var7 + field_889 * 1.0F;
        return var0.world.getVectorPool().getOrCreate(var9, var11, var13);
    }

    public static int method_805(World var0, MobEntity var1, float var2) {
        Vec3d var3 = method_806(var1, var2);
        Vec3i var4 = new Vec3i(var3);
        int var5 = var0.getBlock(var4.x, var4.y, var4.z);
        if (var5 != 0 && Block.BLOCKS[var5].material.isFluid()) {
            float var6 = AbstractFluidBlock.getHeightPercent(var0.getBlockData(var4.x, var4.y, var4.z)) - 0.11111111F;
            float var7 = var4.y + 1 - var6;
            if (var3.y >= var7) {
                var5 = var0.getBlock(var4.x, var4.y + 1, var4.z);
            }
        }

        return var5;
    }
}

