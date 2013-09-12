package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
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
        this.syncedData.register(19, new Float(0.0F));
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
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (!this.world.isMultiplayer && !this.removed) {
            this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
            this.setDamagedTimer(10);
            this.setDamage(this.getDamage() + var2 * 10.0F);
            this.markDamaged();
            boolean var3 = var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode;
            if (var3 || this.getDamage() > 40.0F) {
                if (this.rider != null) {
                    this.rider.startRiding(this);
                }

                if (!var3) {
                    this.dropItem(Items.BOAT, 1, 0.0F);
                }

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
        this.setDamage(this.getDamage() * 11.0F);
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

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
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

        double var23 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (var23 > 0.26249999999999996) {
            double var6 = Math.cos(this.yaw * Math.PI / 180.0);
            double var8 = Math.sin(this.yaw * Math.PI / 180.0);

            for (int var10 = 0; var10 < 1.0 + var23 * 60.0; var10++) {
                double var11 = this.random.nextFloat() * 2.0F - 1.0F;
                double var13 = (this.random.nextInt(2) * 2 - 1) * 0.7;
                if (this.random.nextBoolean()) {
                    double var15 = this.x - var6 * var11 * 0.8 + var8 * var13;
                    double var17 = this.z - var8 * var11 * 0.8 - var6 * var13;
                    this.world.addParticle("splash", var15, this.y - 0.125, var17, this.velocityX, this.velocityY, this.velocityZ);
                } else {
                    double var41 = this.x + var6 + var8 * var11 * 0.7;
                    double var42 = this.z + var8 - var6 * var11 * 0.7;
                    this.world.addParticle("splash", var41, this.y - 0.125, var42, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }

        if (this.world.isMultiplayer && this.empty) {
            if (this.lerpSteps > 0) {
                double var27 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double var34 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double var38 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double var40 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + var40 / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(var27, var34, var38);
                this.setRotation(this.yaw, this.pitch);
            } else {
                double var28 = this.x + this.velocityX;
                double var35 = this.y + this.velocityY;
                double var39 = this.z + this.velocityZ;
                this.setPosition(var28, var35, var39);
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
                double var24 = var2 * 2.0 - 1.0;
                this.velocityY += 0.04F * var24;
            } else {
                if (this.velocityY < 0.0) {
                    this.velocityY /= 2.0;
                }

                this.velocityY += 0.007F;
            }

            if (this.rider != null && this.rider instanceof LivingEntity) {
                double var25 = ((LivingEntity)this.rider).forwardSpeed;
                if (var25 > 0.0) {
                    double var29 = -Math.sin(this.rider.yaw * (float) Math.PI / 180.0F);
                    double var36 = Math.cos(this.rider.yaw * (float) Math.PI / 180.0F);
                    this.velocityX = this.velocityX + var29 * this.speedBoost * 0.05F;
                    this.velocityZ = this.velocityZ + var36 * this.speedBoost * 0.05F;
                }
            }

            double var26 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var26 > 0.35) {
                double var30 = 0.35 / var26;
                this.velocityX *= var30;
                this.velocityZ *= var30;
                var26 = 0.35;
            }

            if (var26 > var23 && this.speedBoost < 0.35) {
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
            if (!this.collidingHorizontally || !(var23 > 0.2)) {
                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            } else if (!this.world.isMultiplayer && !this.removed) {
                this.remove();

                for (int var31 = 0; var31 < 3; var31++) {
                    this.dropItem(Item.byBlock(Blocks.PLANKS), 1, 0.0F);
                }

                for (int var32 = 0; var32 < 2; var32++) {
                    this.dropItem(Items.STICK, 1, 0.0F);
                }
            }

            this.pitch = 0.0F;
            double var33 = this.yaw;
            double var37 = this.lastX - this.x;
            double var12 = this.lastZ - this.z;
            if (var37 * var37 + var12 * var12 > 0.001) {
                var33 = (float)(Math.atan2(var12, var37) * 180.0 / Math.PI);
            }

            double var14 = MathHelper.wrapDegrees(var33 - this.yaw);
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
                    for (int var43 = 0; var43 < var16.size(); var43++) {
                        Entity var18 = (Entity)var16.get(var43);
                        if (var18 != this.rider && var18.isPushable() && var18 instanceof BoatEntity) {
                            var18.push(this);
                        }
                    }
                }

                for (int var44 = 0; var44 < 4; var44++) {
                    int var45 = MathHelper.floor(this.x + (var44 % 2 - 0.5) * 0.8);
                    int var19 = MathHelper.floor(this.z + (var44 / 2 - 0.5) * 0.8);

                    for (int var20 = 0; var20 < 2; var20++) {
                        int var21 = MathHelper.floor(this.y) + var20;
                        Block var22 = this.world.getBlock(var45, var21, var19);
                        if (var22 == Blocks.SNOW_LAYER) {
                            this.world.removeBlock(var45, var21, var19);
                        } else if (var22 == Blocks.LILY_PAD) {
                            this.world.breakBlock(var45, var21, var19, true);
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

    public void setDamage(float var1) {
        this.syncedData.update(19, var1);
    }

    public float getDamage() {
        return this.syncedData.getFloat(19);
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

