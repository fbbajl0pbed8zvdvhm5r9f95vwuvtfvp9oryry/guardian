package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Camera {
    private static final IntBuffer VIEWPORT = GlAllocationUtils.allocateIntBuffer(16);
    private static final FloatBuffer MODEL_MATRIX = GlAllocationUtils.allocateFloatBuffer(16);
    private static final FloatBuffer PROJECTION_MATRIX = GlAllocationUtils.allocateFloatBuffer(16);
    private static final FloatBuffer OBJECT_POS = GlAllocationUtils.allocateFloatBuffer(3);
    private static Vec3d position = new Vec3d(0.0, 0.0, 0.0);
    private static float rotationX;
    private static float rotationXZ;
    private static float rotationZ;
    private static float rotationYZ;
    private static float rotationXY;

    public static void update(PlayerEntity var0, boolean var1) {
        GlStateManager.getFloat(2982, MODEL_MATRIX);
        GlStateManager.getFloat(2983, PROJECTION_MATRIX);
        GL11.glGetInteger(2978, VIEWPORT);
        float var2 = (VIEWPORT.get(0) + VIEWPORT.get(2)) / 2;
        float var3 = (VIEWPORT.get(1) + VIEWPORT.get(3)) / 2;
        GLU.gluUnProject(var2, var3, 0.0F, MODEL_MATRIX, PROJECTION_MATRIX, VIEWPORT, OBJECT_POS);
        position = new Vec3d(OBJECT_POS.get(0), OBJECT_POS.get(1), OBJECT_POS.get(2));
        int var4 = var1 ? 1 : 0;
        float var5 = var0.pitch;
        float var6 = var0.yaw;
        rotationX = MathHelper.cos(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationZ = MathHelper.sin(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationYZ = -rotationZ * MathHelper.sin(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationXY = rotationX * MathHelper.sin(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        rotationXZ = MathHelper.cos(var5 * (float) Math.PI / 180.0F);
    }

    public static Vec3d getEntityPos(Entity var0, double var1) {
        double var3 = var0.prevX + (var0.x - var0.prevX) * var1;
        double var5 = var0.prevY + (var0.y - var0.prevY) * var1;
        double var7 = var0.prevZ + (var0.z - var0.prevZ) * var1;
        double var9 = var3 + position.x;
        double var11 = var5 + position.y;
        double var13 = var7 + position.z;
        return new Vec3d(var9, var11, var13);
    }

    public static Block getSubmergedBlock(World var0, Entity var1, float var2) {
        Vec3d var3 = getEntityPos(var1, var2);
        BlockPos var4 = new BlockPos(var3);
        BlockState var5 = var0.getBlockState(var4);
        Block var6 = var5.getBlock();
        if (var6.getMaterial().isFluid()) {
            float var7 = 0.0F;
            if (var5.getBlock() instanceof AbstractFluidBlock) {
                var7 = AbstractFluidBlock.getHeightPercent((Integer)var5.get(AbstractFluidBlock.LEVEL)) - 0.11111111F;
            }

            float var8 = var4.getY() + 1 - var7;
            if (var3.y >= var8) {
                var6 = var0.getBlockState(var4.up()).getBlock();
            }
        }

        return var6;
    }

    public static Vec3d getPosition() {
        return position;
    }

    public static float getRotationX() {
        return rotationX;
    }

    public static float getRotationXZ() {
        return rotationXZ;
    }

    public static float getRotationZ() {
        return rotationZ;
    }

    public static float getRotationYZ() {
        return rotationYZ;
    }

    public static float getRotationXY() {
        return rotationXY;
    }
}

