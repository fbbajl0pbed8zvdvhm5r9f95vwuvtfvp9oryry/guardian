package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ExplosiveProjectileEntity extends Entity {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private int field_4048 = 0;
    private boolean inGround = false;
    public MobEntity field_4040;
    private int life;
    private int field_4041 = 0;
    public double powerX;
    public double powerY;
    public double powerZ;

    public ExplosiveProjectileEntity(World var1) {
        super(var1);
        this.setBounds(1.0F, 1.0F);
    }

    @Override
    protected void initDataTracker() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.boundingBox.getAverage() * 4.0;
        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public ExplosiveProjectileEntity(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1);
        this.setBounds(1.0F, 1.0F);
        this.refreshPositionAndAngles(var2, var4, var6, this.yaw, this.pitch);
        this.updatePosition(var2, var4, var6);
        double var14 = MathHelper.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
        this.powerX = var8 / var14 * 0.1;
        this.powerY = var10 / var14 * 0.1;
        this.powerZ = var12 / var14 * 0.1;
    }

    public ExplosiveProjectileEntity(World var1, MobEntity var2, double var3, double var5, double var7) {
        super(var1);
        this.field_4040 = var2;
        this.setBounds(1.0F, 1.0F);
        this.refreshPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.updatePosition(this.x, this.y, this.z);
        this.heightOffset = 0.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        var3 += this.random.nextGaussian() * 0.4;
        var5 += this.random.nextGaussian() * 0.4;
        var7 += this.random.nextGaussian() * 0.4;
        double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
        this.powerX = var3 / var9 * 0.1;
        this.powerY = var5 / var9 * 0.1;
        this.powerZ = var7 / var9 * 0.1;
    }

    @Override
    public void tick() {
        if (this.world.isClient || (this.field_4040 == null || !this.field_4040.removed) && this.world.isPosLoaded((int)this.x, (int)this.y, (int)this.z)) {
            super.tick();
            this.setOnFireFor(1);
            if (this.inGround) {
                int var1 = this.world.getBlock(this.blockX, this.blockY, this.blockZ);
                if (var1 == this.field_4048) {
                    this.life++;
                    if (this.life == 600) {
                        this.remove();
                    }

                    return;
                }

                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.life = 0;
                this.field_4041 = 0;
            } else {
                this.field_4041++;
            }

            Vec3d var15 = Vec3d.getVec3dPool().getOrCreate(this.x, this.y, this.z);
            Vec3d var2 = Vec3d.getVec3dPool().getOrCreate(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            BlockHitResult var3 = this.world.rayTrace(var15, var2);
            var15 = Vec3d.getVec3dPool().getOrCreate(this.x, this.y, this.z);
            var2 = Vec3d.getVec3dPool().getOrCreate(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = Vec3d.getVec3dPool().getOrCreate(var3.pos.x, var3.pos.y, var3.pos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntitiesIn(this, this.boundingBox.stretch(this.velocityX, this.velocityY, this.velocityZ).expand(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (Entity var9 : var5) {
                if (var9.collides() && (!var9.isPartOf(this.field_4040) || this.field_4041 >= 25)) {
                    float var10 = 0.3F;
                    Box var11 = var9.boundingBox.expand(var10, var10, var10);
                    BlockHitResult var12 = var11.method_585(var15, var2);
                    if (var12 != null) {
                        double var13 = var15.distanceTo(var12.pos);
                        if (var13 < var6 || var6 == 0.0) {
                            var4 = var9;
                            var6 = var13;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new BlockHitResult(var4);
            }

            if (var3 != null) {
                this.onEntityHit(var3);
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float var18 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(Math.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.pitch = (float)(Math.atan2(this.velocityY, var18) * 180.0 / (float) Math.PI);

            while (this.pitch - this.prevPitch < -180.0F) {
                this.prevPitch -= 360.0F;
            }

            while (this.pitch - this.prevPitch >= 180.0F) {
                this.prevPitch += 360.0F;
            }

            while (this.yaw - this.prevYaw < -180.0F) {
                this.prevYaw -= 360.0F;
            }

            while (this.yaw - this.prevYaw >= 180.0F) {
                this.prevYaw += 360.0F;
            }

            this.pitch = this.prevPitch + (this.pitch - this.prevPitch) * 0.2F;
            this.yaw = this.prevYaw + (this.yaw - this.prevYaw) * 0.2F;
            float var19 = 0.95F;
            if (this.isTouchingWater()) {
                for (int var20 = 0; var20 < 4; var20++) {
                    float var21 = 0.25F;
                    this.world
                        .spawnParticle(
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

            this.velocityX = this.velocityX + this.powerX;
            this.velocityY = this.velocityY + this.powerY;
            this.velocityZ = this.velocityZ + this.powerZ;
            this.velocityX *= var19;
            this.velocityY *= var19;
            this.velocityZ *= var19;
            this.world.spawnParticle("smoke", this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
            this.updatePosition(this.x, this.y, this.z);
        } else {
            this.remove();
        }
    }

    protected void onEntityHit(BlockHitResult var1) {
        if (!this.world.isClient) {
            if (var1.entity != null) {
                var1.entity.damage(DamageSource.fire(this, this.field_4040), 6);
            }

            this.world.method_3630(null, this.x, this.y, this.z, 1.0F, true);
            this.remove();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        var1.putByte("inTile", (byte)this.field_4048);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        var1.put("direction", this.toListNbt(this.velocityX, this.velocityY, this.velocityZ));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        this.field_4048 = var1.getByte("inTile") & 255;
        this.inGround = var1.getByte("inGround") == 1;
        if (var1.contains("direction")) {
            NbtList var2 = var1.getList("direction");
            this.velocityX = ((NbtDouble)var2.getItem(0)).value;
            this.velocityY = ((NbtDouble)var2.getItem(1)).value;
            this.velocityZ = ((NbtDouble)var2.getItem(2)).value;
        } else {
            this.remove();
        }
    }

    @Override
    public boolean collides() {
        return true;
    }

    @Override
    public float getTargetingMargin() {
        return 1.0F;
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        this.scheduleVelocityUpdate();
        if (var1.getAttacker() != null) {
            Vec3d var3 = var1.getAttacker().getRotation();
            if (var3 != null) {
                this.velocityX = var3.x;
                this.velocityY = var3.y;
                this.velocityZ = var3.z;
                this.powerX = this.velocityX * 0.1;
                this.powerY = this.velocityY * 0.1;
                this.powerZ = this.velocityZ * 0.1;
            }

            if (var1.getAttacker() instanceof MobEntity) {
                this.field_4040 = (MobEntity)var1.getAttacker();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }
}

