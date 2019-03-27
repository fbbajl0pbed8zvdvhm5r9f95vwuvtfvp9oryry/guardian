package net.minecraft.entity.projectile;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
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
    private SoundEvent f_90271068 = this.getHitSound();
    private IntOpenHashSet f_61957492;
    private List<Entity> f_04230145;

    protected AbstractArrowEntity(EntityType<? extends AbstractArrowEntity> entityType, World world) {
        super(entityType, world);
    }

    protected AbstractArrowEntity(EntityType<? extends AbstractArrowEntity> entityType, double d, double e, double f, World world) {
        this(entityType, world);
        this.setPosition(d, e, f);
    }

    protected AbstractArrowEntity(EntityType<? extends AbstractArrowEntity> entityType, LivingEntity livingEntity, World world) {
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

    public void m_65349631(Entity entity, float f, float g, float h, float i, float j) {
        float k = -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        float l = -MathHelper.sin(f * (float) (Math.PI / 180.0));
        float m = MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(f * (float) (Math.PI / 180.0));
        this.dispense(k, l, m, i, j);
        this.m_28162558(this.m_94091929().add(entity.m_94091929().x, entity.onGround ? 0.0 : entity.m_94091929().y, entity.m_94091929().z));
    }

    @Override
    public void dispense(double d, double e, double f, float g, float h) {
        Vec3d vec3d = new Vec3d(d, e, f)
            .normalize()
            .add(this.random.nextGaussian() * 0.0075F * h, this.random.nextGaussian() * 0.0075F * h, this.random.nextGaussian() * 0.0075F * h)
            .scale(g);
        this.m_28162558(vec3d);
        float i = MathHelper.sqrt(m_23572928(vec3d));
        this.yaw = (float)(MathHelper.fastAtan2(vec3d.x, vec3d.z) * 180.0F / (float)Math.PI);
        this.pitch = (float)(MathHelper.fastAtan2(vec3d.y, i) * 180.0F / (float)Math.PI);
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.inBlockTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        boolean bl = this.isNoClip();
        Vec3d vec3d = this.m_94091929();
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float f = MathHelper.sqrt(m_23572928(vec3d));
            this.yaw = (float)(MathHelper.fastAtan2(vec3d.x, vec3d.z) * 180.0F / (float)Math.PI);
            this.pitch = (float)(MathHelper.fastAtan2(vec3d.y, f) * 180.0F / (float)Math.PI);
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
                this.m_28162558(vec3d.m_17023014(this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F));
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            } else {
                this.age();
            }

            this.inGroundTicks++;
        } else {
            this.inGroundTicks = 0;
            this.inAirTicks++;
            Vec3d vec3d2 = new Vec3d(this.x, this.y, this.z);
            Vec3d vec3d3 = vec3d2.add(vec3d);
            HitResult hitResult = this.world.m_67280428(new C_17247191(vec3d2, vec3d3, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this));
            if (hitResult.getType() != HitResult.Type.MISS) {
                vec3d3 = hitResult.getFacePos();
            }

            while (!this.removed) {
                EntityHitResult entityHitResult = this.getEntityCollision(vec3d2, vec3d3);
                if (entityHitResult != null) {
                    hitResult = entityHitResult;
                }

                if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
                    Entity entity = ((EntityHitResult)hitResult).getEntity();
                    Entity entity2 = this.getEntity();
                    if (entity instanceof PlayerEntity && entity2 instanceof PlayerEntity && !((PlayerEntity)entity2).canAttack((PlayerEntity)entity)) {
                        hitResult = null;
                    }
                }

                if (hitResult != null && !bl) {
                    this.onCollision(hitResult);
                    this.velocityDirty = true;
                }

                if (entityHitResult == null || this.m_27494754() <= 0) {
                    break;
                }

                hitResult = null;
            }

            vec3d = this.m_94091929();
            double d = vec3d.x;
            double e = vec3d.y;
            double g = vec3d.z;
            if (this.isCritical()) {
                for (int i = 0; i < 4; i++) {
                    this.world.addParticle(ParticleTypes.CRIT, this.x + d * i / 4.0, this.y + e * i / 4.0, this.z + g * i / 4.0, -d, -e + 0.2, -g);
                }
            }

            this.x += d;
            this.y += e;
            this.z += g;
            float h = MathHelper.sqrt(m_23572928(vec3d));
            if (bl) {
                this.yaw = (float)(MathHelper.fastAtan2(-d, -g) * 180.0F / (float)Math.PI);
            } else {
                this.yaw = (float)(MathHelper.fastAtan2(d, g) * 180.0F / (float)Math.PI);
            }

            this.pitch = (float)(MathHelper.fastAtan2(e, h) * 180.0F / (float)Math.PI);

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
            float j = 0.99F;
            float k = 0.05F;
            if (this.isInWater()) {
                for (int l = 0; l < 4; l++) {
                    float m = 0.25F;
                    this.world.addParticle(ParticleTypes.BUBBLE, this.x - d * 0.25, this.y - e * 0.25, this.z - g * 0.25, d, e, g);
                }

                j = this.getDragInWater();
            }

            this.m_28162558(vec3d.scale(j));
            if (!this.isNoGravity() && !bl) {
                Vec3d vec3d4 = this.m_94091929();
                this.m_32166403(vec3d4.x, vec3d4.y - 0.05F, vec3d4.z);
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
        this.m_32166403(d, e, f);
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
            Vec3d vec3d = blockHitResult.getFacePos().subtract(this.x, this.y, this.z);
            this.m_28162558(vec3d);
            Vec3d vec3d2 = vec3d.normalize().scale(0.05F);
            this.x = this.x - vec3d2.x;
            this.y = this.y - vec3d2.y;
            this.z = this.z - vec3d2.z;
            this.playSound(this.m_23409205(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            this.inGround = true;
            this.shake = 7;
            this.setCritical(false);
            this.m_45289666((byte)0);
            this.m_62441230(SoundEvents.ENTITY_ARROW_HIT);
            this.m_35683353(false);
            this.m_35061611();
            blockState.m_73139051(this.world, blockState, blockHitResult, this);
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
        float f = (float)this.m_94091929().length();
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
            if (entity2 instanceof LivingEntity) {
                ((LivingEntity)entity2).setLastAttackedMob(entity);
            }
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
                    Vec3d vec3d = this.m_94091929().m_17023014(1.0, 0.0, 1.0).normalize().scale(this.punchLevel * 0.6);
                    if (vec3d.squaredDistanceToOrigin() > 0.0) {
                        livingEntity.addVelocity(vec3d.x, 0.1, vec3d.z);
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

                if (!this.world.isClient && entity2 instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity2;
                    if (this.f_04230145 != null && this.m_22128904()) {
                        CriterionTriggers.f_62870089.m_02102013(serverPlayerEntity, this.f_04230145, this.f_04230145.size());
                    } else if (!entity.isAlive() && this.m_22128904()) {
                        CriterionTriggers.f_62870089.m_02102013(serverPlayerEntity, Arrays.asList(entity), 0);
                    }
                }
            }

            this.playSound(this.f_90271068, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (this.m_27494754() <= 0 && !(entity instanceof EndermanEntity)) {
                this.remove();
            }
        } else {
            this.m_28162558(this.m_94091929().scale(-0.1));
            this.yaw += 180.0F;
            this.lastYaw += 180.0F;
            this.inAirTicks = 0;
            if (!this.world.isClient && this.m_94091929().squaredDistanceToOrigin() < 1.0E-7) {
                if (this.pickup == AbstractArrowEntity.Pickup.ALLOWED) {
                    this.dropItem(this.asItemStack(), 0.1F);
                }

                this.remove();
            }
        }
    }

    protected SoundEvent getHitSound() {
        return SoundEvents.ENTITY_ARROW_HIT;
    }

    protected final SoundEvent m_23409205() {
        return this.f_90271068;
    }

    @Override
    public void move(MoverType moverType, Vec3d vec3d) {
        super.move(moverType, vec3d);
        if (this.inGround) {
            this.blockX = MathHelper.floor(this.x);
            this.blockY = MathHelper.floor(this.y);
            this.blockZ = MathHelper.floor(this.z);
        }
    }

    protected void onHit(LivingEntity livingEntity) {
    }

    @Nullable
    protected EntityHitResult getEntityCollision(Vec3d vec3d, Vec3d vec3d2) {
        return ProjectileUtils.m_79344098(
            this.world,
            this,
            vec3d,
            vec3d2,
            this.getShape().m_78709828(this.m_94091929()).expand(1.0),
            entity -> !entity.isSpectator()
                && entity.isAlive()
                && entity.hasCollision()
                && (entity != this.getEntity() || this.inAirTicks >= 5)
                && (this.f_61957492 == null || !this.f_61957492.contains(entity.getNetworkId()))
        );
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
            this.f_90271068 = Registry.SOUND_EVENT.m_45772998(new Identifier(nbtCompound.getString("SoundEvent"))).orElse(this.getHitSound());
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
        return this.shooter != null && this.world instanceof ServerWorld ? ((ServerWorld)this.world).getEntity(this.shooter) : null;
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
    protected float m_42089492(C_76709098 c_76709098, C_40419101 c_40419101) {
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

