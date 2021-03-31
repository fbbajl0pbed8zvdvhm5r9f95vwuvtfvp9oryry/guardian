package net.minecraft.client;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class Camera {
    private boolean initialized;
    private BlockGetter level;
    private Entity entity;
    private Vec3 position = Vec3.ZERO;
    private final BlockPos.MutableBlockPos blockPosition = new BlockPos.MutableBlockPos();
    private final Vector3f forwards = new Vector3f(0.0F, 0.0F, 1.0F);
    private final Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
    private final Vector3f left = new Vector3f(1.0F, 0.0F, 0.0F);
    private float xRot;
    private float yRot;
    private final Quaternion rotation = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
    private boolean detached;
    private float eyeHeight;
    private float eyeHeightOld;
    public static final float FOG_DISTANCE_SCALE = 0.083333336F;

    public void setup(BlockGetter blockGetter, Entity entity, boolean bl, boolean bl2, float f) {
        this.initialized = true;
        this.level = blockGetter;
        this.entity = entity;
        this.detached = bl;
        this.setRotation(entity.getViewYRot(f), entity.getViewXRot(f));
        this.setPosition(
            Mth.lerp(f, entity.xo, entity.getX()),
            Mth.lerp(f, entity.yo, entity.getY()) + Mth.lerp(f, this.eyeHeightOld, this.eyeHeight),
            Mth.lerp(f, entity.zo, entity.getZ())
        );
        if (bl) {
            if (bl2) {
                this.setRotation(this.yRot + 180.0F, -this.xRot);
            }

            this.move(-this.getMaxZoom(4.0), 0.0, 0.0);
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
            Direction direction = ((LivingEntity)entity).getBedOrientation();
            this.setRotation(direction != null ? direction.toYRot() - 180.0F : 0.0F, 0.0F);
            this.move(0.0, 0.3, 0.0);
        }
    }

    public void tick() {
        if (this.entity != null) {
            this.eyeHeightOld = this.eyeHeight;
            this.eyeHeight = this.eyeHeight + (this.entity.getEyeHeight() - this.eyeHeight) * 0.5F;
        }
    }

    private double getMaxZoom(double d) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) * 2 - 1;
            float g = (i >> 1 & 1) * 2 - 1;
            float h = (i >> 2 & 1) * 2 - 1;
            f *= 0.1F;
            g *= 0.1F;
            h *= 0.1F;
            Vec3 vec3 = this.position.add(f, g, h);
            Vec3 vec32 = new Vec3(
                this.position.x - this.forwards.x() * d + f + h, this.position.y - this.forwards.y() * d + g, this.position.z - this.forwards.z() * d + h
            );
            HitResult hitResult = this.level.clip(new ClipContext(vec3, vec32, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this.entity));
            if (hitResult.getType() != HitResult.Type.MISS) {
                double e = hitResult.getLocation().distanceTo(this.position);
                if (e < d) {
                    d = e;
                }
            }
        }

        return d;
    }

    protected void move(double d, double e, double f) {
        double g = this.forwards.x() * d + this.up.x() * e + this.left.x() * f;
        double h = this.forwards.y() * d + this.up.y() * e + this.left.y() * f;
        double i = this.forwards.z() * d + this.up.z() * e + this.left.z() * f;
        this.setPosition(new Vec3(this.position.x + g, this.position.y + h, this.position.z + i));
    }

    protected void setRotation(float f, float g) {
        this.xRot = g;
        this.yRot = f;
        this.rotation.set(0.0F, 0.0F, 0.0F, 1.0F);
        this.rotation.mul(Vector3f.YP.rotationDegrees(-f));
        this.rotation.mul(Vector3f.XP.rotationDegrees(g));
        this.forwards.set(0.0F, 0.0F, 1.0F);
        this.forwards.transform(this.rotation);
        this.up.set(0.0F, 1.0F, 0.0F);
        this.up.transform(this.rotation);
        this.left.set(1.0F, 0.0F, 0.0F);
        this.left.transform(this.rotation);
    }

    protected void setPosition(double d, double e, double f) {
        this.setPosition(new Vec3(d, e, f));
    }

    protected void setPosition(Vec3 vec3) {
        this.position = vec3;
        this.blockPosition.set(vec3.x, vec3.y, vec3.z);
    }

    public Vec3 getPosition() {
        return this.position;
    }

    public BlockPos getBlockPosition() {
        return this.blockPosition;
    }

    public float getXRot() {
        return this.xRot;
    }

    public float getYRot() {
        return this.yRot;
    }

    public Quaternion rotation() {
        return this.rotation;
    }

    public Entity getEntity() {
        return this.entity;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public boolean isDetached() {
        return this.detached;
    }

    public FogType getFluidInCamera() {
        if (!this.initialized) {
            return FogType.NONE;
        }

        FluidState fluidState = this.level.getFluidState(this.blockPosition);
        if (fluidState.is(FluidTags.WATER) && this.position.y < this.blockPosition.getY() + fluidState.getHeight(this.level, this.blockPosition)) {
            return FogType.WATER;
        }

        Minecraft minecraft = Minecraft.getInstance();
        double d = (double)minecraft.getWindow().getWidth() / minecraft.getWindow().getHeight();
        double e = Math.tan(minecraft.options.fov * (float) (Math.PI / 180.0) / 2.0) * 0.05F;
        double f = e * d;
        Vec3 vec3 = new Vec3(this.forwards).scale(0.05F);
        Vec3 vec32 = new Vec3(this.left).scale(f);
        Vec3 vec33 = new Vec3(this.up).scale(e);
        Vec3 vec34 = vec3.add(vec33).add(vec32);
        Vec3 vec35 = vec3.add(vec33).subtract(vec32);
        Vec3 vec36 = vec3.subtract(vec33).add(vec32);
        Vec3 vec37 = vec3.subtract(vec33).subtract(vec32);

        for (Vec3 vec38 : Arrays.asList(vec3, vec34, vec35, vec36, vec37)) {
            Vec3 vec39 = this.position.add(vec38);
            BlockPos blockPos = new BlockPos(vec39);
            FluidState fluidState2 = this.level.getFluidState(blockPos);
            if (!fluidState2.isEmpty()) {
                if (!(vec39.y >= this.blockPosition.getY() + fluidState2.getHeight(this.level, this.blockPosition)) && fluidState2.is(FluidTags.LAVA)) {
                    return FogType.LAVA;
                }
            } else {
                BlockState blockState = this.level.getBlockState(blockPos);
                if (blockState.is(Blocks.POWDER_SNOW)) {
                    return FogType.POWDER_SNOW;
                }
            }
        }

        return FogType.NONE;
    }

    public final Vector3f getLookVector() {
        return this.forwards;
    }

    public final Vector3f getUpVector() {
        return this.up;
    }

    public final Vector3f getLeftVector() {
        return this.left;
    }

    public void reset() {
        this.level = null;
        this.entity = null;
        this.initialized = false;
    }
}

