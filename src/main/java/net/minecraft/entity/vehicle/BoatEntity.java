package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BoatEntity extends Entity {
    private boolean field_3877 = true;
    private double field_3879 = 0.07;
    private int field_3880;
    private double field_3881;
    private double field_3882;
    private double field_3883;
    private double boatYaw;
    private double boatX;
    @Environment(EnvType.CLIENT)
    private double field_3886;
    @Environment(EnvType.CLIENT)
    private double field_3887;
    @Environment(EnvType.CLIENT)
    private double field_3878;

    public BoatEntity(World var1) {
        super(var1);
        this.inanimate = true;
        this.setBounds(1.5F, 0.6F);
        this.heightOffset = this.height / 2.0F;
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(17, new Integer(0));
        this.dataTracker.track(18, new Integer(1));
        this.dataTracker.track(19, new Float(0.0F));
    }

    @Override
    public Box getHardCollisionBox(Entity var1) {
        return var1.boundingBox;
    }

    @Override
    public Box getBox() {
        return this.boundingBox;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public BoatEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.updatePosition(var2, var4 + this.heightOffset, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.prevX = var2;
        this.prevY = var4;
        this.prevZ = var6;
    }

    @Override
    public double getMountedHeightOffset() {
        return this.height * 0.0 - 0.3F;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        if (!this.world.isClient && !this.removed) {
            this.setDamageWobbleSide(-this.getDamageWobbleSide());
            this.setBubbleWobbleTicks(10);
            this.setDamageWobbleStrength(this.getDamageWobbleStrength() + var2 * 10.0F);
            this.scheduleVelocityUpdate();
            boolean var3 = var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode;
            if (var3 || this.getDamageWobbleStrength() > 40.0F) {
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
        this.setDamageWobbleSide(-this.getDamageWobbleSide());
        this.setBubbleWobbleTicks(10);
        this.setDamageWobbleStrength(this.getDamageWobbleStrength() * 11.0F);
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getBubbleWobbleTicks() > 0) {
            this.setBubbleWobbleTicks(this.getBubbleWobbleTicks() - 1);
        }

        if (this.getDamageWobbleStrength() > 0.0F) {
            this.setDamageWobbleStrength(this.getDamageWobbleStrength() - 1.0F);
        }

        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        byte var1 = 5;
        double var2 = 0.0;

        for (int var4 = 0; var4 < var1; var4++) {
            double var5 = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (var4 + 0) / var1 - 0.125;
            double var7 = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (var4 + 1) / var1 - 0.125;
            Box var9 = Box.method_22400().method_22403(this.boundingBox.minX, var5, this.boundingBox.minZ, this.boundingBox.maxX, var7, this.boundingBox.maxZ);
            if (this.world.containsBlockWithMaterial(var9, Material.WATER)) {
                var2 += 1.0 / var1;
            }
        }

        double var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (var19 > 0.26249999999999996) {
            double var6 = Math.cos(this.yaw * Math.PI / 180.0);
            double var8 = Math.sin(this.yaw * Math.PI / 180.0);

            for (int var10 = 0; var10 < 1.0 + var19 * 60.0; var10++) {
                double var11 = this.random.nextFloat() * 2.0F - 1.0F;
                double var13 = (this.random.nextInt(2) * 2 - 1) * 0.7;
                if (this.random.nextBoolean()) {
                    double var15 = this.x - var6 * var11 * 0.8 + var8 * var13;
                    double var17 = this.z - var8 * var11 * 0.8 - var6 * var13;
                    this.world.spawnParticle("splash", var15, this.y - 0.125, var17, this.velocityX, this.velocityY, this.velocityZ);
                } else {
                    double var42 = this.x + var6 + var8 * var11 * 0.7;
                    double var43 = this.z + var8 - var6 * var11 * 0.7;
                    this.world.spawnParticle("splash", var42, this.y - 0.125, var43, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }

        if (this.world.isClient && this.field_3877) {
            if (this.field_3880 > 0) {
                double var23 = this.x + (this.field_3881 - this.x) / this.field_3880;
                double var31 = this.y + (this.field_3882 - this.y) / this.field_3880;
                double var36 = this.z + (this.field_3883 - this.z) / this.field_3880;
                double var40 = MathHelper.wrapDegrees(this.boatYaw - this.yaw);
                this.yaw = (float)(this.yaw + var40 / this.field_3880);
                this.pitch = (float)(this.pitch + (this.boatX - this.pitch) / this.field_3880);
                this.field_3880--;
                this.updatePosition(var23, var31, var36);
                this.setRotation(this.yaw, this.pitch);
            } else {
                double var24 = this.x + this.velocityX;
                double var32 = this.y + this.velocityY;
                double var37 = this.z + this.velocityZ;
                this.updatePosition(var24, var32, var37);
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
                double var20 = var2 * 2.0 - 1.0;
                this.velocityY += 0.04F * var20;
            } else {
                if (this.velocityY < 0.0) {
                    this.velocityY /= 2.0;
                }

                this.velocityY += 0.007F;
            }

            if (this.rider != null && this.rider instanceof LivingEntity) {
                LivingEntity var21 = (LivingEntity)this.rider;
                float var25 = this.rider.yaw + -var21.sidewaysSpeed * 90.0F;
                this.velocityX = this.velocityX + -Math.sin(var25 * (float) Math.PI / 180.0F) * this.field_3879 * var21.forwardSpeed * 0.05F;
                this.velocityZ = this.velocityZ + Math.cos(var25 * (float) Math.PI / 180.0F) * this.field_3879 * var21.forwardSpeed * 0.05F;
            }

            double var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var22 > 0.35) {
                double var26 = 0.35 / var22;
                this.velocityX *= var26;
                this.velocityZ *= var26;
                var22 = 0.35;
            }

            if (var22 > var19 && this.field_3879 < 0.35) {
                this.field_3879 = this.field_3879 + (0.35 - this.field_3879) / 35.0;
                if (this.field_3879 > 0.35) {
                    this.field_3879 = 0.35;
                }
            } else {
                this.field_3879 = this.field_3879 - (this.field_3879 - 0.07) / 35.0;
                if (this.field_3879 < 0.07) {
                    this.field_3879 = 0.07;
                }
            }

            for (int var27 = 0; var27 < 4; var27++) {
                int var33 = MathHelper.floor(this.x + (var27 % 2 - 0.5) * 0.8);
                int var34 = MathHelper.floor(this.z + (var27 / 2 - 0.5) * 0.8);

                for (int var38 = 0; var38 < 2; var38++) {
                    int var12 = MathHelper.floor(this.y) + var38;
                    Block var41 = this.world.getBlock(var33, var12, var34);
                    if (var41 == Blocks.SNOW_LAYER) {
                        this.world.method_4722(var33, var12, var34);
                        this.horizontalCollision = false;
                    } else if (var41 == Blocks.LILY_PAD) {
                        this.world.method_4715(var33, var12, var34, true);
                        this.horizontalCollision = false;
                    }
                }
            }

            if (this.onGround) {
                this.velocityX *= 0.5;
                this.velocityY *= 0.5;
                this.velocityZ *= 0.5;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.horizontalCollision || !(var19 > 0.2)) {
                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            } else if (!this.world.isClient && !this.removed) {
                this.remove();

                for (int var28 = 0; var28 < 3; var28++) {
                    this.dropItem(Item.fromBlock(Blocks.PLANKS), 1, 0.0F);
                }

                for (int var29 = 0; var29 < 2; var29++) {
                    this.dropItem(Items.STICK, 1, 0.0F);
                }
            }

            this.pitch = 0.0F;
            double var30 = this.yaw;
            double var35 = this.prevX - this.x;
            double var39 = this.prevZ - this.z;
            if (var35 * var35 + var39 * var39 > 0.001) {
                var30 = (float)(Math.atan2(var39, var35) * 180.0 / Math.PI);
            }

            double var14 = MathHelper.wrapDegrees(var30 - this.yaw);
            if (var14 > 20.0) {
                var14 = 20.0;
            }

            if (var14 < -20.0) {
                var14 = -20.0;
            }

            this.yaw = (float)(this.yaw + var14);
            this.setRotation(this.yaw, this.pitch);
            if (!this.world.isClient) {
                List var16 = this.world.getEntitiesIn(this, this.boundingBox.expand(0.2F, 0.0, 0.2F));
                if (var16 != null && !var16.isEmpty()) {
                    for (int var44 = 0; var44 < var16.size(); var44++) {
                        Entity var18 = (Entity)var16.get(var44);
                        if (var18 != this.rider && var18.isPushable() && var18 instanceof BoatEntity) {
                            var18.pushAwayFrom(this);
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
    public void method_2488(double var1, double var3, double var5, float var7, float var8, int var9) {
        if (this.field_3877) {
            this.field_3880 = var9 + 5;
        } else {
            double var10 = var1 - this.x;
            double var12 = var3 - this.y;
            double var14 = var5 - this.z;
            double var16 = var10 * var10 + var12 * var12 + var14 * var14;
            if (!(var16 > 1.0)) {
                return;
            }

            this.field_3880 = 3;
        }

        this.field_3881 = var1;
        this.field_3882 = var3;
        this.field_3883 = var5;
        this.boatYaw = var7;
        this.boatX = var8;
        this.velocityX = this.field_3886;
        this.velocityY = this.field_3887;
        this.velocityZ = this.field_3878;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.field_3886 = this.velocityX = var1;
        this.field_3887 = this.velocityY = var3;
        this.field_3878 = this.velocityZ = var5;
    }

    @Override
    public void updatePassengerPosition() {
        if (this.rider != null) {
            double var1 = Math.cos(this.yaw * Math.PI / 180.0) * 0.4;
            double var3 = Math.sin(this.yaw * Math.PI / 180.0) * 0.4;
            this.rider.updatePosition(this.x + var1, this.y + this.getMountedHeightOffset() + this.rider.getHeightOffset(), this.z + var3);
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        if (this.rider != null && this.rider instanceof PlayerEntity && this.rider != var1) {
            return true;
        }

        if (!this.world.isClient) {
            var1.startRiding(this);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return 0.0F;
    }

    @Override
    protected void method_2489(double var1, boolean var3) {
        int var4 = MathHelper.floor(this.x);
        int var5 = MathHelper.floor(this.y);
        int var6 = MathHelper.floor(this.z);
        if (var3) {
            if (this.fallDistance > 3.0F) {
                this.method_2490(this.fallDistance);
                if (!this.world.isClient && !this.removed) {
                    this.remove();

                    for (int var7 = 0; var7 < 3; var7++) {
                        this.dropItem(Item.fromBlock(Blocks.PLANKS), 1, 0.0F);
                    }

                    for (int var8 = 0; var8 < 2; var8++) {
                        this.dropItem(Items.STICK, 1, 0.0F);
                    }
                }

                this.fallDistance = 0.0F;
            }
        } else if (this.world.getBlock(var4, var5 - 1, var6).getMaterial() != Material.WATER && var1 < 0.0) {
            this.fallDistance = (float)(this.fallDistance - var1);
        }
    }

    public void setDamageWobbleStrength(float var1) {
        this.dataTracker.setProperty(19, var1);
    }

    public float getDamageWobbleStrength() {
        return this.dataTracker.getFloat(19);
    }

    public void setBubbleWobbleTicks(int var1) {
        this.dataTracker.setProperty(17, var1);
    }

    public int getBubbleWobbleTicks() {
        return this.dataTracker.getInt(17);
    }

    public void setDamageWobbleSide(int var1) {
        this.dataTracker.setProperty(18, var1);
    }

    public int getDamageWobbleSide() {
        return this.dataTracker.getInt(18);
    }

    @Environment(EnvType.CLIENT)
    public void method_3052(boolean var1) {
        this.field_3877 = var1;
    }
}

