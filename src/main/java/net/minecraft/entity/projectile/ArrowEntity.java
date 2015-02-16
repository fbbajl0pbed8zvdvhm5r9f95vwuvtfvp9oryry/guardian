package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.resource.Identifier;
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

    public ArrowEntity(World world) {
        super(world);
        this.viewDistanceScaling = 10.0;
        this.setSize(0.5F, 0.5F);
    }

    public ArrowEntity(World world, double d, double e, double f) {
        super(world);
        this.viewDistanceScaling = 10.0;
        this.setSize(0.5F, 0.5F);
        this.setPosition(d, e, f);
    }

    public ArrowEntity(World world, LivingEntity livingEntity, LivingEntity livingEntity2, float f, float g) {
        super(world);
        this.viewDistanceScaling = 10.0;
        this.shooter = livingEntity;
        if (livingEntity instanceof PlayerEntity) {
            this.pickup = 1;
        }

        this.y = livingEntity.y + livingEntity.getEyeHeight() - 0.1F;
        double d = livingEntity2.x - livingEntity.x;
        double e = livingEntity2.getShape().minY + livingEntity2.height / 3.0F - this.y;
        double h = livingEntity2.z - livingEntity.z;
        double i = MathHelper.sqrt(d * d + h * h);
        if (!(i < 1.0E-7)) {
            float j = (float)(MathHelper.fastAtan2(h, d) * 180.0 / (float) Math.PI) - 90.0F;
            float k = (float)(-(MathHelper.fastAtan2(e, i) * 180.0 / (float) Math.PI));
            double l = d / i;
            double m = h / i;
            this.setPositionAndAngles(livingEntity.x + l, this.y, livingEntity.z + m, j, k);
            float n = (float)(i * 0.2F);
            this.dispense(d, e + n, h, f, g);
        }
    }

    public ArrowEntity(World world, LivingEntity livingEntity, float f) {
        super(world);
        this.viewDistanceScaling = 10.0;
        this.shooter = livingEntity;
        if (livingEntity instanceof PlayerEntity) {
            this.pickup = 1;
        }

        this.setSize(0.5F, 0.5F);
        this.setPositionAndAngles(livingEntity.x, livingEntity.y + livingEntity.getEyeHeight(), livingEntity.z, livingEntity.yaw, livingEntity.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.setPosition(this.x, this.y, this.z);
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI);
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI);
        this.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI);
        this.dispense(this.velocityX, this.velocityY, this.velocityZ, f * 1.5F, 1.0F);
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(16, (byte)0);
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        float i = MathHelper.sqrt(d * d + e * e + f * f);
        d /= i;
        e /= i;
        f /= i;
        d += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075F * h;
        e += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075F * h;
        f += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075F * h;
        d *= g;
        e *= g;
        f *= g;
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        float j = MathHelper.sqrt(d * d + f * f);
        this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0 / (float) Math.PI);
        this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(e, j) * 180.0 / (float) Math.PI);
        this.inBlockTicks = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.setPosition(d, e, f);
        this.setRotation(g, h);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float g = MathHelper.sqrt(d * d + f * f);
            this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0 / (float) Math.PI);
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
            float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.lastYaw = this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0 / (float) Math.PI);
        }

        BlockPos blockPos = new BlockPos(this.blockX, this.blockY, this.blockZ);
        BlockState blockState = this.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block.getMaterial() != Material.AIR) {
            block.updateShape(this.world, blockPos);
            Box box = block.getCollisionShape(this.world, blockPos, blockState);
            if (box != null && box.contains(new Vec3d(this.x, this.y, this.z))) {
                this.inGround = true;
            }
        }

        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            int i = block.getMetadataFromState(blockState);
            if (block == this.block && i == this.blockData) {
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
            Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
            Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult hitResult = this.world.rayTrace(vec3d, vec3d2, false, true, false);
            vec3d = new Vec3d(this.x, this.y, this.z);
            vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (hitResult != null) {
                vec3d2 = new Vec3d(hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
            }

            Entity entity = null;
            List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double d = 0.0;

            for (int j = 0; j < list.size(); j++) {
                Entity entity2 = list.get(j);
                if (entity2.hasCollision() && (entity2 != this.shooter || this.inAirTicks >= 5)) {
                    float g = 0.3F;
                    Box box2 = entity2.getShape().grown(g, g, g);
                    HitResult hitResult2 = box2.clip(vec3d, vec3d2);
                    if (hitResult2 != null) {
                        double e = vec3d.squaredDistanceTo(hitResult2.facePos);
                        if (e < d || d == 0.0) {
                            entity = entity2;
                            d = e;
                        }
                    }
                }
            }

            if (entity != null) {
                hitResult = new HitResult(entity);
            }

            if (hitResult != null && hitResult.entity != null && hitResult.entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)hitResult.entity;
                if (playerEntity.abilities.invulnerable || this.shooter instanceof PlayerEntity && !((PlayerEntity)this.shooter).canAttack(playerEntity)) {
                    hitResult = null;
                }
            }

            if (hitResult != null) {
                if (hitResult.entity != null) {
                    float h = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
                    int k = MathHelper.ceil(h * this.damage);
                    if (this.isCritical()) {
                        k += this.random.nextInt(k / 2 + 2);
                    }

                    DamageSource damageSource;
                    if (this.shooter == null) {
                        damageSource = DamageSource.arrow(this, this);
                    } else {
                        damageSource = DamageSource.arrow(this, this.shooter);
                    }

                    if (this.isOnFire() && !(hitResult.entity instanceof EndermanEntity)) {
                        hitResult.entity.setOnFireFor(5);
                    }

                    if (hitResult.entity.takeDamage(damageSource, k)) {
                        if (hitResult.entity instanceof LivingEntity) {
                            LivingEntity livingEntity = (LivingEntity)hitResult.entity;
                            if (!this.world.isClient) {
                                livingEntity.setStuckArrows(livingEntity.getStuckArrows() + 1);
                            }

                            if (this.punchLevel > 0) {
                                float l = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                                if (l > 0.0F) {
                                    hitResult.entity.addVelocity(this.velocityX * this.punchLevel * 0.6F / l, 0.1, this.velocityZ * this.punchLevel * 0.6F / l);
                                }
                            }

                            if (this.shooter instanceof LivingEntity) {
                                EnchantmentHelper.applyProtectionWildcard(livingEntity, this.shooter);
                                EnchantmentHelper.applyDamageWildcard((LivingEntity)this.shooter, livingEntity);
                            }

                            if (this.shooter != null
                                && hitResult.entity != this.shooter
                                && hitResult.entity instanceof PlayerEntity
                                && this.shooter instanceof ServerPlayerEntity) {
                                ((ServerPlayerEntity)this.shooter).networkHandler.sendPacket(new GameEventS2CPacket(6, 0.0F));
                            }
                        }

                        this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                        if (!(hitResult.entity instanceof EndermanEntity)) {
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
                    BlockPos blockPos2 = hitResult.getPos();
                    this.blockX = blockPos2.getX();
                    this.blockY = blockPos2.getY();
                    this.blockZ = blockPos2.getZ();
                    BlockState blockState2 = this.world.getBlockState(blockPos2);
                    this.block = blockState2.getBlock();
                    this.blockData = this.block.getMetadataFromState(blockState2);
                    this.velocityX = (float)(hitResult.facePos.x - this.x);
                    this.velocityY = (float)(hitResult.facePos.y - this.y);
                    this.velocityZ = (float)(hitResult.facePos.z - this.z);
                    float m = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
                    this.x = this.x - this.velocityX / m * 0.05F;
                    this.y = this.y - this.velocityY / m * 0.05F;
                    this.z = this.z - this.velocityZ / m * 0.05F;
                    this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                    this.inGround = true;
                    this.shake = 7;
                    this.setCritical(false);
                    if (this.block.getMaterial() != Material.AIR) {
                        this.block.onEntityCollision(this.world, blockPos2, blockState2, this);
                    }
                }
            }

            if (this.isCritical()) {
                for (int n = 0; n < 4; n++) {
                    this.world
                        .addParticle(
                            ParticleType.CRIT,
                            this.x + this.velocityX * n / 4.0,
                            this.y + this.velocityY * n / 4.0,
                            this.z + this.velocityZ * n / 4.0,
                            -this.velocityX,
                            -this.velocityY + 0.2,
                            -this.velocityZ
                        );
                }
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float o = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, o) * 180.0 / (float) Math.PI);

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
            float p = 0.99F;
            float q = 0.05F;
            if (this.isInWater()) {
                for (int r = 0; r < 4; r++) {
                    float s = 0.25F;
                    this.world
                        .addParticle(
                            ParticleType.WATER_BUBBLE,
                            this.x - this.velocityX * s,
                            this.y - this.velocityY * s,
                            this.z - this.velocityZ * s,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                p = 0.6F;
            }

            if (this.isInWaterOrRain()) {
                this.extinguish();
            }

            this.velocityX *= p;
            this.velocityY *= p;
            this.velocityZ *= p;
            this.velocityY -= q;
            this.setPosition(this.x, this.y, this.z);
            this.checkBlockCollisions();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putShort("xTile", (short)this.blockX);
        nbtCompound.putShort("yTile", (short)this.blockY);
        nbtCompound.putShort("zTile", (short)this.blockZ);
        nbtCompound.putShort("life", (short)this.inBlockTicks);
        Identifier identifier = Block.REGISTRY.getKey(this.block);
        nbtCompound.putString("inTile", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("inData", (byte)this.blockData);
        nbtCompound.putByte("shake", (byte)this.shake);
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        nbtCompound.putByte("pickup", (byte)this.pickup);
        nbtCompound.putDouble("damage", this.damage);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockX = nbtCompound.getShort("xTile");
        this.blockY = nbtCompound.getShort("yTile");
        this.blockZ = nbtCompound.getShort("zTile");
        this.inBlockTicks = nbtCompound.getShort("life");
        if (nbtCompound.contains("inTile", 8)) {
            this.block = Block.byKey(nbtCompound.getString("inTile"));
        } else {
            this.block = Block.byId(nbtCompound.getByte("inTile") & 255);
        }

        this.blockData = nbtCompound.getByte("inData") & 255;
        this.shake = nbtCompound.getByte("shake") & 255;
        this.inGround = nbtCompound.getByte("inGround") == 1;
        if (nbtCompound.contains("damage", 99)) {
            this.damage = nbtCompound.getDouble("damage");
        }

        if (nbtCompound.contains("pickup", 99)) {
            this.pickup = nbtCompound.getByte("pickup");
        } else if (nbtCompound.contains("player", 99)) {
            this.pickup = nbtCompound.getBoolean("player") ? 1 : 0;
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (!this.world.isClient && this.inGround && this.shake <= 0) {
            boolean bl = this.pickup == 1 || this.pickup == 2 && playerEntity.abilities.creativeMode;
            if (this.pickup == 1 && !playerEntity.inventory.addItem(new ItemStack(Items.ARROW, 1))) {
                bl = false;
            }

            if (bl) {
                this.playSound("random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                playerEntity.sendPickup(this, 1);
                this.remove();
            }
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    public void setDamage(double d) {
        this.damage = d;
    }

    public double getDamage() {
        return this.damage;
    }

    public void setPunchLevel(int i) {
        this.punchLevel = i;
    }

    @Override
    public boolean canBePunched() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return 0.0F;
    }

    public void setCritical(boolean bl) {
        byte b = this.syncedData.getByte(16);
        if (bl) {
            this.syncedData.update(16, (byte)(b | 1));
        } else {
            this.syncedData.update(16, (byte)(b & -2));
        }
    }

    public boolean isCritical() {
        byte b = this.syncedData.getByte(16);
        return (b & 1) != 0;
    }
}

