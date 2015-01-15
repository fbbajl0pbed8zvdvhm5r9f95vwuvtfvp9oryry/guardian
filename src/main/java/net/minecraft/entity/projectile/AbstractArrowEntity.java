package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbstractArrowEntity extends Entity implements Projectile {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block block;
    private int blockData;
    private boolean inGround;
    public int pickup;
    public int shake;
    public Entity owner;
    private int life;
    private int field_4022;
    private double damage = 2.0;
    private int punch;

    public AbstractArrowEntity(World var1) {
        super(var1);
        this.renderDistanceMultiplier = 10.0;
        this.setBounds(0.5F, 0.5F);
    }

    public AbstractArrowEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.renderDistanceMultiplier = 10.0;
        this.setBounds(0.5F, 0.5F);
        this.updatePosition(var2, var4, var6);
    }

    public AbstractArrowEntity(World var1, LivingEntity var2, LivingEntity var3, float var4, float var5) {
        super(var1);
        this.renderDistanceMultiplier = 10.0;
        this.owner = var2;
        if (var2 instanceof PlayerEntity) {
            this.pickup = 1;
        }

        this.y = var2.y + var2.getEyeHeight() - 0.1F;
        double var6 = var3.x - var2.x;
        double var8 = var3.getBoundingBox().minY + var3.height / 3.0F - this.y;
        double var10 = var3.z - var2.z;
        double var12 = MathHelper.sqrt(var6 * var6 + var10 * var10);
        if (!(var12 < 1.0E-7)) {
            float var14 = (float)(MathHelper.atan2(var10, var6) * 180.0 / (float) Math.PI) - 90.0F;
            float var15 = (float)(-(MathHelper.atan2(var8, var12) * 180.0 / (float) Math.PI));
            double var16 = var6 / var12;
            double var18 = var10 / var12;
            this.refreshPositionAndAngles(var2.x + var16, this.y, var2.z + var18, var14, var15);
            float var20 = (float)(var12 * 0.2F);
            this.setVelocity(var6, var8 + var20, var10, var4, var5);
        }
    }

    public AbstractArrowEntity(World var1, LivingEntity var2, float var3) {
        super(var1);
        this.renderDistanceMultiplier = 10.0;
        this.owner = var2;
        if (var2 instanceof PlayerEntity) {
            this.pickup = 1;
        }

        this.setBounds(0.5F, 0.5F);
        this.refreshPositionAndAngles(var2.x, var2.y + var2.getEyeHeight(), var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.updatePosition(this.x, this.y, this.z);
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI);
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI);
        this.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI);
        this.setVelocity(this.velocityX, this.velocityY, this.velocityZ, var3 * 1.5F, 1.0F);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(16, (byte)0);
    }

    @Override
    public void setVelocity(double var1, double var3, double var5, float var7, float var8) {
        float var9 = MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5);
        var1 /= var9;
        var3 /= var9;
        var5 /= var9;
        var1 += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075F * var8;
        var3 += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075F * var8;
        var5 += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075F * var8;
        var1 *= var7;
        var3 *= var7;
        var5 *= var7;
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        float var10 = MathHelper.sqrt(var1 * var1 + var5 * var5);
        this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.life = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void updateTrackedPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        this.updatePosition(var1, var3, var5);
        this.setRotation(var7, var8);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.prevPitch == 0.0F && this.prevYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var7) * 180.0 / (float) Math.PI);
            this.prevPitch = this.pitch;
            this.prevYaw = this.yaw;
            this.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            this.life = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.prevPitch == 0.0F && this.prevYaw == 0.0F) {
            float var1 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.prevYaw = this.yaw = (float)(MathHelper.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.prevPitch = this.pitch = (float)(MathHelper.atan2(this.velocityY, var1) * 180.0 / (float) Math.PI);
        }

        BlockPos var18 = new BlockPos(this.blockX, this.blockY, this.blockZ);
        BlockState var2 = this.world.getBlockState(var18);
        Block var3 = var2.getBlock();
        if (var3.getMaterial() != Material.AIR) {
            var3.setBoundingBox(this.world, var18);
            Box var4 = var3.getCollisionBox(this.world, var18, var2);
            if (var4 != null && var4.contains(new Vec3d(this.x, this.y, this.z))) {
                this.inGround = true;
            }
        }

        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            int var22 = var3.getData(var2);
            if (var3 == this.block && var22 == this.blockData) {
                this.life++;
                if (this.life >= 1200) {
                    this.remove();
                }
            } else {
                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.life = 0;
                this.field_4022 = 0;
            }
        } else {
            this.field_4022++;
            Vec3d var20 = new Vec3d(this.x, this.y, this.z);
            Vec3d var5 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            BlockHitResult var6 = this.world.rayTrace(var20, var5, false, true, false);
            var20 = new Vec3d(this.x, this.y, this.z);
            var5 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var6 != null) {
                var5 = new Vec3d(var6.pos.x, var6.pos.y, var6.pos.z);
            }

            Entity var7 = null;
            List var8 = this.world.getEntitiesIn(this, this.getBoundingBox().stretch(this.velocityX, this.velocityY, this.velocityZ).expand(1.0, 1.0, 1.0));
            double var9 = 0.0;

            for (int var11 = 0; var11 < var8.size(); var11++) {
                Entity var12 = (Entity)var8.get(var11);
                if (var12.collides() && (var12 != this.owner || this.field_4022 >= 5)) {
                    float var13 = 0.3F;
                    Box var14 = var12.getBoundingBox().expand(var13, var13, var13);
                    BlockHitResult var15 = var14.method_585(var20, var5);
                    if (var15 != null) {
                        double var16 = var20.squaredDistanceTo(var15.pos);
                        if (var16 < var9 || var9 == 0.0) {
                            var7 = var12;
                            var9 = var16;
                        }
                    }
                }
            }

            if (var7 != null) {
                var6 = new BlockHitResult(var7);
            }

            if (var6 != null && var6.entity != null && var6.entity instanceof PlayerEntity) {
                PlayerEntity var24 = (PlayerEntity)var6.entity;
                if (var24.abilities.invulnerable || this.owner instanceof PlayerEntity && !((PlayerEntity)this.owner).shouldDamagePlayer(var24)) {
                    var6 = null;
                }
            }

            if (var6 != null) {
                if (var6.entity != null) {
                    float var25 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
                    int var29 = MathHelper.ceil(var25 * this.damage);
                    if (this.isCritical()) {
                        var29 += this.random.nextInt(var29 / 2 + 2);
                    }

                    DamageSource var32;
                    if (this.owner == null) {
                        var32 = DamageSource.arrow(this, this);
                    } else {
                        var32 = DamageSource.arrow(this, this.owner);
                    }

                    if (this.isOnFire() && !(var6.entity instanceof EndermanEntity)) {
                        var6.entity.setOnFireFor(5);
                    }

                    if (var6.entity.damage(var32, var29)) {
                        if (var6.entity instanceof LivingEntity) {
                            LivingEntity var34 = (LivingEntity)var6.entity;
                            if (!this.world.isClient) {
                                var34.setStuckArrows(var34.getStuckArrows() + 1);
                            }

                            if (this.punch > 0) {
                                float var36 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                                if (var36 > 0.0F) {
                                    var6.entity.addVelocity(this.velocityX * this.punch * 0.6F / var36, 0.1, this.velocityZ * this.punch * 0.6F / var36);
                                }
                            }

                            if (this.owner instanceof LivingEntity) {
                                EnchantmentHelper.onUserDamaged(var34, this.owner);
                                EnchantmentHelper.onTargetDamaged((LivingEntity)this.owner, var34);
                            }

                            if (this.owner != null
                                && var6.entity != this.owner
                                && var6.entity instanceof PlayerEntity
                                && this.owner instanceof ServerPlayerEntity) {
                                ((ServerPlayerEntity)this.owner).networkHandler.sendPacket(new GameStateChangeS2CPacket(6, 0.0F));
                            }
                        }

                        this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                        if (!(var6.entity instanceof EndermanEntity)) {
                            this.remove();
                        }
                    } else {
                        this.velocityX *= -0.1F;
                        this.velocityY *= -0.1F;
                        this.velocityZ *= -0.1F;
                        this.yaw += 180.0F;
                        this.prevYaw += 180.0F;
                        this.field_4022 = 0;
                    }
                } else {
                    BlockPos var26 = var6.getBlockPos();
                    this.blockX = var26.getX();
                    this.blockY = var26.getY();
                    this.blockZ = var26.getZ();
                    var2 = this.world.getBlockState(var26);
                    this.block = var2.getBlock();
                    this.blockData = this.block.getData(var2);
                    this.velocityX = (float)(var6.pos.x - this.x);
                    this.velocityY = (float)(var6.pos.y - this.y);
                    this.velocityZ = (float)(var6.pos.z - this.z);
                    float var30 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
                    this.x = this.x - this.velocityX / var30 * 0.05F;
                    this.y = this.y - this.velocityY / var30 * 0.05F;
                    this.z = this.z - this.velocityZ / var30 * 0.05F;
                    this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                    this.inGround = true;
                    this.shake = 7;
                    this.setCritical(false);
                    if (this.block.getMaterial() != Material.AIR) {
                        this.block.onEntityCollision(this.world, var26, var2, this);
                    }
                }
            }

            if (this.isCritical()) {
                for (int var27 = 0; var27 < 4; var27++) {
                    this.world
                        .addParticle(
                            ParticleType.CRIT,
                            this.x + this.velocityX * var27 / 4.0,
                            this.y + this.velocityY * var27 / 4.0,
                            this.z + this.velocityZ * var27 / 4.0,
                            -this.velocityX,
                            -this.velocityY + 0.2,
                            -this.velocityZ
                        );
                }
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float var28 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.pitch = (float)(MathHelper.atan2(this.velocityY, var28) * 180.0 / (float) Math.PI);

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
            float var31 = 0.99F;
            float var33 = 0.05F;
            if (this.isTouchingWater()) {
                for (int var35 = 0; var35 < 4; var35++) {
                    float var37 = 0.25F;
                    this.world
                        .addParticle(
                            ParticleType.BUBBLE,
                            this.x - this.velocityX * var37,
                            this.y - this.velocityY * var37,
                            this.z - this.velocityZ * var37,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                var31 = 0.6F;
            }

            if (this.tickFire()) {
                this.extinguish();
            }

            this.velocityX *= var31;
            this.velocityY *= var31;
            this.velocityZ *= var31;
            this.velocityY -= var33;
            this.updatePosition(this.x, this.y, this.z);
            this.checkBlockCollision();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        var1.putShort("life", (short)this.life);
        Identifier var2 = (Identifier)Block.REGISTRY.getIdentifier(this.block);
        var1.putString("inTile", var2 == null ? "" : var2.toString());
        var1.putByte("inData", (byte)this.blockData);
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        var1.putByte("pickup", (byte)this.pickup);
        var1.putDouble("damage", this.damage);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        this.life = var1.getShort("life");
        if (var1.contains("inTile", 8)) {
            this.block = Block.get(var1.getString("inTile"));
        } else {
            this.block = Block.getById(var1.getByte("inTile") & 255);
        }

        this.blockData = var1.getByte("inData") & 255;
        this.shake = var1.getByte("shake") & 255;
        this.inGround = var1.getByte("inGround") == 1;
        if (var1.contains("damage", 99)) {
            this.damage = var1.getDouble("damage");
        }

        if (var1.contains("pickup", 99)) {
            this.pickup = var1.getByte("pickup");
        } else if (var1.contains("player", 99)) {
            this.pickup = var1.getBoolean("player") ? 1 : 0;
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (!this.world.isClient && this.inGround && this.shake <= 0) {
            boolean var2 = this.pickup == 1 || this.pickup == 2 && var1.abilities.creativeMode;
            if (this.pickup == 1 && !var1.inventory.insertStack(new ItemStack(Items.ARROW, 1))) {
                var2 = false;
            }

            if (var2) {
                this.playSound("random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                var1.sendPickup(this, 1);
                this.remove();
            }
        }
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    public void setDamage(double var1) {
        this.damage = var1;
    }

    public double getDamage() {
        return this.damage;
    }

    public void setPunch(int var1) {
        this.punch = var1;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return 0.0F;
    }

    public void setCritical(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 1));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -2));
        }
    }

    public boolean isCritical() {
        byte var1 = this.dataTracker.getByte(16);
        return (var1 & 1) != 0;
    }
}

