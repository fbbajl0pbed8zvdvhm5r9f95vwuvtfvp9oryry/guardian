package net.minecraft.entity.projectile;

import java.util.List;
import java.util.Optional;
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
import net.minecraft.world.EntityHitResult;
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
    public Entity collidedEntity;
    private int collidedEntityTime;

    protected ThrownEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    protected ThrownEntity(EntityType<?> entityType, double d, double e, double f, World world) {
        this(entityType, world);
        this.setPosition(d, e, f);
    }

    protected ThrownEntity(EntityType<?> entityType, LivingEntity livingEntity, World world) {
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

    public void thrown(Entity entity, float f, float g, float h, float i, float j) {
        float k = -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        float l = -MathHelper.sin((f + h) * (float) (Math.PI / 180.0));
        float m = MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        this.dispense(k, l, m, i, j);
        this.velocityX = this.velocityX + entity.velocityX;
        this.velocityZ = this.velocityZ + entity.velocityZ;
        if (!entity.onGround) {
            this.velocityY = this.velocityY + entity.velocityY;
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

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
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
            this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
            this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
            this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
        }

        Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
        Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        HitResult hitResult = this.world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.OUTLINE, C_17247191.C_33598565.NONE, this));
        vec3d = new Vec3d(this.x, this.y, this.z);
        vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
        if (hitResult.getType() != HitResult.Type.MISS) {
            vec3d2 = hitResult.getFacePos();
        }

        Entity entity = null;
        List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0));
        double d = 0.0;
        boolean bl = false;

        for (int i = 0; i < list.size(); i++) {
            Entity entity2 = list.get(i);
            if (entity2.hasCollision()) {
                if (entity2 == this.collidedEntity) {
                    bl = true;
                } else if (this.thrower != null && this.ticks < 2 && this.collidedEntity == null) {
                    this.collidedEntity = entity2;
                    bl = true;
                } else {
                    bl = false;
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
            }
        }

        if (this.collidedEntity != null) {
            if (bl) {
                this.collidedEntityTime = 2;
            } else if (this.collidedEntityTime-- <= 0) {
                this.collidedEntity = null;
            }
        }

        if (entity != null) {
            hitResult = new EntityHitResult(entity);
        }

        if (hitResult.getType() != HitResult.Type.MISS) {
            if (hitResult.getType() == HitResult.Type.BLOCK
                && this.world.getBlockState(((BlockHitResult)hitResult).getPos()).getBlock() == Blocks.NETHER_PORTAL) {
                this.onPortalCollision(((BlockHitResult)hitResult).getPos());
            } else {
                this.onCollision(hitResult);
            }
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
        float h = this.getGravity();
        if (this.isInWater()) {
            for (int j = 0; j < 4; j++) {
                float k = 0.25F;
                this.world
                    .addParticle(
                        ParticleTypes.BUBBLE,
                        this.x - this.velocityX * 0.25,
                        this.y - this.velocityY * 0.25,
                        this.z - this.velocityZ * 0.25,
                        this.velocityX,
                        this.velocityY,
                        this.velocityZ
                    );
            }

            g = 0.8F;
        }

        this.velocityX *= g;
        this.velocityY *= g;
        this.velocityZ *= g;
        if (!this.isNoGravity()) {
            this.velocityY -= h;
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
            Entity entity = this.world.getEntity(this.throwerUuid);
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

