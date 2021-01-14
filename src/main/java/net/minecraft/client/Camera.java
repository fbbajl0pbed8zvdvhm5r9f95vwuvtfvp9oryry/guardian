package net.minecraft.client;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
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
    private boolean mirror;
    private float eyeHeight;
    private float eyeHeightOld;

    public void setup(BlockGetter level, Entity renderViewEntity, boolean thirdPerson, boolean thirdPersonReverse, float partialTicks) {
        this.initialized = true;
        this.level = level;
        this.entity = renderViewEntity;
        this.detached = thirdPerson;
        this.mirror = thirdPersonReverse;
        this.setRotation(renderViewEntity.getViewYRot(partialTicks), renderViewEntity.getViewXRot(partialTicks));
        this.setPosition(
            Mth.lerp(partialTicks, renderViewEntity.xo, renderViewEntity.getX()),
            Mth.lerp(partialTicks, renderViewEntity.yo, renderViewEntity.getY()) + Mth.lerp(partialTicks, this.eyeHeightOld, this.eyeHeight),
            Mth.lerp(partialTicks, renderViewEntity.zo, renderViewEntity.getZ())
        );
        if (thirdPerson) {
            if (thirdPersonReverse) {
                this.setRotation(this.yRot + 180.0F, -this.xRot);
            }

            this.move(-this.getMaxZoom(4.0), 0.0, 0.0);
        } else if (renderViewEntity instanceof LivingEntity && ((LivingEntity)renderViewEntity).isSleeping()) {
            Direction direction = ((LivingEntity)renderViewEntity).getBedOrientation();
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

    /**
     * Checks for collision of the third person camera and returns the distance
     */
    private double getMaxZoom(double startingDistance) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) * 2 - 1;
            float g = (i >> 1 & 1) * 2 - 1;
            float h = (i >> 2 & 1) * 2 - 1;
            f *= 0.1F;
            g *= 0.1F;
            h *= 0.1F;
            Vec3 vec3 = this.position.add(f, g, h);
            Vec3 vec32 = new Vec3(
                this.position.x - this.forwards.x() * startingDistance + f + h,
                this.position.y - this.forwards.y() * startingDistance + g,
                this.position.z - this.forwards.z() * startingDistance + h
            );
            HitResult hitResult = this.level.clip(new ClipContext(vec3, vec32, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this.entity));
            if (hitResult.getType() != HitResult.Type.MISS) {
                double d = hitResult.getLocation().distanceTo(this.position);
                if (d < startingDistance) {
                    startingDistance = d;
                }
            }
        }

        return startingDistance;
    }

    /**
     * Moves the render position relative to the view direction, for third person camera
     */
    protected void move(double distanceOffset, double verticalOffset, double horizontalOffset) {
        double d = this.forwards.x() * distanceOffset + this.up.x() * verticalOffset + this.left.x() * horizontalOffset;
        double e = this.forwards.y() * distanceOffset + this.up.y() * verticalOffset + this.left.y() * horizontalOffset;
        double f = this.forwards.z() * distanceOffset + this.up.z() * verticalOffset + this.left.z() * horizontalOffset;
        this.setPosition(new Vec3(this.position.x + d, this.position.y + e, this.position.z + f));
    }

    protected void setRotation(float pitch, float yaw) {
        this.xRot = yaw;
        this.yRot = pitch;
        this.rotation.set(0.0F, 0.0F, 0.0F, 1.0F);
        this.rotation.mul(Vector3f.YP.rotationDegrees(-pitch));
        this.rotation.mul(Vector3f.XP.rotationDegrees(yaw));
        this.forwards.set(0.0F, 0.0F, 1.0F);
        this.forwards.transform(this.rotation);
        this.up.set(0.0F, 1.0F, 0.0F);
        this.up.transform(this.rotation);
        this.left.set(1.0F, 0.0F, 0.0F);
        this.left.transform(this.rotation);
    }

    /**
     * Sets the position and blockpos of the active render
     */
    protected void setPosition(double x, double y, double z) {
        this.setPosition(new Vec3(x, y, z));
    }

    protected void setPosition(Vec3 pos) {
        this.position = pos;
        this.blockPosition.set(pos.x, pos.y, pos.z);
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

    public FluidState getFluidInCamera() {
        if (!this.initialized) {
            return Fluids.EMPTY.defaultFluidState();
        }

        FluidState fluidState = this.level.getFluidState(this.blockPosition);
        return !fluidState.isEmpty() && this.position.y >= this.blockPosition.getY() + fluidState.getHeight(this.level, this.blockPosition)
            ? Fluids.EMPTY.defaultFluidState()
            : fluidState;
    }

    public final Vector3f getLookVector() {
        return this.forwards;
    }

    public final Vector3f getUpVector() {
        return this.up;
    }

    public void reset() {
        this.level = null;
        this.entity = null;
        this.initialized = false;
    }
}

