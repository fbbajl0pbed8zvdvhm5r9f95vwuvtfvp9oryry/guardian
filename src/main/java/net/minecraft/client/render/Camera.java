package net.minecraft.client.render;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_40247566;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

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
        ((Buffer)glFloatBuffer1).clear();
        GlStateManager.getFloat(2982, glFloatBuffer1);
        ((Buffer)glFloatBuffer2).clear();
        GlStateManager.getFloat(2983, glFloatBuffer2);
        ((Buffer)glIntBuffer).clear();
        GlStateManager.getInteger(2978, glIntBuffer);
        float f = (GlStateManager.Viewport.m_99296737() + GlStateManager.Viewport.m_87017292()) / 2;
        float g = (GlStateManager.Viewport.m_02192288() + GlStateManager.Viewport.m_33262363()) / 2;
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.load(glFloatBuffer1);
        Matrix4f matrix4f2 = new Matrix4f();
        matrix4f2.load(glFloatBuffer2);
        matrix4f.m_69115694(matrix4f2);
        matrix4f.m_13666136();
        C_40247566 c_40247566 = new C_40247566(f, g, 0.0F, 1.0F);
        c_40247566.m_23248466(matrix4f);
        offset = new Vec3d(c_40247566.m_13957956(), c_40247566.m_66172208(), c_40247566.m_82678253());
        int i = bl ? 1 : 0;
        float h = playerEntity.pitch;
        float j = playerEntity.yaw;
        dx = MathHelper.cos(j * (float) (Math.PI / 180.0)) * (1 - i * 2);
        dz = MathHelper.sin(j * (float) (Math.PI / 180.0)) * (1 - i * 2);
        forwards = -dz * MathHelper.sin(h * (float) (Math.PI / 180.0)) * (1 - i * 2);
        sideways = dx * MathHelper.sin(h * (float) (Math.PI / 180.0)) * (1 - i * 2);
        dy = MathHelper.cos(h * (float) (Math.PI / 180.0));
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

    public static BlockState getBlockInside(World world, Entity entity, float f) {
        Vec3d vec3d = getPos(entity, f);
        BlockPos blockPos = new BlockPos(vec3d);
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getMaterial().isLiquid()) {
            float g = 0.0F;
            if (blockState.getBlock() instanceof LiquidBlock) {
                g = LiquidBlock.getHeightLoss(blockState.get(LiquidBlock.LEVEL)) - 0.11111111F;
            }

            float h = blockPos.getY() + 1 - g;
            if (vec3d.y >= h) {
                blockState = world.getBlockState(blockPos.up());
            }
        }

        return blockState;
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

