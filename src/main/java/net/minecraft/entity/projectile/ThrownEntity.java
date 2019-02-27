package net.minecraft.entity.projectile;

import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class ThrownEntity extends Entity implements Dispensable {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    protected boolean inGround;
    public int shake;
    protected LivingEntity thrower;
    private UUID throwerUuid;
    private Entity collidedEntity;
    private int collidedEntityTime;

    protected ThrownEntity(EntityType<? extends ThrownEntity> entityType, World world) {
        super(entityType, world);
    }

    protected ThrownEntity(EntityType<? extends ThrownEntity> entityType, double d, double e, double f, World world) {
        this(entityType, world);
        this.setPosition(d, e, f);
    }

    protected ThrownEntity(EntityType<? extends ThrownEntity> entityType, LivingEntity livingEntity, World world) {
        this(entityType, livingEntity.x, livingEntity.y + livingEntity.getEyeHeight() - 0.1F, livingEntity.z, world);
        this.thrower = livingEntity;
        this.throwerUuid = livingEntity.getUuid();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength() * 4.0;
        if (Double.isNaN(e)) {
            e = 4.0;
        }

        e *= 64.0;
        return d < e * e;
    }

    @Override
    public void setVelocity(Entity entity, float f, float g, float h, float i, float j) {
        float k = -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        float l = -MathHelper.sin((f + h) * (float) (Math.PI / 180.0));
        float m = MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        this.dispense(k, l, m, i, j);
        Vec3d vec3d = entity.m_94091929();
        this.m_28162558(this.m_94091929().add(vec3d.x, entity.onGround ? 0.0 : vec3d.y, vec3d.z));
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        Vec3d vec3d = new Vec3d(d, e, f)
            .normalize()
            .add(this.random.nextGaussian() * 0.0075F * h, this.random.nextGaussian() * 0.0075F * h, this.random.nextGaussian() * 0.0075F * h)
            .scale(g);
        this.m_28162558(vec3d);
        float i = MathHelper.sqrt(m_23572928(vec3d));
        this.yaw = (float)(MathHelper.fastAtan2(vec3d.x, vec3d.z) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(vec3d.y, i) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.m_32166403(d, e, f);
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            this.inGround = false;
            this.m_28162558(this.m_94091929().m_17023014(this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F));
        }

        Box box = this.getShape().m_78709828(this.m_94091929()).expand(1.0);

        for (Entity entity : this.world.getEntities(this, box, entityx -> !entityx.isSpectator() && entityx.hasCollision())) {
            if (entity == this.collidedEntity) {
                this.collidedEntityTime++;
                break;
            }

            if (this.thrower != null && this.ticks < 2 && this.collidedEntity == null) {
                this.collidedEntity = entity;
                this.collidedEntityTime = 3;
                break;
            }
        }

        HitResult hitResult = ProjectileUtils.m_00548717(
            this, box, entity -> !entity.isSpectator() && entity.hasCollision() && entity != this.collidedEntity, C_17247191.C_72602206.OUTLINE, true
        );
        if (this.collidedEntity != null && this.collidedEntityTime-- <= 0) {
            this.collidedEntity = null;
        }

        if (hitResult.getType() != HitResult.Type.MISS) {
            if (hitResult.getType() == HitResult.Type.BLOCK
                && this.world.getBlockState(((BlockHitResult)hitResult).getPos()).getBlock() == Blocks.NETHER_PORTAL) {
                this.onPortalCollision(((BlockHitResult)hitResult).getPos());
            } else {
                this.onCollision(hitResult);
            }
        }

        Vec3d vec3d = this.m_94091929();
        this.x = this.x + vec3d.x;
        this.y = this.y + vec3d.y;
        this.z = this.z + vec3d.z;
        float f = MathHelper.sqrt(m_23572928(vec3d));
        this.yaw = (float)(MathHelper.fastAtan2(vec3d.x, vec3d.z) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(vec3d.y, f) * 180.0F / (float)Math.PI);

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
        float h;
        if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
                float g = 0.25F;
                this.world
                    .addParticle(ParticleTypes.BUBBLE, this.x - vec3d.x * 0.25, this.y - vec3d.y * 0.25, this.z - vec3d.z * 0.25, vec3d.x, vec3d.y, vec3d.z);
            }

            h = 0.8F;
        } else {
            h = 0.99F;
        }

        this.m_28162558(vec3d.scale(h));
        if (!this.isNoGravity()) {
            Vec3d vec3d2 = this.m_94091929();
            this.m_32166403(vec3d2.x, vec3d2.y - this.getGravity(), vec3d2.z);
        }

        this.setPosition(this.x, this.y, this.z);
    }

    protected float getGravity() {
        return 0.03F;
    }

    protected abstract void onCollision(HitResult hitResult);

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("xTile", this.blockX);
        nbtCompound.putInt("yTile", this.blockY);
        nbtCompound.putInt("zTile", this.blockZ);
        nbtCompound.putByte("shake", (byte)this.shake);
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        if (this.throwerUuid != null) {
            nbtCompound.put("owner", NbtUtils.writeUuid(this.throwerUuid));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockX = nbtCompound.getInt("xTile");
        this.blockY = nbtCompound.getInt("yTile");
        this.blockZ = nbtCompound.getInt("zTile");
        this.shake = nbtCompound.getByte("shake") & 255;
        this.inGround = nbtCompound.getByte("inGround") == 1;
        this.thrower = null;
        if (nbtCompound.contains("owner", 10)) {
            this.throwerUuid = NbtUtils.readUuid(nbtCompound.getCompound("owner"));
        }
    }

    @Nullable
    public LivingEntity getThrower() {
        if (this.thrower == null && this.throwerUuid != null && this.world instanceof ServerWorld) {
            Entity entity = ((ServerWorld)this.world).getEntity(this.throwerUuid);
            if (entity instanceof LivingEntity) {
                this.thrower = (LivingEntity)entity;
            } else {
                this.throwerUuid = null;
            }
        }

        return this.thrower;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }
}

