package net.minecraft.client.render;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Camera {
    private static final IntBuffer glIntBuffer = MemoryTracker.createIntBuffer(16);
    private static final FloatBuffer glFloatBuffer1 = MemoryTracker.createFloatBuffer(16);
    private static final FloatBuffer glFloatBuffer2 = MemoryTracker.createFloatBuffer(16);
    private static final FloatBuffer POSITION_BUFFER = MemoryTracker.createFloatBuffer(3);
    private static Vec3d offset = new Vec3d(0.0, 0.0, 0.0);
    private static float dx;
    private static float dy;
    private static float dz;
    private static float forwards;
    private static float sideways;

    public static void setup(PlayerEntity playerEntity, boolean bl) {
        GlStateManager.getFloat(2982, glFloatBuffer1);
        GlStateManager.getFloat(2983, glFloatBuffer2);
        GL11.glGetInteger(2978, glIntBuffer);
        float f = (glIntBuffer.get(0) + glIntBuffer.get(2)) / 2;
        float g = (glIntBuffer.get(1) + glIntBuffer.get(3)) / 2;
        GLU.gluUnProject(f, g, 0.0F, glFloatBuffer1, glFloatBuffer2, glIntBuffer, POSITION_BUFFER);
        offset = new Vec3d(POSITION_BUFFER.get(0), POSITION_BUFFER.get(1), POSITION_BUFFER.get(2));
        int i = bl ? 1 : 0;
        float h = playerEntity.pitch;
        float j = playerEntity.yaw;
        dx = MathHelper.cos(j * (float) Math.PI / 180.0F) * (1 - i * 2);
        dz = MathHelper.sin(j * (float) Math.PI / 180.0F) * (1 - i * 2);
        forwards = -dz * MathHelper.sin(h * (float) Math.PI / 180.0F) * (1 - i * 2);
        sideways = dx * MathHelper.sin(h * (float) Math.PI / 180.0F) * (1 - i * 2);
        dy = MathHelper.cos(h * (float) Math.PI / 180.0F);
    }

    public static Vec3d getPos(Entity entity, double d) {
        double e = entity.lastX + (entity.x - entity.lastX) * d;
        double f = entity.lastY + (entity.y - entity.lastY) * d;
        double g = entity.lastZ + (entity.z - entity.lastZ) * d;
        double h = e + offset.x;
        double i = f + offset.y;
        double j = g + offset.z;
        return new Vec3d(h, i, j);
    }

    public static Block getBlockInside(World world, Entity entity, float f) {
        Vec3d vec3d = getPos(entity, f);
        BlockPos blockPos = new BlockPos(vec3d);
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block.getMaterial().isLiquid()) {
            float g = 0.0F;
            if (blockState.getBlock() instanceof LiquidBlock) {
                g = LiquidBlock.getHeightLoss(blockState.get(LiquidBlock.LEVEL)) - 0.11111111F;
            }

            float h = blockPos.getY() + 1 - g;
            if (vec3d.y >= h) {
                block = world.getBlockState(blockPos.up()).getBlock();
            }
        }

        return block;
    }

    public static Vec3d offset() {
        return offset;
    }

    public static float dx() {
        return dx;
    }

    public static float dy() {
        return dy;
    }

    public static float dz() {
        return dz;
    }

    public static float forwards() {
        return forwards;
    }

    public static float sideways() {
        return sideways;
    }
}

