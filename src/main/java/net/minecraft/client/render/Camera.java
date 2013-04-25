package net.minecraft.client.render;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Camera {
    public static float x = 0.0F;
    public static float y = 0.0F;
    public static float z = 0.0F;
    private static IntBuffer glIntBuffer = MemoryTracker.createIntBuffer(16);
    private static FloatBuffer glFloatBuffer1 = MemoryTracker.createFloatBuffer(16);
    private static FloatBuffer glFloatBuffer2 = MemoryTracker.createFloatBuffer(16);
    private static FloatBuffer POSITION_BUFFER = MemoryTracker.createFloatBuffer(3);
    public static float dx;
    public static float dy;
    public static float dz;
    public static float forwards;
    public static float sideways;

    public static void setup(PlayerEntity var0, boolean var1) {
        GL11.glGetFloat(2982, glFloatBuffer1);
        GL11.glGetFloat(2983, glFloatBuffer2);
        GL11.glGetInteger(2978, glIntBuffer);
        float var2 = (glIntBuffer.get(0) + glIntBuffer.get(2)) / 2;
        float var3 = (glIntBuffer.get(1) + glIntBuffer.get(3)) / 2;
        GLU.gluUnProject(var2, var3, 0.0F, glFloatBuffer1, glFloatBuffer2, glIntBuffer, POSITION_BUFFER);
        x = POSITION_BUFFER.get(0);
        y = POSITION_BUFFER.get(1);
        z = POSITION_BUFFER.get(2);
        int var4 = var1 ? 1 : 0;
        float var5 = var0.pitch;
        float var6 = var0.yaw;
        dx = MathHelper.cos(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        dz = MathHelper.sin(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        forwards = -dz * MathHelper.sin(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        sideways = dx * MathHelper.sin(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        dy = MathHelper.cos(var5 * (float) Math.PI / 180.0F);
    }

    public static Vec3d getEntityPosVec3d(LivingEntity var0, double var1) {
        double var3 = var0.lastX + (var0.x - var0.lastX) * var1;
        double var5 = var0.lastY + (var0.y - var0.lastY) * var1 + var0.getEyeHeight();
        double var7 = var0.lastZ + (var0.z - var0.lastZ) * var1;
        double var9 = var3 + x * 1.0F;
        double var11 = var5 + y * 1.0F;
        double var13 = var7 + z * 1.0F;
        return var0.world.getVec3dPool().create(var9, var11, var13);
    }

    public static int getLiquidInside(World var0, LivingEntity var1, float var2) {
        Vec3d var3 = getEntityPosVec3d(var1, var2);
        BlockPos var4 = new BlockPos(var3);
        int var5 = var0.getBlock(var4.x, var4.y, var4.z);
        if (var5 != 0 && Block.BY_ID[var5].material.isLiquid()) {
            float var6 = LiquidBlock.getHeightLoss(var0.getBlockMetadata(var4.x, var4.y, var4.z)) - 0.11111111F;
            float var7 = var4.y + 1 - var6;
            if (var3.y >= var7) {
                var5 = var0.getBlock(var4.x, var4.y + 1, var4.z);
            }
        }

        return var5;
    }
}

