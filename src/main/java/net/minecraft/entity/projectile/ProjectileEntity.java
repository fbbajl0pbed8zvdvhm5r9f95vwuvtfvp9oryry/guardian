package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class ProjectileEntity extends Entity {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private int block = 0;
    private boolean inGround = false;
    public LivingEntity shooter;
    private int inBlockTicks;
    private int inAirTicks = 0;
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
        double var3 = this.shape.getAverageSideLength() * 4.0;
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
        this.eyeHeight = 0.0F;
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
        if (this.world.isMultiplayer || (this.shooter == null || !this.shooter.removed) && this.world.isChunkLoaded((int)this.x, (int)this.y, (int)this.z)) {
            super.tick();
            this.setOnFireFor(1);
            if (this.inGround) {
                int var1 = this.world.getBlock(this.blockX, this.blockY, this.blockZ);
                if (var1 == this.block) {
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

            Vec3d var15 = this.world.getVec3dPool().create(this.x, this.y, this.z);
            Vec3d var2 = this.world.getVec3dPool().create(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult var3 = this.world.rayTrace(var15, var2);
            var15 = this.world.getVec3dPool().create(this.x, this.y, this.z);
            var2 = this.world.getVec3dPool().create(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = this.world.getVec3dPool().create(var3.facePos.x, var3.facePos.y, var3.facePos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntities(this, this.shape.expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var9 = (Entity)var5.get(var8);
                if (var9.hasCollision() && (!var9.is(this.shooter) || this.inAirTicks >= 25)) {
                    float var10 = 0.3F;
                    Box var11 = var9.shape.grown(var10, var10, var10);
                    HitResult var12 = var11.clip(var15, var2);
                    if (var12 != null) {
                        double var13 = var15.distanceTo(var12.facePos);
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
            float var18 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(Math.atan2(this.velocityZ, this.velocityX) * 180.0 / (float) Math.PI) + 90.0F;
            this.pitch = (float)(Math.atan2(var18, this.velocityY) * 180.0 / (float) Math.PI) - 90.0F;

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
            float var19 = this.getDrag();
            if (this.isInWater()) {
                for (int var20 = 0; var20 < 4; var20++) {
                    float var21 = 0.25F;
                    this.world
                        .addParticle(
                            "bubble",
                            this.x - this.velocityX * var21,
                            this.y - this.velocityY * var21,
                            this.z - this.velocityZ * var21,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                var19 = 0.8F;
            }

            this.velocityX = this.velocityX + this.accelerationX;
            this.velocityY = this.velocityY + this.accelerationY;
            this.velocityZ = this.velocityZ + this.accelerationZ;
            this.velocityX *= var19;
            this.velocityY *= var19;
            this.velocityZ *= var19;
            this.world.addParticle("smoke", this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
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
        var1.putByte("inTile", (byte)this.block);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        var1.put("direction", this.toNbtList(this.velocityX, this.velocityY, this.velocityZ));
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        this.block = var1.getByte("inTile") & 255;
        this.inGround = var1.getByte("inGround") == 1;
        if (var1.contains("direction")) {
            NbtList var2 = var1.getList("direction");
            this.velocityX = ((NbtDouble)var2.get(0)).value;
            this.velocityY = ((NbtDouble)var2.get(1)).value;
            this.velocityZ = ((NbtDouble)var2.get(2)).value;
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
        if (this.isInvulnerable()) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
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

