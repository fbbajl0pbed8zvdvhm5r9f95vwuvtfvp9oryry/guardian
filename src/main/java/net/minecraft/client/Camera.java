package net.minecraft.client;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.Tag;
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
    private Vec3 position;
    private final BlockPos.MutableBlockPos blockPosition;
    private final Vector3f forwards;
    private final Vector3f up;
    private final Vector3f left;
    private float xRot;
    private float yRot;
    private final Quaternion rotation;
    private boolean detached;
    private float eyeHeight;
    private float eyeHeightOld;
    public static final float FOG_DISTANCE_SCALE = 0.083333336F;

    public Camera() {
        this.position = Vec3.ZERO;
        this.blockPosition = new BlockPos.MutableBlockPos();
        this.forwards = new Vector3f(0.0F, 0.0F, 1.0F);
        this.up = new Vector3f(0.0F, 1.0F, 0.0F);
        this.left = new Vector3f(1.0F, 0.0F, 0.0F);
        this.rotation = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
    }

    public void setup(BlockGetter blockGetter, Entity entity, boolean bl, boolean bl2, float f) {
        this.initialized = true;
        this.level = blockGetter;
        this.entity = entity;
        this.detached = bl;
        this.setRotation(entity.getViewYRot(f), entity.getViewXRot(f));
        this.setPosition(Mth.lerp((double)f, entity.xo, entity.getX()), Mth.lerp((double)f, entity.yo, entity.getY()) + (double)Mth.lerp(f, this.eyeHeightOld, this.eyeHeight), Mth.lerp((double)f, entity.zo, entity.getZ()));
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
            this.eyeHeight += (this.entity.getEyeHeight() - this.eyeHeight) * 0.5F;
        }

    }

    private double getMaxZoom(double d) {
        for(int i = 0; i < 8; ++i) {
            float f = (float)((i & 1) * 2 - 1);
            float g = (float)((i >> 1 & 1) * 2 - 1);
            float h = (float)((i >> 2 & 1) * 2 - 1);
            f *= 0.1F;
            g *= 0.1F;
            h *= 0.1F;
            Vec3 vec3 = this.position.add((double)f, (double)g, (double)h);
            Vec3 vec32 = new Vec3(this.position.x - (double)this.forwards.x() * d + (double)f + (double)h, this.position.y - (double)this.forwards.y() * d + (double)g, this.position.z - (double)this.forwards.z() * d + (double)h);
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
        double g = (double)this.forwards.x() * d + (double)this.up.x() * e + (double)this.left.x() * f;
        double h = (double)this.forwards.y() * d + (double)this.up.y() * e + (double)this.left.y() * f;
        double i = (double)this.forwards.z() * d + (double)this.up.z() * e + (double)this.left.z() * f;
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

    public NearPlane getNearPlane() {
        Minecraft minecraft = Minecraft.getInstance();
        double d = (double)minecraft.getWindow().getWidth() / (double)minecraft.getWindow().getHeight();
        double e = Math.tan(minecraft.options.fov * 0.01745329238474369 / 2.0) * 0.05000000074505806;
        double f = e * d;
        Vec3 vec3 = (new Vec3(this.forwards)).scale(0.05000000074505806);
        Vec3 vec32 = (new Vec3(this.left)).scale(f);
        Vec3 vec33 = (new Vec3(this.up)).scale(e);
        return new NearPlane(vec3, vec32, vec33);
    }

    public FogType getFluidInCamera() {
        if (!this.initialized) {
            return FogType.NONE;
        } else {
            FluidState fluidState = this.level.getFluidState(this.blockPosition);
            if (fluidState.is((Tag)FluidTags.WATER) && this.position.y < (double)((float)this.blockPosition.getY() + fluidState.getHeight(this.level, this.blockPosition))) {
                return FogType.WATER;
            } else {
                NearPlane nearPlane = this.getNearPlane();
                List<Vec3> list = Arrays.asList(nearPlane.forward, nearPlane.getTopLeft(), nearPlane.getTopRight(), nearPlane.getBottomLeft(), nearPlane.getBottomRight());
                Iterator var4 = list.iterator();

                while(var4.hasNext()) {
                    Vec3 vec3 = (Vec3)var4.next();
                    Vec3 vec32 = this.position.add(vec3);
                    BlockPos blockPos = new BlockPos(vec32);
                    FluidState fluidState2 = this.level.getFluidState(blockPos);
                    if (fluidState2.is((Tag)FluidTags.LAVA)) {
                        if (vec32.y <= (double)(fluidState2.getHeight(this.level, blockPos) + (float)blockPos.getY())) {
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
        }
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

    @Environment(EnvType.CLIENT)
    public static class NearPlane {
        final Vec3 forward;
        private final Vec3 left;
        private final Vec3 up;

        NearPlane(Vec3 vec3, Vec3 vec32, Vec3 vec33) {
            this.forward = vec3;
            this.left = vec32;
            this.up = vec33;
        }

        public Vec3 getTopLeft() {
            return this.forward.add(this.up).add(this.left);
        }

        public Vec3 getTopRight() {
            return this.forward.add(this.up).subtract(this.left);
        }

        public Vec3 getBottomLeft() {
            return this.forward.subtract(this.up).add(this.left);
        }

        public Vec3 getBottomRight() {
            return this.forward.subtract(this.up).subtract(this.left);
        }

        public Vec3 getPointOnPlane(float f, float g) {
            return this.forward.add(this.up.scale((double)g)).subtract(this.left.scale((double)f));
        }
    }
}

