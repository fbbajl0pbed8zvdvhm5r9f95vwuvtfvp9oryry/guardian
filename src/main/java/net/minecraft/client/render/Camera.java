package net.minecraft.client.render;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4184$class_6355;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3f;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;

@Environment(EnvType.CLIENT)
public class Camera {
    private boolean ready;
    private BlockView area;
    private Entity focusedEntity;
    private Vec3d pos = Vec3d.ZERO;
    private final BlockPos.Mutable blockPos = new BlockPos.Mutable();
    private final Vec3f horizontalPlane = new Vec3f(0.0F, 0.0F, 1.0F);
    private final Vec3f verticalPlane = new Vec3f(0.0F, 1.0F, 0.0F);
    private final Vec3f diagonalPlane = new Vec3f(1.0F, 0.0F, 0.0F);
    private float pitch;
    private float yaw;
    private final Quaternion rotation = new Quaternion(0.0F, 0.0F, 0.0F, 1.0F);
    private boolean thirdPerson;
    private float cameraY;
    private float lastCameraY;
    public static final float field_32133 = 0.083333336F;

    public void update(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta) {
        this.ready = true;
        this.area = area;
        this.focusedEntity = focusedEntity;
        this.thirdPerson = thirdPerson;
        this.setRotation(focusedEntity.getYaw(tickDelta), focusedEntity.getPitch(tickDelta));
        this.setPos(
            MathHelper.lerp(tickDelta, focusedEntity.prevX, focusedEntity.getX()),
            MathHelper.lerp(tickDelta, focusedEntity.prevY, focusedEntity.getY()) + MathHelper.lerp(tickDelta, this.lastCameraY, this.cameraY),
            MathHelper.lerp(tickDelta, focusedEntity.prevZ, focusedEntity.getZ())
        );
        if (thirdPerson) {
            if (inverseView) {
                this.setRotation(this.yaw + 180.0F, -this.pitch);
            }

            this.moveBy(-this.clipToSpace(4.0), 0.0, 0.0);
        } else if (focusedEntity instanceof LivingEntity && ((LivingEntity)focusedEntity).isSleeping()) {
            Direction direction = ((LivingEntity)focusedEntity).getSleepingDirection();
            this.setRotation(direction != null ? direction.asRotation() - 180.0F : 0.0F, 0.0F);
            this.moveBy(0.0, 0.3, 0.0);
        }
    }

    public void updateEyeHeight() {
        if (this.focusedEntity != null) {
            this.lastCameraY = this.cameraY;
            this.cameraY = this.cameraY + (this.focusedEntity.getStandingEyeHeight() - this.cameraY) * 0.5F;
        }
    }

    private double clipToSpace(double desiredCameraDistance) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) * 2 - 1;
            float g = (i >> 1 & 1) * 2 - 1;
            float h = (i >> 2 & 1) * 2 - 1;
            f *= 0.1F;
            g *= 0.1F;
            h *= 0.1F;
            Vec3d vec3d = this.pos.add(f, g, h);
            Vec3d vec3d2 = new Vec3d(
                this.pos.x - this.horizontalPlane.getX() * desiredCameraDistance + f + h,
                this.pos.y - this.horizontalPlane.getY() * desiredCameraDistance + g,
                this.pos.z - this.horizontalPlane.getZ() * desiredCameraDistance + h
            );
            HitResult hitResult = this.area
                .raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, this.focusedEntity));
            if (hitResult.getType() != HitResult.Type.MISS) {
                double d = hitResult.getPos().distanceTo(this.pos);
                if (d < desiredCameraDistance) {
                    desiredCameraDistance = d;
                }
            }
        }

        return desiredCameraDistance;
    }

    protected void moveBy(double x, double y, double z) {
        double d = this.horizontalPlane.getX() * x + this.verticalPlane.getX() * y + this.diagonalPlane.getX() * z;
        double e = this.horizontalPlane.getY() * x + this.verticalPlane.getY() * y + this.diagonalPlane.getY() * z;
        double f = this.horizontalPlane.getZ() * x + this.verticalPlane.getZ() * y + this.diagonalPlane.getZ() * z;
        this.setPos(new Vec3d(this.pos.x + d, this.pos.y + e, this.pos.z + f));
    }

    protected void setRotation(float yaw, float pitch) {
        this.pitch = pitch;
        this.yaw = yaw;
        this.rotation.set(0.0F, 0.0F, 0.0F, 1.0F);
        this.rotation.hamiltonProduct(Vec3f.POSITIVE_Y.getDegreesQuaternion(-yaw));
        this.rotation.hamiltonProduct(Vec3f.POSITIVE_X.getDegreesQuaternion(pitch));
        this.horizontalPlane.set(0.0F, 0.0F, 1.0F);
        this.horizontalPlane.rotate(this.rotation);
        this.verticalPlane.set(0.0F, 1.0F, 0.0F);
        this.verticalPlane.rotate(this.rotation);
        this.diagonalPlane.set(1.0F, 0.0F, 0.0F);
        this.diagonalPlane.rotate(this.rotation);
    }

    protected void setPos(double x, double y, double z) {
        this.setPos(new Vec3d(x, y, z));
    }

    protected void setPos(Vec3d pos) {
        this.pos = pos;
        this.blockPos.set(pos.x, pos.y, pos.z);
    }

    public Vec3d getPos() {
        return this.pos;
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public float getPitch() {
        return this.pitch;
    }

    public float getYaw() {
        return this.yaw;
    }

    public Quaternion getRotation() {
        return this.rotation;
    }

    public Entity getFocusedEntity() {
        return this.focusedEntity;
    }

    public boolean isReady() {
        return this.ready;
    }

    public boolean isThirdPerson() {
        return this.thirdPerson;
    }

    public class_4184$class_6355 method_36425() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d = (double)minecraftClient.getWindow().getFramebufferWidth() / minecraftClient.getWindow().getFramebufferHeight();
        double e = Math.tan(minecraftClient.options.fov * (float) (Math.PI / 180.0) / 2.0) * 0.05F;
        double f = e * d;
        Vec3d vec3d = new Vec3d(this.horizontalPlane).multiply(0.05F);
        Vec3d vec3d2 = new Vec3d(this.diagonalPlane).multiply(f);
        Vec3d vec3d3 = new Vec3d(this.verticalPlane).multiply(e);
        return new class_4184$class_6355(vec3d, vec3d2, vec3d3);
    }

    public CameraSubmersionType getSubmersionType() {
        if (!this.ready) {
            return CameraSubmersionType.NONE;
        }

        FluidState fluidState = this.area.getFluidState(this.blockPos);
        if (fluidState.isIn(FluidTags.WATER) && this.pos.y < this.blockPos.getY() + fluidState.getHeight(this.area, this.blockPos)) {
            return CameraSubmersionType.WATER;
        }

        class_4184$class_6355 lvt2 = this.method_36425();

        for (Vec3d vec3d : Arrays.asList(
            class_4184$class_6355.method_36428(lvt2), lvt2.method_36426(), lvt2.method_36429(), lvt2.method_36430(), lvt2.method_36431()
        )) {
            Vec3d vec3d2 = this.pos.add(vec3d);
            BlockPos blockPos = new BlockPos(vec3d2);
            FluidState fluidState2 = this.area.getFluidState(blockPos);
            if (fluidState2.isIn(FluidTags.LAVA)) {
                if (vec3d2.y <= fluidState2.getHeight(this.area, blockPos) + blockPos.getY()) {
                    return CameraSubmersionType.LAVA;
                }
            } else {
                BlockState blockState = this.area.getBlockState(blockPos);
                if (blockState.isOf(Blocks.POWDER_SNOW)) {
                    return CameraSubmersionType.POWDER_SNOW;
                }
            }
        }

        return CameraSubmersionType.NONE;
    }

    public final Vec3f getHorizontalPlane() {
        return this.horizontalPlane;
    }

    public final Vec3f getVerticalPlane() {
        return this.verticalPlane;
    }

    public final Vec3f method_35689() {
        return this.diagonalPlane;
    }

    public void reset() {
        this.area = null;
        this.focusedEntity = null;
        this.ready = false;
    }
}

