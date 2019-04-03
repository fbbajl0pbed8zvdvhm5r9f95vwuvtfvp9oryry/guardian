package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.unmapped.C_8075157;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class Camera {
    private boolean f_6580564;
    private BlockView world;
    private Entity camera;
    private Vec3d offset = Vec3d.ZERO;
    private final BlockPos.Mutable f_3827132 = new BlockPos.Mutable();
    private Vec3d f_1089696;
    private Vec3d f_3648545;
    private Vec3d f_8285029;
    private float f_9069983;
    private float f_7073900;
    private boolean f_3597541;
    private boolean f_0935841;
    private float f_1742329;
    private float f_7450636;

    public void m_8822365(BlockView blockView, Entity entity, boolean bl, boolean bl2, float f) {
        this.f_6580564 = true;
        this.world = blockView;
        this.camera = entity;
        this.f_3597541 = bl;
        this.f_0935841 = bl2;
        this.m_3704627(entity.getYaw(f), entity.getPitch(f));
        this.m_2533074(
            MathHelper.m_4848186(f, entity.lastX, entity.x),
            MathHelper.m_4848186(f, entity.lastY, entity.y) + MathHelper.m_0266501(f, this.f_7450636, this.f_1742329),
            MathHelper.m_4848186(f, entity.lastZ, entity.z)
        );
        if (bl) {
            if (bl2) {
                this.m_9030786(180.0F, 0.0F);
                this.m_9030786(0.0F, -this.f_9069983 * 2.0F);
            }

            this.m_0175504(-this.m_6057529(4.0), 0.0, 0.0);
            this.m_5502808(
                MathHelper.m_4848186(f, entity.lastX, entity.x),
                MathHelper.m_4848186(f, entity.lastY, entity.y) + MathHelper.m_0266501(f, this.f_7450636, this.f_1742329),
                MathHelper.m_4848186(f, entity.lastZ, entity.z)
            );
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
            Direction direction = ((LivingEntity)entity).m_2490600();
            this.m_3704627(direction != null ? direction.getRotation() - 180.0F : 0.0F, 0.0F);
            this.m_0175504(0.0, 0.3, 0.0);
        } else {
            this.m_0175504(-0.05F, 0.0, 0.0);
        }

        GlStateManager.rotatef(this.f_9069983, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(this.f_7073900 + 180.0F, 0.0F, 1.0F, 0.0F);
    }

    public void m_6793985() {
        if (this.camera != null) {
            this.f_7450636 = this.f_1742329;
            this.f_1742329 = this.f_1742329 + (this.camera.getEyeHeight() - this.f_1742329) * 0.5F;
        }
    }

    private double m_6057529(double d) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) * 2 - 1;
            float g = (i >> 1 & 1) * 2 - 1;
            float h = (i >> 2 & 1) * 2 - 1;
            f *= 0.1F;
            g *= 0.1F;
            h *= 0.1F;
            Vec3d vec3d = this.offset.add(f, g, h);
            Vec3d vec3d2 = new Vec3d(
                this.offset.x - this.f_1089696.x * d + f + h, this.offset.y - this.f_1089696.y * d + g, this.offset.z - this.f_1089696.z * d + h
            );
            HitResult hitResult = this.world.m_0211792(new C_8075157(vec3d, vec3d2, C_8075157.C_9353126.f_6681734, C_8075157.C_2235948.f_9620361, this.camera));
            if (hitResult.getType() != HitResult.Type.MISS) {
                double e = hitResult.getFacePos().distanceTo(this.offset);
                if (e < d) {
                    d = e;
                }
            }
        }

        return d;
    }

    protected void m_5502808(double d, double e, double f) {
        double g = d - this.offset.x;
        double h = e - this.offset.y;
        double i = f - this.offset.z;
        double j = MathHelper.sqrt(g * g + i * i);
        this.f_9069983 = MathHelper.wrapDegrees((float)(-(MathHelper.fastAtan2(h, j) * 180.0F / (float)Math.PI)));
        this.f_7073900 = MathHelper.wrapDegrees((float)(MathHelper.fastAtan2(i, g) * 180.0F / (float)Math.PI) - 90.0F);
        this.m_3363972();
    }

    protected void m_0175504(double d, double e, double f) {
        double g = this.f_1089696.x * d + this.f_3648545.x * e + this.f_8285029.x * f;
        double h = this.f_1089696.y * d + this.f_3648545.y * e + this.f_8285029.y * f;
        double i = this.f_1089696.z * d + this.f_3648545.z * e + this.f_8285029.z * f;
        this.m_4152069(new Vec3d(this.offset.x + g, this.offset.y + h, this.offset.z + i));
    }

    protected void m_9030786(float f, float g) {
        this.f_9069983 += g;
        this.f_7073900 += f;
        this.m_3363972();
    }

    protected void m_3363972() {
        float f = MathHelper.cos((this.f_7073900 + 90.0F) * (float) (Math.PI / 180.0));
        float g = MathHelper.sin((this.f_7073900 + 90.0F) * (float) (Math.PI / 180.0));
        float h = MathHelper.cos(-this.f_9069983 * (float) (Math.PI / 180.0));
        float i = MathHelper.sin(-this.f_9069983 * (float) (Math.PI / 180.0));
        float j = MathHelper.cos((-this.f_9069983 + 90.0F) * (float) (Math.PI / 180.0));
        float k = MathHelper.sin((-this.f_9069983 + 90.0F) * (float) (Math.PI / 180.0));
        this.f_1089696 = new Vec3d(f * h, i, g * h);
        this.f_3648545 = new Vec3d(f * j, k, g * j);
        this.f_8285029 = this.f_1089696.cross(this.f_3648545).scale(-1.0);
    }

    protected void m_3704627(float f, float g) {
        this.f_9069983 = g;
        this.f_7073900 = f;
        this.m_3363972();
    }

    protected void m_2533074(double d, double e, double f) {
        this.m_4152069(new Vec3d(d, e, f));
    }

    protected void m_4152069(Vec3d vec3d) {
        this.offset = vec3d;
        this.f_3827132.set(vec3d.x, vec3d.y, vec3d.z);
    }

    public Vec3d m_0477329() {
        return this.offset;
    }

    public BlockPos m_8495147() {
        return this.f_3827132;
    }

    public float m_8023207() {
        return this.f_9069983;
    }

    public float m_9688554() {
        return this.f_7073900;
    }

    public Entity m_6583901() {
        return this.camera;
    }

    public boolean m_6099129() {
        return this.f_6580564;
    }

    public boolean m_4334264() {
        return this.f_3597541;
    }

    public FluidState m_3473187() {
        if (!this.f_6580564) {
            return Fluids.EMPTY.defaultState();
        }

        FluidState fluidState = this.world.getFluidState(this.f_3827132);
        return !fluidState.isEmpty() && this.offset.y >= this.f_3827132.getY() + fluidState.getHeight(this.world, this.f_3827132)
            ? Fluids.EMPTY.defaultState()
            : fluidState;
    }

    public final Vec3d m_3585668() {
        return this.f_1089696;
    }

    public final Vec3d m_8602946() {
        return this.f_3648545;
    }

    public void m_6626761() {
        this.world = null;
        this.camera = null;
        this.f_6580564 = false;
    }
}

