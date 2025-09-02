package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ItemPickupParticle extends Particle {
    protected static final int field_32656 = 3;
    private final Entity interactingEntity;
    protected int ticksExisted;
    protected final EntityRenderState field_62616;
    protected double targetX;
    protected double targetY;
    protected double targetZ;
    protected double lastTargetX;
    protected double lastTargetY;
    protected double lastTargetZ;

    public ItemPickupParticle(ClientWorld clientWorld, EntityRenderState entityRenderState, Entity entity, Vec3d vec3d) {
        super(clientWorld, entityRenderState.x, entityRenderState.y, entityRenderState.z, vec3d.x, vec3d.y, vec3d.z);
        this.interactingEntity = entity;
        this.field_62616 = entityRenderState;
        this.field_62616.outlineColor = 0;
        this.updateTargetPos();
        this.updateLastTargetPos();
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

    @Override
    public ParticleTextureSheet method_74274() {
        return ParticleTextureSheet.ITEM_PICKUP;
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

