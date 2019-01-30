package net.minecraft.entity.projectile;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public abstract class AbstractArrowEntity extends Entity implements Dispensable {
    private static final Predicate<Entity> TARGETS = EntityFilter.NOT_SPECTATOR.and(EntityFilter.ALIVE.and(Entity::hasCollision));
    private static final DataAttribute<Byte> PROJECTILE_FLAGS = SyncedData.registerSerializer(AbstractArrowEntity.class, DataSerializers.BYTE);
    protected static final DataAttribute<Optional<UUID>> OWNER_UUID = SyncedData.registerSerializer(AbstractArrowEntity.class, DataSerializers.UUID);
    private static final DataAttribute<Byte> f_03607080 = SyncedData.registerSerializer(AbstractArrowEntity.class, DataSerializers.BYTE);
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    @Nullable
    private BlockState block;
    protected boolean inGround;
    protected int inGroundTicks;
    public AbstractArrowEntity.Pickup pickup = AbstractArrowEntity.Pickup.DISALLOWED;
    public int shake;
    public UUID shooter;
    private int inBlockTicks;
    private int inAirTicks;
    private double damage = 2.0;
    private int punchLevel;
    private SoundEvent f_90271068 = SoundEvents.ENTITY_ARROW_HIT;
    private IntOpenHashSet f_61957492;
    private List<Entity> f_04230145;

    protected AbstractArrowEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    protected AbstractArrowEntity(EntityType<?> entityType, double d, double e, double f, World world) {
        this(entityType, world);
        this.setPosition(d, e, f);
    }

    protected AbstractArrowEntity(EntityType<?> entityType, LivingEntity livingEntity, World world) {
        this(entityType, livingEntity.x, livingEntity.y + livingEntity.getEyeHeight() - 0.1F, livingEntity.z, world);
        this.setOwner(livingEntity);
        if (livingEntity instanceof PlayerEntity) {
            this.pickup = AbstractArrowEntity.Pickup.ALLOWED;
        }
    }

    public void m_62441230(SoundEvent soundEvent) {
        this.f_90271068 = soundEvent;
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
        this.syncedData.register(OWNER_UUID, Optional.empty());
        this.syncedData.register(f_03607080, (byte)0);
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
        boolean bl = this.isNoClip();
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(this.velocityY, f) * 180.0F / (float)Math.PI);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
        }

        BlockPos blockPos = new BlockPos(this.blockX, this.blockY, this.blockZ);
        BlockState blockState = this.world.getBlockState(blockPos);
        if (!blockState.isAir() && !bl) {
            VoxelShape voxelShape = blockState.getCollisionShape(this.world, blockPos);
            if (!voxelShape.isEmpty()) {
                for (Box box : voxelShape.getBoundingBoxes()) {
                    if (box.move(blockPos).contains(new Vec3d(this.x, this.y, this.z))) {
                        this.inGround = true;
                        break;
                    }
                }
            }
        }

        if (this.shake > 0) {
            this.shake--;
        }

        if (this.isTouchingWaterOrRain()) {
            this.extinguish();
        }

        if (this.inGround && !bl) {
            if (this.block != blockState && this.world.m_66858147(this.getShape().expand(0.05))) {
                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            } else {
                this.age();
            }

            this.inGroundTicks++;
        } else {
            this.inGroundTicks = 0;
            this.inAirTicks++;
            Vec3d vec3d = new Vec3d(this.x, this.y, this.z);
            Vec3d vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult hitResult = this.world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this));
            vec3d = new Vec3d(this.x, this.y, this.z);
            vec3d2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (hitResult.getType() != HitResult.Type.MISS) {
                vec3d2 = hitResult.getFacePos();
            }

            while (!this.removed) {
                Entity entity = this.getEntityCollision(vec3d, vec3d2);
                if (entity != null) {
                    hitResult = new EntityHitResult(entity);
                }

                if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
                    Entity entity2 = ((EntityHitResult)hitResult).getEntity();
                    Entity entity3 = this.getEntity();
                    if (entity2 instanceof PlayerEntity && entity3 instanceof PlayerEntity && !((PlayerEntity)entity3).canAttack((PlayerEntity)entity2)) {
                        hitResult = null;
                    }
                }

                if (hitResult != null && !bl) {
                    this.onCollision(hitResult);
                    this.velocityDirty = true;
                }

                if (entity == null || this.m_27494754() <= 0) {
                    break;
                }

                hitResult = null;
            }

            if (this.isCritical()) {
                for (int i = 0; i < 4; i++) {
                    this.world
                        .addParticle(
                            ParticleTypes.CRIT,
                            this.x + this.velocityX * i / 4.0,
                            this.y + this.velocityY * i / 4.0,
                            this.z + this.velocityZ * i / 4.0,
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
            if (bl) {
                this.yaw = (float)(MathHelper.fastAtan2(-this.velocityX, -this.velocityZ) * 180.0F / (float)Math.PI);
            } else {
                this.yaw = (float)(MathHelper.fastAtan2(this.velocityX, this.velocityZ) * 180.0F / (float)Math.PI);
            }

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

            this.pitch = MathHelper.m_59757993(0.2F, this.lastPitch, this.pitch);
            this.yaw = MathHelper.m_59757993(0.2F, this.lastYaw, this.yaw);
            float h = 0.99F;
            float j = 0.05F;
            if (this.isInWater()) {
                for (int k = 0; k < 4; k++) {
                    float l = 0.25F;
                    this.world
                        .addParticle(
                            ParticleTypes.BUBBLE,
                            this.x - this.velocityX * 0.25,
                            this.y - this.velocityY * 0.25,
                            this.z - this.velocityZ * 0.25,
                            this.velocityX,
                            this.velocityY,
                            this.velocityZ
                        );
                }

                h = this.getDragInWater();
            }

            this.velocityX *= h;
            this.velocityY *= h;
            this.velocityZ *= h;
            if (!this.isNoGravity() && !bl) {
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

    protected void age() {
        this.inBlockTicks++;
        if (this.inBlockTicks >= 1200) {
            this.remove();
        }
    }

    protected void onCollision(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type == HitResult.Type.ENTITY) {
            this.onEntityHit((EntityHitResult)hitResult);
        } else if (type == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            BlockPos blockPos = blockHitResult.getPos();
            this.blockX = blockPos.getX();
            this.blockY = blockPos.getY();
            this.blockZ = blockPos.getZ();
            BlockState blockState = this.world.getBlockState(blockPos);
            this.block = blockState;
            Vec3d vec3d = blockHitResult.getFacePos();
            this.velocityX = (float)(vec3d.x - this.x);
            this.velocityY = (float)(vec3d.y - this.y);
            this.velocityZ = (float)(vec3d.z - this.z);
            float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ) * 20.0F;
            this.x = this.x - this.velocityX / f;
            this.y = this.y - this.velocityY / f;
            this.z = this.z - this.velocityZ / f;
            this.playSound(this.getHitSound(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            this.inGround = true;
            this.shake = 7;
            this.setCritical(false);
            this.m_45289666((byte)0);
            this.m_62441230(SoundEvents.ENTITY_ARROW_HIT);
            this.m_35683353(false);
            this.m_35061611();
            if (!blockState.isAir()) {
                this.block.onEntityCollision(this.world, blockPos, this);
            }
        }
    }

    private void m_35061611() {
        if (this.f_04230145 != null) {
            this.f_04230145.clear();
        }

        if (this.f_61957492 != null) {
            this.f_61957492.clear();
        }
    }

    protected void onEntityHit(EntityHitResult entityHitResult) {
        Entity entity = entityHitResult.getEntity();
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
        int i = MathHelper.ceil(f * this.damage);
        if (this.m_27494754() > 0) {
            if (this.f_61957492 == null) {
                this.f_61957492 = new IntOpenHashSet(5);
            }

            if (this.f_04230145 == null) {
                this.f_04230145 = Lists.newArrayListWithCapacity(5);
            }

            if (this.f_61957492.size() >= this.m_27494754() + 1) {
                this.remove();
                return;
            }

            this.f_61957492.add(entity.getNetworkId());
        }

        if (this.isCritical()) {
            i += this.random.nextInt(i / 2 + 2);
        }

        Entity entity2 = this.getEntity();
        DamageSource damageSource;
        if (entity2 == null) {
            damageSource = DamageSource.arrow(this, this);
        } else {
            damageSource = DamageSource.arrow(this, entity2);
        }

        if (this.isOnFire() && !(entity instanceof EndermanEntity)) {
            entity.setOnFireFor(5);
        }

        if (entity.takeDamage(damageSource, i)) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)entity;
                if (!this.world.isClient && this.m_27494754() <= 0) {
                    livingEntity.setStuckArrows(livingEntity.getStuckArrows() + 1);
                }

                if (this.punchLevel > 0) {
                    float g = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                    if (g > 0.0F) {
                        livingEntity.addVelocity(this.velocityX * this.punchLevel * 0.6F / g, 0.1, this.velocityZ * this.punchLevel * 0.6F / g);
                    }
                }

                if (entity2 instanceof LivingEntity) {
                    EnchantmentHelper.applyProtectionWildcard(livingEntity, entity2);
                    EnchantmentHelper.applyDamageWildcard((LivingEntity)entity2, livingEntity);
                }

                this.onHit(livingEntity);
                if (entity2 != null && livingEntity != entity2 && livingEntity instanceof PlayerEntity && entity2 instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)entity2).networkHandler.sendPacket(new GameEventS2CPacket(6, 0.0F));
                }

                if (!entity.isAlive() && this.f_04230145 != null) {
                    this.f_04230145.add(livingEntity);
                }

                if (!this.world.isClient && this.f_04230145 != null && entity2 instanceof ServerPlayerEntity) {
                    int j = this.f_04230145.size();
                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity2;
                    CriterionTriggers.f_62870089.m_02102013(serverPlayerEntity, this.f_04230145, j);
                }
            }

            this.playSound(this.f_90271068, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (this.m_27494754() <= 0 && !(entity instanceof EndermanEntity)) {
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
    }

    protected SoundEvent getHitSound() {
        return this.f_90271068;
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
            if ((entity2 != this.getEntity() || this.inAirTicks >= 5) && (this.f_61957492 == null || !this.f_61957492.contains(entity2.getNetworkId()))) {
                Box box = entity2.getShape().expand(0.3F);
                Optional<Vec3d> optional = box.clip(vec3d, vec3d2);
                if (optional.isPresent()) {
                    double e = vec3d.squaredDistanceTo(optional.get());
                    if (e < d || d == 0.0) {
                        entity = entity2;
                        d = e;
                    }
                }
            }
        }

        return entity;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("xTile", this.blockX);
        nbtCompound.putInt("yTile", this.blockY);
        nbtCompound.putInt("zTile", this.blockZ);
        nbtCompound.putShort("life", (short)this.inBlockTicks);
        if (this.block != null) {
            nbtCompound.put("inBlockState", NbtUtils.writeBlockState(this.block));
        }

        nbtCompound.putByte("shake", (byte)this.shake);
        nbtCompound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
        nbtCompound.putByte("pickup", (byte)this.pickup.ordinal());
        nbtCompound.putDouble("damage", this.damage);
        nbtCompound.putBoolean("crit", this.isCritical());
        nbtCompound.putByte("PierceLevel", this.m_27494754());
        if (this.shooter != null) {
            nbtCompound.putUuid("OwnerUUID", this.shooter);
        }

        nbtCompound.putString("SoundEvent", Registry.SOUND_EVENT.getKey(this.f_90271068).toString());
        nbtCompound.putBoolean("ShotFromCrossbow", this.m_22128904());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.blockX = nbtCompound.getInt("xTile");
        this.blockY = nbtCompound.getInt("yTile");
        this.blockZ = nbtCompound.getInt("zTile");
        this.inBlockTicks = nbtCompound.getShort("life");
        if (nbtCompound.contains("inBlockState", 10)) {
            this.block = NbtUtils.readBlockState(nbtCompound.getCompound("inBlockState"));
        }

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
        this.m_45289666(nbtCompound.getByte("PierceLevel"));
        if (nbtCompound.hasUuid("OwnerUUID")) {
            this.shooter = nbtCompound.getUuid("OwnerUUID");
        }

        if (nbtCompound.contains("SoundEvent", 8)) {
            this.f_90271068 = Registry.SOUND_EVENT.m_45772998(new Identifier(nbtCompound.getString("SoundEvent"))).orElse(null);
        }

        this.m_35683353(nbtCompound.getBoolean("ShotFromCrossbow"));
    }

    public void setOwner(@Nullable Entity entity) {
        this.shooter = entity == null ? null : entity.getUuid();
        if (entity instanceof PlayerEntity) {
            this.pickup = ((PlayerEntity)entity).abilities.creativeMode ? AbstractArrowEntity.Pickup.CREATIVE_ONLY : AbstractArrowEntity.Pickup.ALLOWED;
        }
    }

    @Nullable
    public Entity getEntity() {
        return this.shooter != null && this.world instanceof ServerWorld ? this.world.getEntity(this.shooter) : null;
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (!this.world.isClient && (this.inGround || this.isNoClip()) && this.shake <= 0) {
            boolean bl = this.pickup == AbstractArrowEntity.Pickup.ALLOWED
                || this.pickup == AbstractArrowEntity.Pickup.CREATIVE_ONLY && playerEntity.abilities.creativeMode
                || this.isNoClip() && this.getEntity().getUuid() == playerEntity.getUuid();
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
        this.setCritical(1, bl);
    }

    public void m_45289666(byte b) {
        this.syncedData.set(f_03607080, b);
    }

    private void setCritical(int i, boolean bl) {
        byte b = this.syncedData.get(PROJECTILE_FLAGS);
        if (bl) {
            this.syncedData.set(PROJECTILE_FLAGS, (byte)(b | i));
        } else {
            this.syncedData.set(PROJECTILE_FLAGS, (byte)(b & ~i));
        }
    }

    public boolean isCritical() {
        byte b = this.syncedData.get(PROJECTILE_FLAGS);
        return (b & 1) != 0;
    }

    public boolean m_22128904() {
        byte b = this.syncedData.get(PROJECTILE_FLAGS);
        return (b & 4) != 0;
    }

    public byte m_27494754() {
        return this.syncedData.get(f_03607080);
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

    protected float getDragInWater() {
        return 0.6F;
    }

    public void setNoClip(boolean bl) {
        this.noClip = bl;
        this.setCritical(2, bl);
    }

    public boolean isNoClip() {
        return !this.world.isClient ? this.noClip : (this.syncedData.get(PROJECTILE_FLAGS) & 2) != 0;
    }

    public void m_35683353(boolean bl) {
        this.setCritical(4, bl);
    }

    @Override
    public Packet<?> m_00781305() {
        Entity entity = this.getEntity();
        return new AddEntityS2CPacket(this, entity == null ? 0 : entity.getNetworkId());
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

