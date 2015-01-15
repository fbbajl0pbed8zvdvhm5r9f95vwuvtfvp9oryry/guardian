package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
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
        return var1.getShape();
    }

    @Override
    public Box getCollisionShape() {
        return this.getShape();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public BoatEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.setPosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
    }

    @Override
    public double getMountHeight() {
        return -0.3;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (!this.world.isClient && !this.removed) {
            if (this.rider != null && this.rider == var1.getAttacker() && var1 instanceof ProjectileDamageSource) {
                return false;
            }

            this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
            this.setDamagedTimer(10);
            this.setDamage(this.getDamage() + var2 * 10.0F);
            this.markDamaged();
            boolean var3 = var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode;
            if (var3 || this.getDamage() > 40.0F) {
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
            double var5 = this.getShape().minY + (this.getShape().maxY - this.getShape().minY) * (var4 + 0) / var1 - 0.125;
            double var7 = this.getShape().minY + (this.getShape().maxY - this.getShape().minY) * (var4 + 1) / var1 - 0.125;
            Box var9 = new Box(this.getShape().minX, var5, this.getShape().minZ, this.getShape().maxX, var7, this.getShape().maxZ);
            if (this.world.containsLiquid(var9, Material.WATER)) {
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
                    this.world.addParticle(ParticleType.WATER_SPLASH, var15, this.y - 0.125, var17, this.velocityX, this.velocityY, this.velocityZ);
                } else {
                    double var43 = this.x + var6 + var8 * var11 * 0.7;
                    double var44 = this.z + var8 - var6 * var11 * 0.7;
                    this.world.addParticle(ParticleType.WATER_SPLASH, var43, this.y - 0.125, var44, this.velocityX, this.velocityY, this.velocityZ);
                }
            }
        }

        if (this.world.isClient && this.empty) {
            if (this.lerpSteps > 0) {
                double var23 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double var31 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double var36 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double var40 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + var40 / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(var23, var31, var36);
                this.setRotation(this.yaw, this.pitch);
            } else {
                double var24 = this.x + this.velocityX;
                double var32 = this.y + this.velocityY;
                double var37 = this.z + this.velocityZ;
                this.setPosition(var24, var32, var37);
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
                this.velocityX = this.velocityX + -Math.sin(var25 * (float) Math.PI / 180.0F) * this.speedBoost * var21.forwardSpeed * 0.05F;
                this.velocityZ = this.velocityZ + Math.cos(var25 * (float) Math.PI / 180.0F) * this.speedBoost * var21.forwardSpeed * 0.05F;
            }

            double var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var22 > 0.35) {
                double var26 = 0.35 / var22;
                this.velocityX *= var26;
                this.velocityZ *= var26;
                var22 = 0.35;
            }

            if (var22 > var19 && this.speedBoost < 0.35) {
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

            for (int var27 = 0; var27 < 4; var27++) {
                int var33 = MathHelper.floor(this.x + (var27 % 2 - 0.5) * 0.8);
                int var34 = MathHelper.floor(this.z + (var27 / 2 - 0.5) * 0.8);

                for (int var38 = 0; var38 < 2; var38++) {
                    int var12 = MathHelper.floor(this.y) + var38;
                    BlockPos var41 = new BlockPos(var33, var12, var34);
                    Block var14 = this.world.getBlockState(var41).getBlock();
                    if (var14 == Blocks.SNOW_LAYER) {
                        this.world.removeBlock(var41);
                        this.collidingHorizontally = false;
                    } else if (var14 == Blocks.LILY_PAD) {
                        this.world.breakBlock(var41, true);
                        this.collidingHorizontally = false;
                    }
                }
            }

            if (this.onGround) {
                this.velocityX *= 0.5;
                this.velocityY *= 0.5;
                this.velocityZ *= 0.5;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.collidingHorizontally || !(var19 > 0.2975)) {
                this.velocityX *= 0.99F;
                this.velocityY *= 0.95F;
                this.velocityZ *= 0.99F;
            } else if (!this.world.isClient && !this.removed) {
                this.remove();
                if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                    for (int var28 = 0; var28 < 3; var28++) {
                        this.dropItem(Item.byBlock(Blocks.PLANKS), 1, 0.0F);
                    }

                    for (int var29 = 0; var29 < 2; var29++) {
                        this.dropItem(Items.STICK, 1, 0.0F);
                    }
                }
            }

            this.pitch = 0.0F;
            double var30 = this.yaw;
            double var35 = this.lastX - this.x;
            double var39 = this.lastZ - this.z;
            if (var35 * var35 + var39 * var39 > 0.001) {
                var30 = (float)(MathHelper.fastAtan2(var39, var35) * 180.0 / Math.PI);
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
                List var16 = this.world.getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F));
                if (var16 != null && !var16.isEmpty()) {
                    for (int var45 = 0; var45 < var16.size(); var45++) {
                        Entity var18 = (Entity)var16.get(var45);
                        if (var18 != this.rider && var18.isPushable() && var18 instanceof BoatEntity) {
                            var18.push(this);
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
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        if (var10 && this.rider != null) {
            this.lastX = this.x = var1;
            this.lastY = this.y = var3;
            this.lastZ = this.z = var5;
            this.yaw = var7;
            this.pitch = var8;
            this.lerpSteps = 0;
            this.setPosition(var1, var3, var5);
            this.velocityX = this.lerpVelocityX = 0.0;
            this.velocityY = this.lerpVelocityY = 0.0;
            this.velocityZ = this.lerpVelocityZ = 0.0;
        } else {
            if (this.empty) {
                this.lerpSteps = var9 + 5;
            } else {
                double var11 = var1 - this.x;
                double var13 = var3 - this.y;
                double var15 = var5 - this.z;
                double var17 = var11 * var11 + var13 * var13 + var15 * var15;
                if (!(var17 > 1.0)) {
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

        if (!this.world.isClient) {
            var1.startRiding(this);
        }

        return true;
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3, Block var4, BlockPos var5) {
        if (var3) {
            if (this.fallDistance > 3.0F) {
                this.takeFallDamage(this.fallDistance, 1.0F);
                if (!this.world.isClient && !this.removed) {
                    this.remove();
                    if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                        for (int var6 = 0; var6 < 3; var6++) {
                            this.dropItem(Item.byBlock(Blocks.PLANKS), 1, 0.0F);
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

