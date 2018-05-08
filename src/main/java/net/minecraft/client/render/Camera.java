package net.minecraft.client.render;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.unmapped.C_40247566;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class Camera {
    private static final FloatBuffer f_03468916 = MemoryTracker.createFloatBuffer(16);
    private static Vec3d offset = new Vec3d(0.0, 0.0, 0.0);
    private static float dx;
    private static float dy;
    private static float dz;
    private static float forwards;
    private static float sideways;

    public static void setup(PlayerEntity playerEntity, boolean bl, float f) {
        ((Buffer)f_03468916).clear();
        GlStateManager.getFloat(2982, f_03468916);
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.load(f_03468916);
        matrix4f.m_13666136();
        float g = 0.05F;
        float h = f * MathHelper.SQRT_TWO;
        C_40247566 c_40247566 = new C_40247566(0.0F, 0.0F, -2.0F * h * 0.05F / (h + 0.05F), 1.0F);
        c_40247566.m_23248466(matrix4f);
        offset = new Vec3d(c_40247566.m_13957956(), c_40247566.m_66172208(), c_40247566.m_82678253());
        int i = bl ? 1 : 0;
        float j = playerEntity.pitch;
        float k = playerEntity.yaw;
        dx = MathHelper.cos(k * (float) (Math.PI / 180.0)) * (1 - i * 2);
        dz = MathHelper.sin(k * (float) (Math.PI / 180.0)) * (1 - i * 2);
        forwards = -dz * MathHelper.sin(j * (float) (Math.PI / 180.0)) * (1 - i * 2);
        sideways = dx * MathHelper.sin(j * (float) (Math.PI / 180.0)) * (1 - i * 2);
        dy = MathHelper.cos(j * (float) (Math.PI / 180.0));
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

    public static BlockState getBlockInside(BlockView blockView, Entity entity, float f) {
        Vec3d vec3d = getPos(entity, f);
        BlockPos blockPos = new BlockPos(vec3d);
        BlockState blockState = blockView.getBlockState(blockPos);
        FluidState fluidState = blockView.getFluidState(blockPos);
        if (!fluidState.isEmpty()) {
            float g = blockPos.getY() + fluidState.getHeight() + 0.11111111F;
            if (vec3d.y >= g) {
                blockState = blockView.getBlockState(blockPos.up());
            }
        }

        return blockState;
    }

    public static FluidState getFluidInside(BlockView blockView, Entity entity, float f) {
        Vec3d vec3d = getPos(entity, f);
        BlockPos blockPos = new BlockPos(vec3d);
        FluidState fluidState = blockView.getFluidState(blockPos);
        if (!fluidState.isEmpty()) {
            float g = blockPos.getY() + fluidState.getHeight() + 0.11111111F;
            if (vec3d.y >= g) {
                fluidState = blockView.getFluidState(blockPos.up());
            }
        }

        return fluidState;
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

