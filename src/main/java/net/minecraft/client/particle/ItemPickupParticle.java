package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ItemPickupParticle extends Particle {
    private static final int field_32656 = 3;
    private final Entity interactingEntity;
    private int ticksExisted;
    private final EntityRenderManager dispatcher;
    private final EntityRenderState field_61731;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double lastTargetX;
    private double lastTargetY;
    private double lastTargetZ;

    public ItemPickupParticle(EntityRenderManager dispatcher, ClientWorld world, Entity itemEntity, Entity interactingEntity) {
        this(dispatcher, world, itemEntity, interactingEntity, itemEntity.getVelocity());
    }

    private ItemPickupParticle(EntityRenderManager dispatcher, ClientWorld world, Entity itemEntity, Entity interactingEntity, Vec3d velocity) {
        super(world, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), velocity.x, velocity.y, velocity.z);
        this.interactingEntity = interactingEntity;
        this.dispatcher = dispatcher;
        this.field_61731 = dispatcher.getAndUpdateRenderState(itemEntity, 1.0F);
        this.field_61731.outlineColor = 0;
        this.updateTargetPos();
        this.updateLastTargetPos();
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.CUSTOM;
    }

    @Override
    public void renderCustom(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Camera camera, float tickProgress) {
        float f = (this.ticksExisted + tickProgress) / 3.0F;
        f *= f;
        double d = MathHelper.lerp(tickProgress, this.lastTargetX, this.targetX);
        double e = MathHelper.lerp(tickProgress, this.lastTargetY, this.targetY);
        double g = MathHelper.lerp(tickProgress, this.lastTargetZ, this.targetZ);
        double h = MathHelper.lerp(f, this.field_61731.x, d);
        double i = MathHelper.lerp(f, this.field_61731.y, e);
        double j = MathHelper.lerp(f, this.field_61731.z, g);
        Vec3d vec3d = camera.getPos();
        this.dispatcher
            .render(
                this.field_61731,
                h - vec3d.getX(),
                i - vec3d.getY(),
                j - vec3d.getZ(),
                new MatrixStack(),
                MinecraftClient.getInstance().gameRenderer.getEntityRenderCommandQueue()
            );
    }

    @Override
    public void render(VertexConsumer vertexConsumer, Camera camera, float tickProgress) {
    }

    @Override
    public void tick() {
        this.ticksExisted++;
        if (this.ticksExisted == 3) {
            this.markDead();
        }

        this.updateLastTargetPos();
        this.updateTargetPos();
    }

    private void updateTargetPos() {
        this.targetX = this.interactingEntity.getX();
        this.targetY = (this.interactingEntity.getY() + this.interactingEntity.getEyeY()) / 2.0;
        this.targetZ = this.interactingEntity.getZ();
    }

    private void updateLastTargetPos() {
        this.lastTargetX = this.targetX;
        this.lastTargetY = this.targetY;
        this.lastTargetZ = this.targetZ;
    }
}

