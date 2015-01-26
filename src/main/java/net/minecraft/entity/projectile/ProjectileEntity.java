package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class ProjectileEntity extends Entity {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block block;
    private boolean inGround;
    public LivingEntity shooter;
    private int inBlockTicks;
    private int inAirTicks;
    public double accelerationX;
    public double accelerationY;
    public double accelerationZ;

    public ProjectileEntity(World world) {
        super(world);
        this.setSize(1.0F, 1.0F);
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

    public ProjectileEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(world);
        this.setSize(1.0F, 1.0F);
        this.setPositionAndAngles(d, e, f, this.yaw, this.pitch);
        this.setPosition(d, e, f);
        double j = MathHelper.sqrt(g * g + h * h + i * i);
        this.accelerationX = g / j * 0.1;
        this.accelerationY = h / j * 0.1;
        this.accelerationZ = i / j * 0.1;
    }

    public ProjectileEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(world);
        this.shooter = livingEntity;
        this.setSize(1.0F, 1.0F);
        this.setPositionAndAngles(livingEntity.x, livingEntity.y, livingEntity.z, livingEntity.yaw, livingEntity.pitch);
        this.setPosition(this.x, this.y, this.z);
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        d += this.random.nextGaussian() * 0.4;
        e += this.random.nextGaussian() * 0.4;
        f += this.random.nextGaussian() * 0.4;
        double g = MathHelper.sqrt(d * d + e * e + f * f);
        this.accelerationX = d / g * 0.1;
        this.accelerationY = e / g * 0.1;
        this.accelerationZ = f / g * 0.1;
    }

    @Override
    public void tick() {
        if (this.world.isClient || (this.shooter == null || !this.shooter.removed) && this.world.isChunkLoaded(new BlockPos(this))) {
            super.tick();
            this.setOnFireFor(1);
            if (this.inGround) {
                if (this.world.getBlockState(new BlockPos(this.blockX, this.blockY, this.blockZ)).getBlock() == this.block) {
                    this.inBlockTicks++;
                    if (this.inBlockTicks == 600) {
                        this.remove();
                    }

                    return;
                }

                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            } else {
                this.inAirTicks++;
            }

            Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
            Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult hitResult = this.world.rayTrace(vec3d, vec3d2);
            vec3d = new Vec3d(this.x, this.y, this.z);
            vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (hitResult != null) {
                vec3d2 = new Vec3d(hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
            }

            Entity entity = null;
            List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double d = 0.0;

            for (int i = 0; i < list.size(); i++) {
                Entity entity2 = list.get(i);
                if (entity2.hasCollision() && (!entity2.is(this.shooter) || this.inAirTicks >= 25)) {
                    float f = 0.3F;
                    Box box = entity2.getShape().grown(f, f, f);
                    HitResult hitResult2 = box.clip(vec3d, vec3d2);
                    if (hitResult2 != null) {
                        double e = vec3d.squaredDistanceTo(hitResult2.facePos);
                        if (e < d || d == 0.0) {
                            entity = entity2;
                            d = e;
                        }
                    }
                }
            }

            if (entity != null) {
                hitResult = new HitResult(entity);
            }

            if (hitResult != null) {
                this.onHit(hitResult);
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float g = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.fastAtan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) + 90.0F;
            this.pitch = (float)(MathHelper.fastAtan2(g, this.velocityY) * 180.0 / (float) Math.PI) - 90.0F;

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

            this.pitch = this.lastPitch + (this.pitch - this.lastPitch) * 0.2F;
            this.yaw = this.lastYaw + (this.yaw - this.lastYaw) * 0.2F;
            float h = this.getDrag();
            if (this.isInWater()) {
                for (int j = 0; j < 4; j++) {
                    float k = 0.25F;
                    this.world
                        .addParticle(
                            ParticleType.WATER_BUBBLE,
                            this.x - this.velocityX * k,
                            this.y - this.velocityY * k,
                            this.z - this.velocityZ * k,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                h = 0.8F;
            }

            this.velocityX = this.velocityX + this.accelerationX;
            this.velocityY = this.velocityY + this.accelerationY;
            this.velocityZ = this.velocityZ + this.accelerationZ;
            this.velocityX *= h;
            this.velocityY *= h;
            this.velocityZ *= h;
            this.world.addParticle(ParticleType.SMOKE_NORMAL, this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
            this.setPosition(this.x, this.y, this.z);
        } else {
            this.remove();
        }
    }

    protected float getDrag() {
        return 0.95F;
    }

    protected abstract void onHit(HitResult hitResult);

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putShort("xTile", (short)this.blockX);
        nbtCompound.putShort("yTile", (short)this.blockY);
        nbtCompound.putShort("zTile", (short)this.blockZ);
        Identifier identifier = Block.REGISTRY.getKey(this.block);
        nbtCompound.putString("inTile", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        nbtCompound.put("direction", this.toNbtList(this.velocityX, this.velocityY, this.velocityZ));
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockX = nbtCompound.getShort("xTile");
        this.blockY = nbtCompound.getShort("yTile");
        this.blockZ = nbtCompound.getShort("zTile");
        if (nbtCompound.contains("inTile", 8)) {
            this.block = Block.byKey(nbtCompound.getString("inTile"));
        } else {
            this.block = Block.byId(nbtCompound.getByte("inTile") & 255);
        }

        this.inGround = nbtCompound.getByte("inGround") == 1;
        if (nbtCompound.contains("direction", 9)) {
            NbtList nbtList = nbtCompound.getList("direction", 6);
            this.velocityX = nbtList.getDouble(0);
            this.velocityY = nbtList.getDouble(1);
            this.velocityZ = nbtList.getDouble(2);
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
            if (vec3d != null) {
                this.velocityX = vec3d.x;
                this.velocityY = vec3d.y;
                this.velocityZ = vec3d.z;
                this.accelerationX = this.velocityX * 0.1;
                this.accelerationY = this.velocityY * 0.1;
                this.accelerationZ = this.velocityZ * 0.1;
            }

            if (damageSource.getAttacker() instanceof LivingEntity) {
                this.shooter = (LivingEntity)damageSource.getAttacker();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public float getBrightness(float f) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float f) {
        return 15728880;
    }
}

