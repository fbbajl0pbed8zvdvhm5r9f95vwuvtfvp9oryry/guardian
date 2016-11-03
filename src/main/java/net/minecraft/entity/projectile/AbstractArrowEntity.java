package net.minecraft.entity.projectile;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class AbstractArrowEntity extends Entity implements Dispensable {
    private static final Predicate<Entity> TARGETS = Predicates.and(EntityFilter.NOT_SPECTATOR, EntityFilter.ALIVE, new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity.hasCollision();
        }
    });
    private static final DataAttribute<Byte> PROJECTILE_FLAGS = SyncedData.registerSerializer(AbstractArrowEntity.class, DataSerializers.BYTE);
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block block;
    private int blockData;
    protected boolean inGround;
    protected int inGroundTicks;
    public AbstractArrowEntity.Pickup pickup = AbstractArrowEntity.Pickup.DISALLOWED;
    public int shake;
    public Entity shooter;
    private int inBlockTicks;
    private int inAirTicks;
    private double damage = 2.0;
    private int punchLevel;

    public AbstractArrowEntity(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
    }

    public AbstractArrowEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
    }

    public AbstractArrowEntity(World world, LivingEntity livingEntity) {
        this(world, livingEntity.x, livingEntity.y + livingEntity.getEyeHeight() - 0.1F, livingEntity.z);
        this.shooter = livingEntity;
        if (livingEntity instanceof PlayerEntity) {
            this.pickup = AbstractArrowEntity.Pickup.ALLOWED;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength() * 10.0;
        if (Double.isNaN(e)) {
            e = 1.0;
        }

        e *= 64.0 * getViewDistanceScaling();
        return d < e * e;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(PROJECTILE_FLAGS, (byte)0);
    }

    public void shoot(Entity entity, float f, float g, float h, float i, float j) {
        float k = -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        float l = -MathHelper.sin(f * (float) (Math.PI / 180.0));
        float m = MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        this.dispense(k, l, m, i, j);
        this.velocityX = this.velocityX + entity.velocityX;
        this.velocityZ = this.velocityZ + entity.velocityZ;
        if (!entity.onGround) {
            this.velocityY = this.velocityY + entity.velocityY;
        }
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        float i = MathHelper.sqrt(d * d + e * e + f * f);
        d /= i;
        e /= i;
        f /= i;
        d += this.random.nextGaussian() * 0.0075F * h;
        e += this.random.nextGaussian() * 0.0075F * h;
        f += this.random.nextGaussian() * 0.0075F * h;
        d *= g;
        e *= g;
        f *= g;
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        float j = MathHelper.sqrt(d * d + f * f);
        this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(e, j) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.inBlockTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }

        BlockPos blockPos = new BlockPos(this.blockX, this.blockY, this.blockZ);
        BlockState blockState = this.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (blockState.getMaterial() != Material.AIR) {
            Box box = blockState.getCollisionShape(this.world, blockPos);
            if (box != Block.EMPTY_BLOCK_SHAPE && box.move(blockPos).contains(new Vec3d(this.x, this.y, this.z))) {
                this.inGround = true;
            }
        }

        if (this.shake > 0) {
            this.shake--;
        }

        if (this.inGround) {
            int i = block.getMetadataFromState(blockState);
            if ((block != this.block || i != this.blockData) && !this.world.getCollisions(this.getShape().expand(0.05))) {
                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            } else {
                this.inBlockTicks++;
                if (this.inBlockTicks >= 1200) {
                    this.remove();
                }
            }

            this.inGroundTicks++;
        } else {
            this.inGroundTicks = 0;
            this.inAirTicks++;
            Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
            Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult hitResult = this.world.rayTrace(vec3d, vec3d2, false, true, false);
            vec3d = new Vec3d(this.x, this.y, this.z);
            vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (hitResult != null) {
                vec3d2 = new Vec3d(hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
            }

            Entity entity = this.getEntityCollision(vec3d, vec3d2);
            if (entity != null) {
                hitResult = new HitResult(entity);
            }

            if (hitResult != null && hitResult.entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)hitResult.entity;
                if (this.shooter instanceof PlayerEntity && !((PlayerEntity)this.shooter).canAttack(playerEntity)) {
                    hitResult = null;
                }
            }

            if (hitResult != null) {
                this.onCollision(hitResult);
            }

            if (this.isCritical()) {
                for (int j = 0; j < 4; j++) {
                    this.world
                        .addParticle(
                            ParticleType.CRIT,
                            this.x + this.velocityX * j / 4.0,
                            this.y + this.velocityY * j / 4.0,
                            this.z + this.velocityZ * j / 4.0,
                            -this.velocityX,
                            -this.velocityY + 0.2,
                            -this.velocityZ
                        );
                }
            }

            this.x = this.x + this.velocityX;
            this.y = this.y + this.velocityY;
            this.z = this.z + this.velocityZ;
            float g = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, g) * 180.0F / (float)Math.PI);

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
            float h = 0.99F;
            float k = 0.05F;
            if (this.isInWater()) {
                for (int l = 0; l < 4; l++) {
                    float m = 0.25F;
                    this.world
                        .addParticle(
                            ParticleType.WATER_BUBBLE,
                            this.x - this.velocityX * 0.25,
                            this.y - this.velocityY * 0.25,
                            this.z - this.velocityZ * 0.25,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                h = 0.6F;
            }

            if (this.isInWaterOrRain()) {
                this.extinguish();
            }

            this.velocityX *= h;
            this.velocityY *= h;
            this.velocityZ *= h;
            if (!this.isNoGravity()) {
                this.velocityY -= 0.05F;
            }

            this.setPosition(this.x, this.y, this.z);
            this.checkBlockCollisions();
        }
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
            this.pitch = (float)(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI);
            this.yaw = (float)(MathHelper.fastAtan2(d, f) * 180.0F / (float)Math.PI);
            this.lastPitch = this.pitch;
            this.lastYaw = this.yaw;
            this.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            this.inBlockTicks = 0;
        }
    }

    protected void onCollision(HitResult hitResult) {
        Entity entity = hitResult.entity;
        if (entity != null) {
            float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
            int i = MathHelper.ceil(f * this.damage);
            if (this.isCritical()) {
                i += this.random.nextInt(i / 2 + 2);
            }

            DamageSource damageSource;
            if (this.shooter == null) {
                damageSource = DamageSource.arrow(this, this);
            } else {
                damageSource = DamageSource.arrow(this, this.shooter);
            }

            if (this.isOnFire() && !(entity instanceof EndermanEntity)) {
                entity.setOnFireFor(5);
            }

            if (entity.takeDamage(damageSource, i)) {
                if (entity instanceof LivingEntity) {
                    LivingEntity livingEntity = (LivingEntity)entity;
                    if (!this.world.isClient) {
                        livingEntity.setStuckArrows(livingEntity.getStuckArrows() + 1);
                    }

                    if (this.punchLevel > 0) {
                        float g = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                        if (g > 0.0F) {
                            livingEntity.addVelocity(this.velocityX * this.punchLevel * 0.6F / g, 0.1, this.velocityZ * this.punchLevel * 0.6F / g);
                        }
                    }

                    if (this.shooter instanceof LivingEntity) {
                        EnchantmentHelper.applyProtectionWildcard(livingEntity, this.shooter);
                        EnchantmentHelper.applyDamageWildcard((LivingEntity)this.shooter, livingEntity);
                    }

                    this.onHit(livingEntity);
                    if (this.shooter != null
                        && livingEntity != this.shooter
                        && livingEntity instanceof PlayerEntity
                        && this.shooter instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity)this.shooter).networkHandler.sendPacket(new GameEventS2CPacket(6, 0.0F));
                    }
                }

                this.playSound(SoundEvents.ENTITY_ARROW_HIT, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                if (!(entity instanceof EndermanEntity)) {
                    this.remove();
                }
            } else {
                this.velocityX *= -0.1F;
                this.velocityY *= -0.1F;
                this.velocityZ *= -0.1F;
                this.yaw += 180.0F;
                this.lastYaw += 180.0F;
                this.inAirTicks = 0;
                if (!this.world.isClient && this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ < 0.001F) {
                    if (this.pickup == AbstractArrowEntity.Pickup.ALLOWED) {
                        this.dropItem(this.asItemStack(), 0.1F);
                    }

                    this.remove();
                }
            }
        } else {
            BlockPos blockPos = hitResult.getPos();
            this.blockX = blockPos.getX();
            this.blockY = blockPos.getY();
            this.blockZ = blockPos.getZ();
            BlockState blockState = this.world.getBlockState(blockPos);
            this.block = blockState.getBlock();
            this.blockData = this.block.getMetadataFromState(blockState);
            this.velocityX = (float)(hitResult.facePos.x - this.x);
            this.velocityY = (float)(hitResult.facePos.y - this.y);
            this.velocityZ = (float)(hitResult.facePos.z - this.z);
            float h = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
            this.x = this.x - this.velocityX / h * 0.05F;
            this.y = this.y - this.velocityY / h * 0.05F;
            this.z = this.z - this.velocityZ / h * 0.05F;
            this.playSound(SoundEvents.ENTITY_ARROW_HIT, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            this.inGround = true;
            this.shake = 7;
            this.setCritical(false);
            if (blockState.getMaterial() != Material.AIR) {
                this.block.onEntityCollision(this.world, blockPos, blockState, this);
            }
        }
    }

    @Override
    public void move(MoverType moverType, double d, double e, double f) {
        super.move(moverType, d, e, f);
        if (this.inGround) {
            this.blockX = MathHelper.floor(this.x);
            this.blockY = MathHelper.floor(this.y);
            this.blockZ = MathHelper.floor(this.z);
        }
    }

    protected void onHit(LivingEntity livingEntity) {
    }

    @Nullable
    protected Entity getEntityCollision(Vec3d vec3d, Vec3d vec3d2) {
        Entity entity = null;
        List<Entity> list = this.world.getEntities(this, this.getShape().expanded(this.velocityX, this.velocityY, this.velocityZ).expand(1.0), TARGETS);
        double d = 0.0;

        for (int i = 0; i < list.size(); i++) {
            Entity entity2 = list.get(i);
            if (entity2 != this.shooter || this.inAirTicks >= 5) {
                Box box = entity2.getShape().expand(0.3F);
                HitResult hitResult = box.clip(vec3d, vec3d2);
                if (hitResult != null) {
                    double e = vec3d.squaredDistanceTo(hitResult.facePos);
                    if (e < d || d == 0.0) {
                        entity = entity2;
                        d = e;
                    }
                }
            }
        }

        return entity;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper, String string) {
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        registerSchema(dataFixerUpper, "Arrow");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("xTile", this.blockX);
        nbtCompound.putInt("yTile", this.blockY);
        nbtCompound.putInt("zTile", this.blockZ);
        nbtCompound.putShort("life", (short)this.inBlockTicks);
        Identifier identifier = Block.REGISTRY.getKey(this.block);
        nbtCompound.putString("inTile", identifier == null ? "" : identifier.toString());
        nbtCompound.putByte("inData", (byte)this.blockData);
        nbtCompound.putByte("shake", (byte)this.shake);
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        nbtCompound.putByte("pickup", (byte)this.pickup.ordinal());
        nbtCompound.putDouble("damage", this.damage);
        nbtCompound.putBoolean("crit", this.isCritical());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockX = nbtCompound.getInt("xTile");
        this.blockY = nbtCompound.getInt("yTile");
        this.blockZ = nbtCompound.getInt("zTile");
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
            this.pickup = AbstractArrowEntity.Pickup.byId(nbtCompound.getByte("pickup"));
        } else if (nbtCompound.contains("player", 99)) {
            this.pickup = nbtCompound.getBoolean("player") ? AbstractArrowEntity.Pickup.ALLOWED : AbstractArrowEntity.Pickup.DISALLOWED;
        }

        this.setCritical(nbtCompound.getBoolean("crit"));
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (!this.world.isClient && this.inGround && this.shake <= 0) {
            boolean bl = this.pickup == AbstractArrowEntity.Pickup.ALLOWED
                || this.pickup == AbstractArrowEntity.Pickup.CREATIVE_ONLY && playerEntity.abilities.creativeMode;
            if (this.pickup == AbstractArrowEntity.Pickup.ALLOWED && !playerEntity.inventory.addItem(this.asItemStack())) {
                bl = false;
            }

            if (bl) {
                playerEntity.sendPickup(this, 1);
                this.remove();
            }
        }
    }

    protected abstract ItemStack asItemStack();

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
        byte b = this.syncedData.get(PROJECTILE_FLAGS);
        if (bl) {
            this.syncedData.set(PROJECTILE_FLAGS, (byte)(b | 1));
        } else {
            this.syncedData.set(PROJECTILE_FLAGS, (byte)(b & -2));
        }
    }

    public boolean isCritical() {
        byte b = this.syncedData.get(PROJECTILE_FLAGS);
        return (b & 1) != 0;
    }

    public void applyEnchantmentEffects(LivingEntity livingEntity, float f) {
        int i = EnchantmentHelper.getLevel(Enchantments.POWER, livingEntity);
        int j = EnchantmentHelper.getLevel(Enchantments.PUNCH, livingEntity);
        this.setDamage(f * 2.0F + (this.random.nextGaussian() * 0.25 + this.world.getDifficulty().getId() * 0.11F));
        if (i > 0) {
            this.setDamage(this.getDamage() + i * 0.5 + 0.5);
        }

        if (j > 0) {
            this.setPunchLevel(j);
        }

        if (EnchantmentHelper.getLevel(Enchantments.FLAME, livingEntity) > 0) {
            this.setOnFireFor(100);
        }
    }

    public enum Pickup {
        DISALLOWED,
        ALLOWED,
        CREATIVE_ONLY;

        public static AbstractArrowEntity.Pickup byId(int i) {
            if (i < 0 || i > values().length) {
                i = 0;
            }

            return values()[i];
        }
    }
}

