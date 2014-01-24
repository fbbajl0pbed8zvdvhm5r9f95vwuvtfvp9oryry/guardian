package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class ArrowEntity extends Entity implements Dispensable {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block block;
    private int blockData;
    private boolean inGround;
    public int pickup;
    public int shake;
    public Entity shooter;
    private int inBlockTicks;
    private int inAirTicks;
    private double damage = 2.0;
    private int punchLevel;

    public ArrowEntity(World var1) {
        super(var1);
        this.viewDistanceScaling = 10.0;
        this.setSize(0.5F, 0.5F);
    }

    public ArrowEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.viewDistanceScaling = 10.0;
        this.setSize(0.5F, 0.5F);
        this.setPosition(var2, var4, var6);
        this.eyeHeight = 0.0F;
    }

    public ArrowEntity(World var1, LivingEntity var2, LivingEntity var3, float var4, float var5) {
        super(var1);
        this.viewDistanceScaling = 10.0;
        this.shooter = var2;
        if (var2 instanceof PlayerEntity) {
            this.pickup = 1;
        }

        this.y = var2.y + var2.getEyeHeight() - 0.1F;
        double var6 = var3.x - var2.x;
        double var8 = var3.shape.minY + var3.height / 3.0F - this.y;
        double var10 = var3.z - var2.z;
        double var12 = MathHelper.sqrt(var6 * var6 + var10 * var10);
        if (!(var12 < 1.0E-7)) {
            float var14 = (float)(Math.atan2(var10, var6) * 180.0 / (float) Math.PI) - 90.0F;
            float var15 = (float)(-(Math.atan2(var8, var12) * 180.0 / (float) Math.PI));
            double var16 = var6 / var12;
            double var18 = var10 / var12;
            this.setPositionAndAngles(var2.x + var16, this.y, var2.z + var18, var14, var15);
            this.eyeHeight = 0.0F;
            float var20 = (float)(var12 * 0.2F);
            this.dispense(var6, var8 + var20, var10, var4, var5);
        }
    }

    public ArrowEntity(World var1, LivingEntity var2, float var3) {
        super(var1);
        this.viewDistanceScaling = 10.0;
        this.shooter = var2;
        if (var2 instanceof PlayerEntity) {
            this.pickup = 1;
        }

        this.setSize(0.5F, 0.5F);
        this.setPositionAndAngles(var2.x, var2.y + var2.getEyeHeight(), var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.setPosition(this.x, this.y, this.z);
        this.eyeHeight = 0.0F;
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI);
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI);
        this.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI);
        this.dispense(this.velocityX, this.velocityY, this.velocityZ, var3 * 1.5F, 1.0F);
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(16, (byte)0);
    }

    @Override
    public void dispense(double var1, double var3, double var5, float var7, float var8) {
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
        this.lastYaw = this.yaw = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.lastPitch = this.pitch = (float)(Math.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.inBlockTicks = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.setPosition(var1, var3, var5);
        this.setRotation(var7, var8);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.lastYaw = this.yaw = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(Math.atan2(var3, var7) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch;
            this.lastYaw = this.yaw;
            this.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            this.inBlockTicks = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float var1 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.lastYaw = this.yaw = (float)(Math.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(Math.atan2(this.velocityY, var1) * 180.0 / (float) Math.PI);
        }

        BlockPos var17 = new BlockPos(this.blockX, this.blockY, this.blockZ);
        Block var2 = this.world.getBlock(var17);
        if (var2.getMaterial() != Material.AIR) {
            var2.updateShape(this.world, var17);
            Box var3 = var2.getCollisionShape(this.world, var17);
            if (var3 != null && var3.contains(new Vec3d(this.x, this.y, this.z))) {
                this.inGround = true;
            }
        }

        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            int var20 = this.world.getBlockMetadata(var17);
            if (var2 == this.block && var20 == this.blockData) {
                this.inBlockTicks++;
                if (this.inBlockTicks >= 1200) {
                    this.remove();
                }
            } else {
                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            }
        } else {
            this.inAirTicks++;
            Vec3d var18 = new Vec3d(this.x, this.y, this.z);
            Vec3d var4 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult var5 = this.world.rayTrace(var18, var4, false, true, false);
            var18 = new Vec3d(this.x, this.y, this.z);
            var4 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var5 != null) {
                var4 = new Vec3d(var5.facePos.x, var5.facePos.y, var5.facePos.z);
            }

            Entity var6 = null;
            List var7 = this.world.getEntities(this, this.shape.expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double var8 = 0.0;

            for (int var10 = 0; var10 < var7.size(); var10++) {
                Entity var11 = (Entity)var7.get(var10);
                if (var11.hasCollision() && (var11 != this.shooter || this.inAirTicks >= 5)) {
                    float var12 = 0.3F;
                    Box var13 = var11.shape.grown(var12, var12, var12);
                    HitResult var14 = var13.clip(var18, var4);
                    if (var14 != null) {
                        double var15 = var18.distanceTo(var14.facePos);
                        if (var15 < var8 || var8 == 0.0) {
                            var6 = var11;
                            var8 = var15;
                        }
                    }
                }
            }

            if (var6 != null) {
                var5 = new HitResult(var6);
            }

            if (var5 != null && var5.entity != null && var5.entity instanceof PlayerEntity) {
                PlayerEntity var22 = (PlayerEntity)var5.entity;
                if (var22.abilities.invulnerable || this.shooter instanceof PlayerEntity && !((PlayerEntity)this.shooter).canAttack(var22)) {
                    var5 = null;
                }
            }

            if (var5 != null) {
                if (var5.entity != null) {
                    float var23 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
                    int var27 = MathHelper.ceil(var23 * this.damage);
                    if (this.isCritical()) {
                        var27 += this.random.nextInt(var27 / 2 + 2);
                    }

                    DamageSource var29;
                    if (this.shooter == null) {
                        var29 = DamageSource.arrow(this, this);
                    } else {
                        var29 = DamageSource.arrow(this, this.shooter);
                    }

                    if (this.isOnFire() && !(var5.entity instanceof EndermanEntity)) {
                        var5.entity.setOnFireFor(5);
                    }

                    if (var5.entity.takeDamage(var29, var27)) {
                        if (var5.entity instanceof LivingEntity) {
                            LivingEntity var31 = (LivingEntity)var5.entity;
                            if (!this.world.isClient) {
                                var31.setStuckArrows(var31.getStuckArrows() + 1);
                            }

                            if (this.punchLevel > 0) {
                                float var33 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                                if (var33 > 0.0F) {
                                    var5.entity
                                        .addVelocity(this.velocityX * this.punchLevel * 0.6F / var33, 0.1, this.velocityZ * this.punchLevel * 0.6F / var33);
                                }
                            }

                            if (this.shooter != null && this.shooter instanceof LivingEntity) {
                                EnchantmentHelper.applyProtectionWildcard(var31, this.shooter);
                                EnchantmentHelper.applyDamageWildcard((LivingEntity)this.shooter, var31);
                            }

                            if (this.shooter != null
                                && var5.entity != this.shooter
                                && var5.entity instanceof PlayerEntity
                                && this.shooter instanceof ServerPlayerEntity) {
                                ((ServerPlayerEntity)this.shooter).networkHandler.sendPacket(new GameEventS2CPacket(6, 0.0F));
                            }
                        }

                        this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                        if (!(var5.entity instanceof EndermanEntity)) {
                            this.remove();
                        }
                    } else {
                        this.velocityX *= -0.1F;
                        this.velocityY *= -0.1F;
                        this.velocityZ *= -0.1F;
                        this.yaw += 180.0F;
                        this.lastYaw += 180.0F;
                        this.inAirTicks = 0;
                    }
                } else {
                    this.blockX = var5.getPos().getX();
                    this.blockY = var5.getPos().getY();
                    this.blockZ = var5.getPos().getZ();
                    this.block = var2;
                    this.blockData = this.world.getBlockMetadata(new BlockPos(this.blockX, this.blockY, this.blockZ));
                    this.velocityX = (float)(var5.facePos.x - this.x);
                    this.velocityY = (float)(var5.facePos.y - this.y);
                    this.velocityZ = (float)(var5.facePos.z - this.z);
                    float var24 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
                    this.x = this.x - this.velocityX / var24 * 0.05F;
                    this.y = this.y - this.velocityY / var24 * 0.05F;
                    this.z = this.z - this.velocityZ / var24 * 0.05F;
                    this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                    this.inGround = true;
                    this.shake = 7;
                    this.setCritical(false);
                    if (this.block.getMaterial() != Material.AIR) {
                        this.block.onEntityCollision(this.world, new BlockPos(this.blockX, this.blockY, this.blockZ), this);
                    }
                }
            }

            if (this.isCritical()) {
                for (int var25 = 0; var25 < 4; var25++) {
                    this.world
                        .addParticle(
                            "crit",
                            this.x + this.velocityX * var25 / 4.0,
                            this.y + this.velocityY * var25 / 4.0,
                            this.z + this.velocityZ * var25 / 4.0,
                            -this.velocityX,
                            -this.velocityY + 0.2,
                            -this.velocityZ
                        );
                }
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float var26 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(Math.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.pitch = (float)(Math.atan2(this.velocityY, var26) * 180.0 / (float) Math.PI);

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
            float var28 = 0.99F;
            float var30 = 0.05F;
            if (this.isInWater()) {
                for (int var32 = 0; var32 < 4; var32++) {
                    float var34 = 0.25F;
                    this.world
                        .addParticle(
                            "bubble",
                            this.x - this.velocityX * var34,
                            this.y - this.velocityY * var34,
                            this.z - this.velocityZ * var34,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                var28 = 0.8F;
            }

            if (this.isInWaterOrRain()) {
                this.extinguish();
            }

            this.velocityX *= var28;
            this.velocityY *= var28;
            this.velocityZ *= var28;
            this.velocityY -= var30;
            this.setPosition(this.x, this.y, this.z);
            this.checkBlockCollisions();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        var1.putShort("life", (short)this.inBlockTicks);
        String var2 = Block.REGISTRY.getKey(this.block);
        var1.putString("inTile", var2 == null ? "" : var2);
        var1.putByte("inData", (byte)this.blockData);
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        var1.putByte("pickup", (byte)this.pickup);
        var1.putDouble("damage", this.damage);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        this.inBlockTicks = var1.getShort("life");
        if (var1.contains("inTile", 8)) {
            this.block = Block.byKey(var1.getString("inTile"));
        } else {
            this.block = Block.byId(var1.getByte("inTile") & 255);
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
            if (this.pickup == 1 && !var1.inventory.addItem(new ItemStack(Items.ARROW, 1))) {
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
    protected boolean makesSteps() {
        return false;
    }

    public void setDamage(double var1) {
        this.damage = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    public double getDamage() {
        return this.damage;
    }

    public void setPunchLevel(int var1) {
        this.punchLevel = var1;
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    public void setCritical(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 1));
        } else {
            this.syncedData.update(16, (byte)(var2 & -2));
        }
    }

    public boolean isCritical() {
        byte var1 = this.syncedData.getByte(16);
        return (var1 & 1) != 0;
    }
}

