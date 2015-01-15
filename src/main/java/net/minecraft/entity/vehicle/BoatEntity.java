package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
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
        return var1.getBoundingBox();
    }

    @Override
    public Box getBox() {
        return this.getBoundingBox();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public BoatEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.updatePosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.prevX = var2;
        this.prevY = var4;
        this.prevZ = var6;
    }

    @Override
    public double getMountedHeightOffset() {
        return -0.3;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (!this.world.isClient && !this.removed) {
            if (this.rider != null && this.rider == var1.getAttacker() && var1 instanceof ProjectileDamageSource) {
                return false;
            }

            this.setDamageWobbleSide(-this.getDamageWobbleSide());
            this.setBubbleWobbleTicks(10);
            this.setDamageWobbleStrength(this.getDamageWobbleStrength() + var2 * 10.0F);
            this.scheduleVelocityUpdate();
            boolean var3 = var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode;
            if (var3 || this.getDamageWobbleStrength() > 40.0F) {
                if (this.rider != null) {
                    this.rider.startRiding(this);
                }

                if (!var3 && this.world.getGameRules().getBoolean("doEntityDrops")) {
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
            double var5 = this.getBoundingBox().minY + (this.getBoundingBox().maxY - this.getBoundingBox().minY) * (var4 + 0) / var1 - 0.125;
            double var7 = this.getBoundingBox().minY + (this.getBoundingBox().maxY - this.getBoundingBox().minY) * (var4 + 1) / var1 - 0.125;
            Box var9 = new Box(this.getBoundingBox().minX, var5, this.getBoundingBox().minZ, this.getBoundingBox().maxX, var7, this.getBoundingBox().maxZ);
            if (this.world.containsBlockWithMaterial(var9, Material.WATER)) {
                var2 += 1.0 / var1;
            }
        }

        double var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (var19 > 0.2975) {
            double var6 = Math.cos(this.yaw * Math.PI / 180.0);
            double var8 = Math.sin(this.yaw * Math.PI / 180.0);

            for (int var10 = 0; var10 < 1.0 + var19 * 60.0; var10++) {
                double var11 = this.random.nextFloat() * 2.0F - 1.0F;
                double var13 = (this.random.nextInt(2) * 2 - 1) * 0.7;
                if (this.random.nextBoolean()) {
                    double var15 = this.x - var6 * var11 * 0.8 + var8 * var13;
                    double var17 = this.z - var8 * var11 * 0.8 - var6 * var13;
                    this.world.addParticle(ParticleType.WATER, var15, this.y - 0.125, var17, this.velocityX, this.velocityY, this.velocityZ);
                } else {
                    double var43 = this.x + var6 + var8 * var11 * 0.7;
                    double var44 = this.z + var8 - var6 * var11 * 0.7;
                    this.world.addParticle(ParticleType.WATER, var43, this.y - 0.125, var44, this.velocityX, this.velocityY, this.velocityZ);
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

            if (this.rider instanceof LivingEntity) {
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
                    BlockPos var41 = new BlockPos(var33, var12, var34);
                    Block var14 = this.world.getBlockState(var41).getBlock();
                    if (var14 == Blocks.SNOW_LAYER) {
                        this.world.setAir(var41);
                        this.horizontalCollision = false;
                    } else if (var14 == Blocks.LILY_PAD) {
                        this.world.removeBlock(var41, true);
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
            if (!this.horizontalCollision || !(var19 > 0.2975)) {
                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            } else if (!this.world.isClient && !this.removed) {
                this.remove();
                if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                    for (int var28 = 0; var28 < 3; var28++) {
                        this.dropItem(Item.fromBlock(Blocks.PLANKS), 1, 0.0F);
                    }

                    for (int var29 = 0; var29 < 2; var29++) {
                        this.dropItem(Items.STICK, 1, 0.0F);
                    }
                }
            }

            this.pitch = 0.0F;
            double var30 = this.yaw;
            double var35 = this.prevX - this.x;
            double var39 = this.prevZ - this.z;
            if (var35 * var35 + var39 * var39 > 0.001) {
                var30 = (float)(MathHelper.atan2(var39, var35) * 180.0 / Math.PI);
            }

            double var42 = MathHelper.wrapDegrees(var30 - this.yaw);
            if (var42 > 20.0) {
                var42 = 20.0;
            }

            if (var42 < -20.0) {
                var42 = -20.0;
            }

            this.yaw = (float)(this.yaw + var42);
            this.setRotation(this.yaw, this.pitch);
            if (!this.world.isClient) {
                List var16 = this.world.getEntitiesIn(this, this.getBoundingBox().expand(0.2F, 0.0, 0.2F));
                if (var16 != null && !var16.isEmpty()) {
                    for (int var45 = 0; var45 < var16.size(); var45++) {
                        Entity var18 = (Entity)var16.get(var45);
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
    public void updateTrackedPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        if (var10 && this.rider != null) {
            this.prevX = this.x = var1;
            this.prevY = this.y = var3;
            this.prevZ = this.z = var5;
            this.yaw = var7;
            this.pitch = var8;
            this.field_3880 = 0;
            this.updatePosition(var1, var3, var5);
            this.velocityX = this.field_3886 = 0.0;
            this.velocityY = this.field_3887 = 0.0;
            this.velocityZ = this.field_3878 = 0.0;
        } else {
            if (this.field_3877) {
                this.field_3880 = var9 + 5;
            } else {
                double var11 = var1 - this.x;
                double var13 = var3 - this.y;
                double var15 = var5 - this.z;
                double var17 = var11 * var11 + var13 * var13 + var15 * var15;
                if (!(var17 > 1.0)) {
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

    @Override
    protected void fall(double var1, boolean var3, Block var4, BlockPos var5) {
        if (var3) {
            if (this.fallDistance > 3.0F) {
                this.handleFallDamage(this.fallDistance, 1.0F);
                if (!this.world.isClient && !this.removed) {
                    this.remove();
                    if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                        for (int var6 = 0; var6 < 3; var6++) {
                            this.dropItem(Item.fromBlock(Blocks.PLANKS), 1, 0.0F);
                        }

                        for (int var7 = 0; var7 < 2; var7++) {
                            this.dropItem(Items.STICK, 1, 0.0F);
                        }
                    }
                }

                this.fallDistance = 0.0F;
            }
        } else if (this.world.getBlockState(new BlockPos(this).down()).getBlock().getMaterial() != Material.WATER && var1 < 0.0) {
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

