package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class Camera {
    private boolean f_96428152;
    private BlockView world;
    private Entity camera;
    private Vec3d offset = Vec3d.ZERO;
    private final BlockPos.Mutable f_79740109 = new BlockPos.Mutable();
    private Vec3d f_40476738;
    private Vec3d f_68781773;
    private Vec3d f_32723277;
    private float f_64316215;
    private float f_89851314;
    private boolean f_04373172;
    private boolean f_92048820;
    private float f_02643237;
    private float f_19552535;

    public void m_46087421(BlockView blockView, Entity entity, boolean bl, boolean bl2, float f) {
        this.f_96428152 = true;
        this.world = blockView;
        this.camera = entity;
        this.f_04373172 = bl;
        this.f_92048820 = bl2;
        this.m_26363754(entity.getYaw(f), entity.getPitch(f));
        this.m_18760484(
            MathHelper.m_23874002(f, entity.lastX, entity.x),
            MathHelper.m_23874002(f, entity.lastY, entity.y) + MathHelper.m_59757993(f, this.f_19552535, this.f_02643237),
            MathHelper.m_23874002(f, entity.lastZ, entity.z)
        );
        if (bl) {
            if (bl2) {
                this.m_79721018(180.0F, 0.0F);
                this.m_79721018(0.0F, -this.f_64316215 * 2.0F);
            }

            this.m_63887941(-this.m_90713275(4.0), 0.0, 0.0);
            this.m_37512837(
                MathHelper.m_23874002(f, entity.lastX, entity.x),
                MathHelper.m_23874002(f, entity.lastY, entity.y) + MathHelper.m_59757993(f, this.f_19552535, this.f_02643237),
                MathHelper.m_23874002(f, entity.lastZ, entity.z)
            );
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
            Direction direction = ((LivingEntity)entity).m_27021470();
            this.m_26363754(direction != null ? direction.getRotation() - 180.0F : 0.0F, 0.0F);
            this.m_63887941(0.0, 0.3, 0.0);
        } else {
            this.m_63887941(-0.05F, 0.0, 0.0);
        }

        GlStateManager.rotate(this.f_64316215, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(this.f_89851314 + 180.0F, 0.0F, 1.0F, 0.0F);
    }

    public void m_40365186() {
        if (this.camera != null) {
            this.f_19552535 = this.f_02643237;
            this.f_02643237 = this.f_02643237 + (this.camera.getEyeHeight() - this.f_02643237) * 0.5F;
        }
    }

    private double m_90713275(double d) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) * 2 - 1;
            float g = (i >> 1 & 1) * 2 - 1;
            float h = (i >> 2 & 1) * 2 - 1;
            f *= 0.1F;
            g *= 0.1F;
            h *= 0.1F;
            Vec3d vec3d = this.offset.add(f, g, h);
            Vec3d vec3d2 = new Vec3d(
                this.offset.x - this.f_40476738.x * d + f + h, this.offset.y - this.f_40476738.y * d + g, this.offset.z - this.f_40476738.z * d + h
            );
            HitResult hitResult = this.world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this.camera));
            if (hitResult.getType() != HitResult.Type.MISS) {
                double e = hitResult.getFacePos().distanceTo(this.offset);
                if (e < d) {
                    d = e;
                }
            }
        }

        return d;
    }

    protected void m_37512837(double d, double e, double f) {
        double g = d - this.offset.x;
        double h = e - this.offset.y;
        double i = f - this.offset.z;
        double j = MathHelper.sqrt(g * g + i * i);
        this.f_64316215 = MathHelper.wrapDegrees((float)(-(MathHelper.fastAtan2(h, j) * 180.0F / (float)Math.PI)));
        this.f_89851314 = MathHelper.wrapDegrees((float)(MathHelper.fastAtan2(i, g) * 180.0F / (float)Math.PI) - 90.0F);
        this.m_81096336();
    }

    protected void m_63887941(double d, double e, double f) {
        double g = this.f_40476738.x * d + this.f_68781773.x * e + this.f_32723277.x * f;
        double h = this.f_40476738.y * d + this.f_68781773.y * e + this.f_32723277.y * f;
        double i = this.f_40476738.z * d + this.f_68781773.z * e + this.f_32723277.z * f;
        this.m_89698183(new Vec3d(this.offset.x + g, this.offset.y + h, this.offset.z + i));
    }

    protected void m_79721018(float f, float g) {
        this.f_64316215 += g;
        this.f_89851314 += f;
        this.m_81096336();
    }

    protected void m_81096336() {
        float f = MathHelper.cos((this.f_89851314 + 90.0F) * (float) (Math.PI / 180.0));
        float g = MathHelper.sin((this.f_89851314 + 90.0F) * (float) (Math.PI / 180.0));
        float h = MathHelper.cos(-this.f_64316215 * (float) (Math.PI / 180.0));
        float i = MathHelper.sin(-this.f_64316215 * (float) (Math.PI / 180.0));
        float j = MathHelper.cos((-this.f_64316215 + 90.0F) * (float) (Math.PI / 180.0));
        float k = MathHelper.sin((-this.f_64316215 + 90.0F) * (float) (Math.PI / 180.0));
        this.f_40476738 = new Vec3d(f * h, i, g * h);
        this.f_68781773 = new Vec3d(f * j, k, g * j);
        this.f_32723277 = this.f_40476738.cross(this.f_68781773).scale(-1.0);
    }

    protected void m_26363754(float f, float g) {
        this.f_64316215 = g;
        this.f_89851314 = f;
        this.m_81096336();
    }

    protected void m_18760484(double d, double e, double f) {
        this.m_89698183(new Vec3d(d, e, f));
    }

    protected void m_89698183(Vec3d vec3d) {
        this.offset = vec3d;
        this.f_79740109.set(vec3d.x, vec3d.y, vec3d.z);
    }

    public Vec3d m_10610650() {
        return this.offset;
    }

    public BlockPos m_80425967() {
        return this.f_79740109;
    }

    public float m_82030914() {
        return this.f_64316215;
    }

    public float m_90927093() {
        return this.f_89851314;
    }

    public Entity m_09950619() {
        return this.camera;
    }

    public boolean m_51558078() {
        return this.f_96428152;
    }

    public boolean m_77103837() {
        return this.f_04373172;
    }

    public FluidState m_18697950() {
        if (!this.f_96428152) {
            return Fluids.EMPTY.defaultState();
        }

        FluidState fluidState = this.world.getFluidState(this.f_79740109);
        return !fluidState.isEmpty() && this.offset.y >= this.f_79740109.getY() + fluidState.getHeight(this.world, this.f_79740109)
            ? Fluids.EMPTY.defaultState()
            : fluidState;
    }

    public final Vec3d m_49958644() {
        return this.f_40476738;
    }

    public final Vec3d m_04977857() {
        return this.f_68781773;
    }

    public void m_17237358() {
        this.world = null;
        this.camera = null;
        this.f_96428152 = false;
    }
}

