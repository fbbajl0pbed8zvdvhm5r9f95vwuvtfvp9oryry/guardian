package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BoatEntity extends Entity {
    private boolean empty = true;
    private double speedBoost = 0.07;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityX;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityY;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityZ;

    public BoatEntity(World var1) {
        super(var1);
        this.blocksBuilding = true;
        this.setSize(1.5F, 0.6F);
        this.eyeHeight = this.height / 2.0F;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(17, new Integer(0));
        this.syncedData.register(18, new Integer(1));
        this.syncedData.register(19, new Integer(0));
    }

    @Override
    public Box getCollisionAgainstShape(Entity var1) {
        return var1.shape;
    }

    @Override
    public Box getCollisionShape() {
        return this.shape;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public BoatEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.setPosition(var2, var4 + this.eyeHeight, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
    }

    @Override
    public double getMountHeight() {
        return this.height * 0.0 - 0.3F;
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (!this.world.isMultiplayer && !this.removed) {
            this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
            this.setDamagedTimer(10);
            this.setDamage(this.getDamage() + var2 * 10);
            this.markDamaged();
            if (var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode) {
                this.setDamage(100);
            }

            if (this.getDamage() > 40) {
                if (this.rider != null) {
                    this.rider.startRiding(this);
                }

                this.dropItem(Item.BOAT.id, 1, 0.0F);
                this.remove();
            }

            return true;
        } else {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() * 11);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getDamagedTimer() > 0) {
            this.setDamagedTimer(this.getDamagedTimer() - 1);
        }

        if (this.getDamage() > 0) {
            this.setDamage(this.getDamage() - 1);
        }

        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        byte var1 = 5;
        double var2 = 0.0;

        for (int var4 = 0; var4 < var1; var4++) {
            double var5 = this.shape.minY + (this.shape.maxY - this.shape.minY) * (var4 + 0) / var1 - 0.125;
            double var7 = this.shape.minY + (this.shape.maxY - this.shape.minY) * (var4 + 1) / var1 - 0.125;
            Box var9 = Box.getPool().create(this.shape.minX, var5, this.shape.minZ, this.shape.maxX, var7, this.shape.maxZ);
            if (this.world.containsLiquid(var9, Material.WATER)) {
                var2 += 1.0 / var1;
            }
        }

        double var24 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (var24 > 0.26249999999999996) {
            double var6 = Math.cos(this.yaw * Math.PI / 180.0);
            double var8 = Math.sin(this.yaw * Math.PI / 180.0);

            for (int var10 = 0; var10 < 1.0 + var24 * 60.0; var10++) {
                double var11 = this.random.nextFloat() * 2.0F - 1.0F;
                double var13 = (this.random.nextInt(2) * 2 - 1) * 0.7;
                if (this.random.nextBoolean()) {
                    double var15 = this.x - var6 * var11 * 0.8 + var8 * var13;
                    double var17 = this.z - var8 * var11 * 0.8 - var6 * var13;
                    this.world.addParticle("splash", var15, this.y - 0.125, var17, this.velocityX, this.velocityY, this.velocityZ);
                } else {
                    double var39 = this.x + var6 + var8 * var11 * 0.7;
                    double var40 = this.z + var8 - var6 * var11 * 0.7;
                    this.world.addParticle("splash", var39, this.y - 0.125, var40, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }

        if (this.world.isMultiplayer && this.empty) {
            if (this.lerpSteps > 0) {
                double var27 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double var33 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double var36 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double var38 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + var38 / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(var27, var33, var36);
                this.setRotation(this.yaw, this.pitch);
            } else {
                double var28 = this.x + this.velocityX;
                double var34 = this.y + this.velocityY;
                double var37 = this.z + this.velocityZ;
                this.setPosition(var28, var34, var37);
                if (this.onGround) {
                    this.velocityX *= 0.5;
                    this.velocityY *= 0.5;
                    this.velocityZ *= 0.5;
                }

                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            }
        } else {
            if (var2 < 1.0) {
                double var25 = var2 * 2.0 - 1.0;
                this.velocityY += 0.04F * var25;
            } else {
                if (this.velocityY < 0.0) {
                    this.velocityY /= 2.0;
                }

                this.velocityY += 0.007F;
            }

            if (this.rider != null) {
                this.velocityX = this.velocityX + this.rider.velocityX * this.speedBoost;
                this.velocityZ = this.velocityZ + this.rider.velocityZ * this.speedBoost;
            }

            double var26 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var26 > 0.35) {
                double var29 = 0.35 / var26;
                this.velocityX *= var29;
                this.velocityZ *= var29;
                var26 = 0.35;
            }

            if (var26 > var24 && this.speedBoost < 0.35) {
                this.speedBoost = this.speedBoost + (0.35 - this.speedBoost) / 35.0;
                if (this.speedBoost > 0.35) {
                    this.speedBoost = 0.35;
                }
            } else {
                this.speedBoost = this.speedBoost - (this.speedBoost - 0.07) / 35.0;
                if (this.speedBoost < 0.07) {
                    this.speedBoost = 0.07;
                }
            }

            if (this.onGround) {
                this.velocityX *= 0.5;
                this.velocityY *= 0.5;
                this.velocityZ *= 0.5;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.collidingHorizontally || !(var24 > 0.2)) {
                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            } else if (!this.world.isMultiplayer) {
                this.remove();

                for (int var30 = 0; var30 < 3; var30++) {
                    this.dropItem(Block.PLANKS.id, 1, 0.0F);
                }

                for (int var31 = 0; var31 < 2; var31++) {
                    this.dropItem(Item.STICK.id, 1, 0.0F);
                }
            }

            this.pitch = 0.0F;
            double var32 = this.yaw;
            double var35 = this.lastX - this.x;
            double var12 = this.lastZ - this.z;
            if (var35 * var35 + var12 * var12 > 0.001) {
                var32 = (float)(Math.atan2(var12, var35) * 180.0 / Math.PI);
            }

            double var14 = MathHelper.wrapDegrees(var32 - this.yaw);
            if (var14 > 20.0) {
                var14 = 20.0;
            }

            if (var14 < -20.0) {
                var14 = -20.0;
            }

            this.yaw = (float)(this.yaw + var14);
            this.setRotation(this.yaw, this.pitch);
            if (!this.world.isMultiplayer) {
                List var16 = this.world.getEntities(this, this.shape.grown(0.2F, 0.0, 0.2F));
                if (var16 != null && !var16.isEmpty()) {
                    for (int var41 = 0; var41 < var16.size(); var41++) {
                        Entity var18 = (Entity)var16.get(var41);
                        if (var18 != this.rider && var18.isPushable() && var18 instanceof BoatEntity) {
                            var18.push(this);
                        }
                    }
                }

                for (int var42 = 0; var42 < 4; var42++) {
                    int var43 = MathHelper.floor(this.x + (var42 % 2 - 0.5) * 0.8);
                    int var19 = MathHelper.floor(this.z + (var42 / 2 - 0.5) * 0.8);

                    for (int var20 = 0; var20 < 2; var20++) {
                        int var21 = MathHelper.floor(this.y) + var20;
                        int var22 = this.world.getBlock(var43, var21, var19);
                        int var23 = this.world.getBlockMetadata(var43, var21, var19);
                        if (var22 == Block.SNOW_LAYER.id) {
                            this.world.setBlock(var43, var21, var19, 0);
                        } else if (var22 == Block.LILY_PAD.id) {
                            Block.LILY_PAD.dropItems(this.world, var43, var21, var19, var23, 0.3F, 0);
                            this.world.setBlock(var43, var21, var19, 0);
                        }
                    }
                }

                if (this.rider != null && this.rider.removed) {
                    this.rider = null;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        if (this.empty) {
            this.lerpSteps = var9 + 5;
        } else {
            double var10 = var1 - this.x;
            double var12 = var3 - this.y;
            double var14 = var5 - this.z;
            double var16 = var10 * var10 + var12 * var12 + var14 * var14;
            if (!(var16 > 1.0)) {
                return;
            }

            this.lerpSteps = 3;
        }

        this.lerpX = var1;
        this.lerpY = var3;
        this.lerpZ = var5;
        this.lerpYaw = var7;
        this.lerpPitch = var8;
        this.velocityX = this.lerpVelocityX;
        this.velocityY = this.lerpVelocityY;
        this.velocityZ = this.lerpVelocityZ;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double var1, double var3, double var5) {
        this.lerpVelocityX = this.velocityX = var1;
        this.lerpVelocityY = this.velocityY = var3;
        this.lerpVelocityZ = this.velocityZ = var5;
    }

    @Override
    public void updateRiderPositon() {
        if (this.rider != null) {
            double var1 = Math.cos(this.yaw * Math.PI / 180.0) * 0.4;
            double var3 = Math.sin(this.yaw * Math.PI / 180.0) * 0.4;
            this.rider.setPosition(this.x + var1, this.y + this.getMountHeight() + this.rider.getRideHeight(), this.z + var3);
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (this.rider != null && this.rider instanceof PlayerEntity && this.rider != var1) {
            return true;
        }

        if (!this.world.isMultiplayer) {
            var1.startRiding(this);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    public void setDamage(int var1) {
        this.syncedData.update(19, var1);
    }

    public int getDamage() {
        return this.syncedData.getInt(19);
    }

    public void setDamagedTimer(int var1) {
        this.syncedData.update(17, var1);
    }

    public int getDamagedTimer() {
        return this.syncedData.getInt(17);
    }

    public void setDamagedSwingDirection(int var1) {
        this.syncedData.update(18, var1);
    }

    public int getDamagedSwingDirection() {
        return this.syncedData.getInt(18);
    }

    @Environment(EnvType.CLIENT)
    public void setEmpty(boolean var1) {
        this.empty = var1;
    }
}

