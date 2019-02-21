package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class ProjectileEntity extends Entity {
    public LivingEntity shooter;
    private int inBlockTicks;
    private int inAirTicks;
    public double accelerationX;
    public double accelerationY;
    public double accelerationZ;

    protected ProjectileEntity(EntityType<? extends ProjectileEntity> entityType, World world) {
        super(entityType, world);
    }

    public ProjectileEntity(EntityType<? extends ProjectileEntity> entityType, double d, double e, double f, double g, double h, double i, World world) {
        this(entityType, world);
        this.setPositionAndAngles(d, e, f, this.yaw, this.pitch);
        this.setPosition(d, e, f);
        double j = MathHelper.sqrt(g * g + h * h + i * i);
        this.accelerationX = g / j * 0.1;
        this.accelerationY = h / j * 0.1;
        this.accelerationZ = i / j * 0.1;
    }

    public ProjectileEntity(EntityType<? extends ProjectileEntity> entityType, LivingEntity livingEntity, double d, double e, double f, World world) {
        this(entityType, world);
        this.shooter = livingEntity;
        this.setPositionAndAngles(livingEntity.x, livingEntity.y, livingEntity.z, livingEntity.yaw, livingEntity.pitch);
        this.setPosition(this.x, this.y, this.z);
        this.m_28162558(Vec3d.ZERO);
        d += this.random.nextGaussian() * 0.4;
        e += this.random.nextGaussian() * 0.4;
        f += this.random.nextGaussian() * 0.4;
        double g = MathHelper.sqrt(d * d + e * e + f * f);
        this.accelerationX = d / g * 0.1;
        this.accelerationY = e / g * 0.1;
        this.accelerationZ = f / g * 0.1;
    }

    @Override
    protected void registerSyncedData() {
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
    public void tick() {
        if (this.world.isClient || (this.shooter == null || !this.shooter.removed) && this.world.isChunkLoaded(new BlockPos(this))) {
            super.tick();
            if (this.isBurning()) {
                this.setOnFireFor(1);
            }

            this.inAirTicks++;
            HitResult hitResult = ProjectileUtils.m_95380894(this, true, this.inAirTicks >= 25, this.shooter, C_17247191.C_72602206.COLLIDER);
            if (hitResult.getType() != HitResult.Type.MISS) {
                this.onHit(hitResult);
            }

            Vec3d vec3d = this.m_94091929();
            this.x = this.x + vec3d.x;
            this.y = this.y + vec3d.y;
            this.z = this.z + vec3d.z;
            ProjectileUtils.rotateTowardsMovement(this, 0.2F);
            float f = this.getDrag();
            if (this.isInWater()) {
                for (int i = 0; i < 4; i++) {
                    float g = 0.25F;
                    this.world
                        .addParticle(ParticleTypes.BUBBLE, this.x - vec3d.x * 0.25, this.y - vec3d.y * 0.25, this.z - vec3d.z * 0.25, vec3d.x, vec3d.y, vec3d.z);
                }

                f = 0.8F;
            }

            this.m_28162558(vec3d.add(this.accelerationX, this.accelerationY, this.accelerationZ).scale(f));
            this.world.addParticle(this.getParticleType(), this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
            this.setPosition(this.x, this.y, this.z);
        } else {
            this.remove();
        }
    }

    protected boolean isBurning() {
        return true;
    }

    protected ParticleOptions getParticleType() {
        return ParticleTypes.SMOKE;
    }

    protected float getDrag() {
        return 0.95F;
    }

    protected abstract void onHit(HitResult hitResult);

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        Vec3d vec3d = this.m_94091929();
        nbtCompound.put("direction", this.toNbtList(vec3d.x, vec3d.y, vec3d.z));
        nbtCompound.put("power", this.toNbtList(this.accelerationX, this.accelerationY, this.accelerationZ));
        nbtCompound.putInt("life", this.inBlockTicks);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("power", 9)) {
            NbtList nbtList = nbtCompound.getList("power", 6);
            if (nbtList.size() == 3) {
                this.accelerationX = nbtList.getDouble(0);
                this.accelerationY = nbtList.getDouble(1);
                this.accelerationZ = nbtList.getDouble(2);
            }
        }

        this.inBlockTicks = nbtCompound.getInt("life");
        if (nbtCompound.contains("direction", 9) && nbtCompound.getList("direction", 6).size() == 3) {
            NbtList nbtList2 = nbtCompound.getList("direction", 6);
            this.m_32166403(nbtList2.getDouble(0), nbtList2.getDouble(1), nbtList2.getDouble(2));
        } else {
            this.remove();
        }
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 1.0F;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        this.markDamaged();
        if (damageSource.getAttacker() != null) {
            Vec3d vec3d = damageSource.getAttacker().getLookVector();
            this.m_28162558(vec3d);
            this.accelerationX = vec3d.x * 0.1;
            this.accelerationY = vec3d.y * 0.1;
            this.accelerationZ = vec3d.z * 0.1;
            if (damageSource.getAttacker() instanceof LivingEntity) {
                this.shooter = (LivingEntity)damageSource.getAttacker();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    public Packet<?> m_00781305() {
        int i = this.shooter == null ? 0 : this.shooter.getNetworkId();
        return new AddEntityS2CPacket(
            this.getNetworkId(),
            this.getUuid(),
            this.x,
            this.y,
            this.z,
            this.pitch,
            this.yaw,
            this.getType(),
            i,
            new Vec3d(this.accelerationX, this.accelerationY, this.accelerationZ)
        );
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }
}

