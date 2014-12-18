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

    public ProjectileEntity(World var1) {
        super(var1);
        this.setSize(1.0F, 1.0F);
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.getShape().getAverageSideLength() * 4.0;
        if (Double.isNaN(var3)) {
            var3 = 4.0;
        }

        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public ProjectileEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1);
        this.setSize(1.0F, 1.0F);
        this.setPositionAndAngles(var2, var4, var6, this.yaw, this.pitch);
        this.setPosition(var2, var4, var6);
        double var14 = MathHelper.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
        this.accelerationX = var8 / var14 * 0.1;
        this.accelerationY = var10 / var14 * 0.1;
        this.accelerationZ = var12 / var14 * 0.1;
    }

    public ProjectileEntity(World var1, LivingEntity var2, double var3, double var5, double var7) {
        super(var1);
        this.shooter = var2;
        this.setSize(1.0F, 1.0F);
        this.setPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.setPosition(this.x, this.y, this.z);
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        var3 += this.random.nextGaussian() * 0.4;
        var5 += this.random.nextGaussian() * 0.4;
        var7 += this.random.nextGaussian() * 0.4;
        double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
        this.accelerationX = var3 / var9 * 0.1;
        this.accelerationY = var5 / var9 * 0.1;
        this.accelerationZ = var7 / var9 * 0.1;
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

            Vec3d var1 = new Vec3d(this.x, this.y, this.z);
            Vec3d var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult var3 = this.world.rayTrace(var1, var2);
            var1 = new Vec3d(this.x, this.y, this.z);
            var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = new Vec3d(var3.facePos.x, var3.facePos.y, var3.facePos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var9 = (Entity)var5.get(var8);
                if (var9.hasCollision() && (!var9.is(this.shooter) || this.inAirTicks >= 25)) {
                    float var10 = 0.3F;
                    Box var11 = var9.getShape().grown(var10, var10, var10);
                    HitResult var12 = var11.clip(var1, var2);
                    if (var12 != null) {
                        double var13 = var1.squaredDistanceTo(var12.facePos);
                        if (var13 < var6 || var6 == 0.0) {
                            var4 = var9;
                            var6 = var13;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new HitResult(var4);
            }

            if (var3 != null) {
                this.onHit(var3);
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float var17 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.fastAtan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) + 90.0F;
            this.pitch = (float)(MathHelper.fastAtan2(var17, this.velocityY) * 180.0 / (float) Math.PI) - 90.0F;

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
            float var18 = this.getDrag();
            if (this.isInWater()) {
                for (int var19 = 0; var19 < 4; var19++) {
                    float var20 = 0.25F;
                    this.world
                        .addParticle(
                            ParticleType.WATER_BUBBLE,
                            this.x - this.velocityX * var20,
                            this.y - this.velocityY * var20,
                            this.z - this.velocityZ * var20,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                var18 = 0.8F;
            }

            this.velocityX = this.velocityX + this.accelerationX;
            this.velocityY = this.velocityY + this.accelerationY;
            this.velocityZ = this.velocityZ + this.accelerationZ;
            this.velocityX *= var18;
            this.velocityY *= var18;
            this.velocityZ *= var18;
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
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        Identifier var2 = (Identifier)Block.REGISTRY.getKey(this.block);
        var1.putString("inTile", var2 == null ? "" : var2.toString());
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        var1.put("direction", this.toNbtList(this.velocityX, this.velocityY, this.velocityZ));
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        if (var1.contains("inTile", 8)) {
            this.block = Block.byKey(var1.getString("inTile"));
        } else {
            this.block = Block.byId(var1.getByte("inTile") & 255);
        }

        this.inGround = var1.getByte("inGround") == 1;
        if (var1.contains("direction", 9)) {
            NbtList var2 = var1.getList("direction", 6);
            this.velocityX = var2.getDouble(0);
            this.velocityY = var2.getDouble(1);
            this.velocityZ = var2.getDouble(2);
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
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        this.markDamaged();
        if (var1.getAttacker() != null) {
            Vec3d var3 = var1.getAttacker().getLookVector();
            if (var3 != null) {
                this.velocityX = var3.x;
                this.velocityY = var3.y;
                this.velocityZ = var3.z;
                this.accelerationX = this.velocityX * 0.1;
                this.accelerationY = this.velocityY * 0.1;
                this.accelerationZ = this.velocityZ * 0.1;
            }

            if (var1.getAttacker() instanceof LivingEntity) {
                this.shooter = (LivingEntity)var1.getAttacker();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public float getBrightness(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        return 15728880;
    }
}

