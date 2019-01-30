package net.minecraft.entity.projectile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class LlamaSpitEntity extends Entity implements Dispensable {
    public LlamaEntity llama;
    private NbtCompound owner;

    public LlamaSpitEntity(World world) {
        super(EntityType.LLAMA_SPIT, world);
    }

    public LlamaSpitEntity(World world, LlamaEntity llamaEntity) {
        this(world);
        this.llama = llamaEntity;
        this.setPosition(
            llamaEntity.x - (llamaEntity.m_64705399() + 1.0F) * 0.5 * MathHelper.sin(llamaEntity.bodyYaw * (float) (Math.PI / 180.0)),
            llamaEntity.y + llamaEntity.getEyeHeight() - 0.1F,
            llamaEntity.z + (llamaEntity.m_64705399() + 1.0F) * 0.5 * MathHelper.cos(llamaEntity.bodyYaw * (float) (Math.PI / 180.0))
        );
    }

    @Environment(EnvType.CLIENT)
    public LlamaSpitEntity(World world, double d, double e, double f, double g, double h, double i) {
        this(world);
        this.setPosition(d, e, f);

        for (int j = 0; j < 7; j++) {
            double k = 0.4 + 0.1 * j;
            world.addParticle(ParticleTypes.SPIT, d, e, f, g * k, h, i * k);
        }

        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.owner != null) {
            this.tickOwner();
        }

        Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
        Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult hitResult = this.world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.OUTLINE, C_17247191.C_33598565.NONE, this));
        if (hitResult.getType() != HitResult.Type.MISS) {
            vec3d2 = hitResult.getFacePos();
        }

        Entity entity = this.getEntityCollision(vec3d, vec3d2);
        if (entity != null) {
            hitResult = new EntityHitResult(entity);
        }

        if (hitResult != null) {
            this.onCollision(hitResult);
        }

        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0F / (float)Math.PI);

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        this.pitch = MathHelper.m_59757993(0.2F, this.lastPitch, this.pitch);
        this.yaw = MathHelper.m_59757993(0.2F, this.lastYaw, this.yaw);
        float g = 0.99F;
        float h = 0.06F;
        if (!this.world.containsMaterial(this.getShape(), Material.AIR)) {
            this.remove();
        } else if (this.isInWaterOrInBubbleColumn()) {
            this.remove();
        } else {
            this.velocityX *= 0.99F;
            this.velocityY *= 0.99F;
            this.velocityZ *= 0.99F;
            if (!this.isNoGravity()) {
                this.velocityY -= 0.06F;
            }

            this.setPosition(this.x, this.y, this.z);
        }
    }

    @Nullable
    private Entity getEntityCollision(Vec3d vec3d, Vec3d vec3d2) {
        Entity entity = null;
        List<Entity> list = this.world
            .getEntities(
                this,
                this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0),
                EntityFilter.NOT_SPECTATOR.and(entityx -> entityx != this.llama)
            );
        double d = 0.0;

        for (Entity entity2 : list) {
            Box box = entity2.getShape().expand(0.3F);
            Optional<Vec3d> optional = box.clip(vec3d, vec3d2);
            if (optional.isPresent()) {
                double e = vec3d.squaredDistanceTo(optional.get());
                if (e < d || d == 0.0) {
                    entity = entity2;
                    d = e;
                }
            }
        }

        return entity;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.lastPitch = this.pitch;
            this.lastYaw = this.yaw;
            this.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        float i = MathHelper.sqrt(d * d + e * e + f * f);
        d /= i;
        e /= i;
        f /= i;
        d += this.random.nextGaussian() * 0.0075F * h;
        e += this.random.nextGaussian() * 0.0075F * h;
        f += this.random.nextGaussian() * 0.0075F * h;
        d *= g;
        e *= g;
        f *= g;
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        float j = MathHelper.sqrt(d * d + f * f);
        this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(e, j) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
    }

    public void onCollision(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type == HitResult.Type.ENTITY && this.llama != null) {
            ((EntityHitResult)hitResult).getEntity().takeDamage(DamageSource.projectile(this, this.llama).setProjectile(), 1.0F);
        } else if (type == HitResult.Type.BLOCK && !this.world.isClient) {
            this.remove();
        }
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Owner", 10)) {
            this.owner = nbtCompound.getCompound("Owner");
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        if (this.llama != null) {
            NbtCompound nbtCompound2 = new NbtCompound();
            UUID uUID = this.llama.getUuid();
            nbtCompound2.putUuid("OwnerUUID", uUID);
            nbtCompound.put("Owner", nbtCompound2);
        }
    }

    private void tickOwner() {
        if (this.owner != null && this.owner.hasUuid("OwnerUUID")) {
            UUID uUID = this.owner.getUuid("OwnerUUID");

            for (LlamaEntity llamaEntity : this.world.getEntities(LlamaEntity.class, this.getShape().expand(15.0))) {
                if (llamaEntity.getUuid().equals(uUID)) {
                    this.llama = llamaEntity;
                    break;
                }
            }
        }

        this.owner = null;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}

