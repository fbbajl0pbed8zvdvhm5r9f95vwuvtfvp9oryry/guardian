package net.minecraft.entity.living;

import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.Dynamic;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.FrostWalkerEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.damage.DamageHelper;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffectUtils;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.animal.FlyingAnimal;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPickupS2CPacket;
import net.minecraft.potion.PotionUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_51222497;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;
import org.apache.commons.lang3.tuple.Pair;

public abstract class LivingEntity extends Entity {
    private static final UUID SPRINTING_SPEED_MODIFIER_ID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final AttributeModifier SPRINTING_SPEED_MODIFIER = new AttributeModifier(
            SPRINTING_SPEED_MODIFIER_ID, "Sprinting speed boost", 0.3F, AttributeModifier.C_61314145.MULTIPLY_TOTAL
        )
        .setSerialized(false);
    protected static final DataAttribute<Byte> SHARED_FLAGS = SyncedData.registerSerializer(LivingEntity.class, DataSerializers.BYTE);
    private static final DataAttribute<Float> HEALTH = SyncedData.registerSerializer(LivingEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> EFFECT_PARTICLES_COLOR = SyncedData.registerSerializer(LivingEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> EFFECT_PARTICLES_AMBIENT = SyncedData.registerSerializer(LivingEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> STUCK_ARROWS = SyncedData.registerSerializer(LivingEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Optional<BlockPos>> f_26082167 = SyncedData.registerSerializer(LivingEntity.class, DataSerializers.OPTIONAL_BLOCK_POS);
    protected static final C_40419101 f_41643368 = C_40419101.m_41022179(0.2F, 0.2F);
    private AbstractEntityAttributeContainer attributes;
    private final DamageTracker damageTracker = new DamageTracker(this);
    private final Map<StatusEffect, StatusEffectInstance> statusEffects = Maps.newHashMap();
    private final DefaultedList<ItemStack> itemsInHands = DefaultedList.of(2, ItemStack.EMPTY);
    private final DefaultedList<ItemStack> armor = DefaultedList.of(4, ItemStack.EMPTY);
    public boolean armSwinging;
    public InteractionHand swingingArm;
    public int armSwingingTicks;
    public int arrowDespawnTimer;
    public int damagedTimer;
    public int damagedTime;
    public float damagedSwingDir;
    public int deathTicks;
    public float lastAttackAnimationProgress;
    public float attackAnimationProgress;
    protected int lastAttackedTicks;
    public float lastWalkAnimationSpeed;
    public float walkAnimationSpeed;
    public float walkAnimationProgress;
    public final int invulnerableTicks = 20;
    public final float f_26584770;
    public final float f_75186175;
    public float bodyYaw;
    public float lastBodyYaw;
    public float headYaw;
    public float lastHeadYaw;
    public float flyingSpeed = 0.02F;
    protected PlayerEntity attackingPlayer;
    protected int playerHitTimer;
    protected boolean dead;
    protected int farFromPlayerTicks;
    protected float lastWalkProgress;
    protected float walkProgress;
    protected float totalWalkDistance;
    protected float lastTotalWalkDistance;
    protected float rotationOffset;
    protected int score;
    protected float lastDamageTaken;
    protected boolean jumping;
    public float sidewaysSpeed;
    public float verticalSpeed;
    public float forwardSpeed;
    public float rotationSpeed;
    protected int lerpSteps;
    protected double lerpX;
    protected double lerpY;
    protected double lerpZ;
    protected double lerpYaw;
    protected double lerpPitch;
    protected double f_37357557;
    protected int f_50629512;
    private boolean effectsChanged = true;
    @Nullable
    private LivingEntity attacker;
    private int lastAttackedTime;
    private LivingEntity lastAttackedMob;
    private int lastAttackTime;
    private float speed;
    private int jumpingCooldown;
    private float absorption;
    protected ItemStack itemInUse = ItemStack.EMPTY;
    protected int itemInUseDuration;
    protected int flyingTicks;
    private BlockPos pos;
    private DamageSource lastDamageSource;
    private long lastDamagedTime;
    protected int f_07017709;
    private float swimAmount;
    private float lastSwimAmount;
    protected C_51222497<?> f_97351903;

    protected LivingEntity(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
        this.initAttributes();
        this.setHealth(this.getMaxHealth());
        this.blocksBuilding = true;
        this.f_75186175 = (float)((Math.random() + 1.0) * 0.01F);
        this.setPosition(this.x, this.y, this.z);
        this.f_26584770 = (float)Math.random() * 12398.0F;
        this.yaw = (float)(Math.random() * (float) (Math.PI * 2));
        this.headYaw = this.yaw;
        this.stepHeight = 0.6F;
        this.f_97351903 = this.m_00351985(new Dynamic<>(NbtOps.INSTANCE, new NbtCompound()));
    }

    public C_51222497<?> m_14073201() {
        return this.f_97351903;
    }

    protected C_51222497<?> m_00351985(Dynamic<?> dynamic) {
        return new C_51222497<>(ImmutableList.of(), ImmutableList.of(), dynamic);
    }

    @Override
    public void discard() {
        this.takeDamage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
    }

    public boolean m_33497769(EntityType<?> entityType) {
        return true;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(SHARED_FLAGS, (byte)0);
        this.syncedData.register(EFFECT_PARTICLES_COLOR, 0);
        this.syncedData.register(EFFECT_PARTICLES_AMBIENT, false);
        this.syncedData.register(STUCK_ARROWS, 0);
        this.syncedData.register(HEALTH, 1.0F);
        this.syncedData.register(f_26082167, Optional.empty());
    }

    protected void initAttributes() {
        this.getAttributes().register(EntityAttributes.MAX_HEALTH);
        this.getAttributes().register(EntityAttributes.KNOCKBACK_RESISTANCE);
        this.getAttributes().register(EntityAttributes.MOVEMENT_SPEED);
        this.getAttributes().register(EntityAttributes.ARMOR);
        this.getAttributes().register(EntityAttributes.ARMOR_TOUGHNESS);
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        if (!this.isInWater()) {
            this.checkWaterState();
        }

        if (!this.world.isClient && this.fallDistance > 3.0F && bl) {
            float f = MathHelper.ceil(this.fallDistance - 3.0F);
            if (!blockState.isAir()) {
                double e = Math.min(0.2F + f / 15.0F, 2.5);
                int i = (int)(150.0 * e);
                ((ServerWorld)this.world)
                    .addParticle(new BlockParticleOptions(ParticleTypes.BLOCK, blockState), this.x, this.y, this.z, i, 0.0, 0.0, 0.0, 0.15F);
            }
        }

        super.checkFallDamage(d, bl, blockState, blockPos);
    }

    public boolean canBreatheUnderwater() {
        return this.getMobType() == MobType.UNDEAD;
    }

    @Environment(EnvType.CLIENT)
    public float getSwimAmount(float f) {
        return MathHelper.m_59757993(f, this.lastSwimAmount, this.swimAmount);
    }

    @Override
    public void baseTick() {
        this.lastAttackAnimationProgress = this.attackAnimationProgress;
        if (this.firstTick) {
            this.getSleepingPos().ifPresent(this::m_57357409);
        }

        super.baseTick();
        this.world.m_29372137().push("livingEntityBaseTick");
        boolean bl = this instanceof PlayerEntity;
        if (this.isAlive()) {
            if (this.isInWall()) {
                this.takeDamage(DamageSource.IN_WALL, 1.0F);
            } else if (bl && !this.world.getWorldBorder().contains(this.getShape())) {
                double d = this.world.getWorldBorder().getDistanceFrom(this) + this.world.getWorldBorder().getSafeZone();
                if (d < 0.0) {
                    double e = this.world.getWorldBorder().getDamagePerBlock();
                    if (e > 0.0) {
                        this.takeDamage(DamageSource.IN_WALL, Math.max(1, MathHelper.floor(-d * e)));
                    }
                }
            }
        }

        if (this.isImmuneToFire() || this.world.isClient) {
            this.extinguish();
        }

        boolean bl2 = bl && ((PlayerEntity)this).abilities.invulnerable;
        if (this.isAlive()) {
            if (this.isSubmergedIn(FluidTags.WATER)
                && this.world.getBlockState(new BlockPos(this.x, this.y + this.getEyeHeight(), this.z)).getBlock() != Blocks.BUBBLE_COLUMN) {
                if (!this.canBreatheUnderwater() && !StatusEffectUtils.hasWaterBreathing(this) && !bl2) {
                    this.setBreath(this.updateBreathUnderwater(this.getBreath()));
                    if (this.getBreath() == -20) {
                        this.setBreath(0);
                        Vec3d vec3d = this.m_94091929();

                        for (int i = 0; i < 8; i++) {
                            float f = this.random.nextFloat() - this.random.nextFloat();
                            float g = this.random.nextFloat() - this.random.nextFloat();
                            float h = this.random.nextFloat() - this.random.nextFloat();
                            this.world.addParticle(ParticleTypes.BUBBLE, this.x + f, this.y + g, this.z + h, vec3d.x, vec3d.y, vec3d.z);
                        }

                        this.takeDamage(DamageSource.DROWN, 2.0F);
                    }
                }

                if (!this.world.isClient && this.isRiding() && this.getMount() != null && !this.getMount().isRideableUnderwater()) {
                    this.stopRiding();
                }
            } else if (this.getBreath() < this.getMaxBreath()) {
                this.setBreath(this.increaseBreath(this.getBreath()));
            }

            if (!this.world.isClient) {
                BlockPos blockPos = new BlockPos(this);
                if (!Objects.equal(this.pos, blockPos)) {
                    this.pos = blockPos;
                    this.applyMovementEffects(blockPos);
                }
            }
        }

        if (this.isAlive() && this.isWetOrInBubbleColumn()) {
            this.extinguish();
        }

        if (this.damagedTimer > 0) {
            this.damagedTimer--;
        }

        if (this.invulnerableTimer > 0 && !(this instanceof ServerPlayerEntity)) {
            this.invulnerableTimer--;
        }

        if (this.getHealth() <= 0.0F) {
            this.tickPostDeath();
        }

        if (this.playerHitTimer > 0) {
            this.playerHitTimer--;
        } else {
            this.attackingPlayer = null;
        }

        if (this.lastAttackedMob != null && !this.lastAttackedMob.isAlive()) {
            this.lastAttackedMob = null;
        }

        if (this.attacker != null) {
            if (!this.attacker.isAlive()) {
                this.setAttacker(null);
            } else if (this.ticks - this.lastAttackedTime > 100) {
                this.setAttacker(null);
            }
        }

        this.tickStatusEffects();
        this.lastTotalWalkDistance = this.totalWalkDistance;
        this.lastBodyYaw = this.bodyYaw;
        this.lastHeadYaw = this.headYaw;
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.world.m_29372137().pop();
    }

    protected void applyMovementEffects(BlockPos blockPos) {
        int i = EnchantmentHelper.getLevel(Enchantments.FROST_WALKER, this);
        if (i > 0) {
            FrostWalkerEnchantment.apply(this, this.world, blockPos, i);
        }
    }

    public boolean isBaby() {
        return false;
    }

    public float m_46868282() {
        return this.isBaby() ? 0.5F : 1.0F;
    }

    @Override
    public boolean isRideableUnderwater() {
        return false;
    }

    protected void tickPostDeath() {
        this.deathTicks++;
        if (this.deathTicks == 20) {
            if (!this.world.isClient
                && (this.shouldDropXp() || this.playerHitTimer > 0 && this.isGrownUp() && this.world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT))) {
                int i = this.getXpDrop(this.attackingPlayer);

                while (i > 0) {
                    int j = ExperienceOrbEntity.roundSize(i);
                    i -= j;
                    this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y, this.z, j));
                }
            }

            this.remove();

            for (int k = 0; k < 20; k++) {
                double d = this.random.nextGaussian() * 0.02;
                double e = this.random.nextGaussian() * 0.02;
                double f = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleTypes.POOF,
                        this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                        this.y + this.random.nextFloat() * this.m_94915055(),
                        this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                        d,
                        e,
                        f
                    );
            }
        }
    }

    protected boolean isGrownUp() {
        return !this.isBaby();
    }

    protected int updateBreathUnderwater(int i) {
        int j = EnchantmentHelper.getRespirationLevel(this);
        return j > 0 && this.random.nextInt(j + 1) > 0 ? i : i - 1;
    }

    protected int increaseBreath(int i) {
        return Math.min(i + 4, this.getMaxBreath());
    }

    protected int getXpDrop(PlayerEntity playerEntity) {
        return 0;
    }

    protected boolean shouldDropXp() {
        return false;
    }

    public Random getRandom() {
        return this.random;
    }

    @Nullable
    public LivingEntity getAttacker() {
        return this.attacker;
    }

    public int getLastAttackedTime() {
        return this.lastAttackedTime;
    }

    public void setAttacker(@Nullable LivingEntity livingEntity) {
        this.attacker = livingEntity;
        this.lastAttackedTime = this.ticks;
    }

    @Nullable
    public LivingEntity getLastAttackedMob() {
        return this.lastAttackedMob;
    }

    public int getLastAttackTime() {
        return this.lastAttackTime;
    }

    public void setLastAttackedMob(Entity entity) {
        if (entity instanceof LivingEntity) {
            this.lastAttackedMob = (LivingEntity)entity;
        } else {
            this.lastAttackedMob = null;
        }

        this.lastAttackTime = this.ticks;
    }

    public int getDespawnTimer() {
        return this.farFromPlayerTicks;
    }

    public void m_43992679(int i) {
        this.farFromPlayerTicks = i;
    }

    protected void playEquipSound(ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            SoundEvent soundEvent = SoundEvents.ITEM_ARMOR_EQUIP_GENERIC;
            Item item = itemStack.getItem();
            if (item instanceof ArmorItem) {
                soundEvent = ((ArmorItem)item).getTier().getEquipSound();
            } else if (item == Items.ELYTRA) {
                soundEvent = SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA;
            }

            this.playSound(soundEvent, 1.0F, 1.0F);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putFloat("Health", this.getHealth());
        nbtCompound.putShort("HurtTime", (short)this.damagedTimer);
        nbtCompound.putInt("HurtByTimestamp", this.lastAttackedTime);
        nbtCompound.putShort("DeathTime", (short)this.deathTicks);
        nbtCompound.putFloat("AbsorptionAmount", this.getAbsorption());

        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            ItemStack itemStack = this.getEquipment(equipmentSlot);
            if (!itemStack.isEmpty()) {
                this.getAttributes().removeModifiers(itemStack.getAttributeModifiers(equipmentSlot));
            }
        }

        nbtCompound.put("Attributes", EntityAttributes.toNbt(this.getAttributes()));

        for (EquipmentSlot equipmentSlot2 : EquipmentSlot.values()) {
            ItemStack itemStack2 = this.getEquipment(equipmentSlot2);
            if (!itemStack2.isEmpty()) {
                this.getAttributes().addModifiers(itemStack2.getAttributeModifiers(equipmentSlot2));
            }
        }

        if (!this.statusEffects.isEmpty()) {
            NbtList nbtList = new NbtList();

            for (StatusEffectInstance statusEffectInstance : this.statusEffects.values()) {
                nbtList.add(statusEffectInstance.toNbt(new NbtCompound()));
            }

            nbtCompound.put("ActiveEffects", nbtList);
        }

        nbtCompound.putBoolean("FallFlying", this.isFallFlying());
        this.getSleepingPos().ifPresent(blockPos -> {
            nbtCompound.putInt("SleepingX", blockPos.getX());
            nbtCompound.putInt("SleepingY", blockPos.getY());
            nbtCompound.putInt("SleepingZ", blockPos.getZ());
        });
        nbtCompound.put("Brain", this.f_97351903.m_66868116(NbtOps.INSTANCE));
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.setAbsorption(nbtCompound.getFloat("AbsorptionAmount"));
        if (nbtCompound.contains("Attributes", 9) && this.world != null && !this.world.isClient) {
            EntityAttributes.readNbt(this.getAttributes(), nbtCompound.getList("Attributes", 10));
        }

        if (nbtCompound.contains("ActiveEffects", 9)) {
            NbtList nbtList = nbtCompound.getList("ActiveEffects", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtCompound2);
                if (statusEffectInstance != null) {
                    this.statusEffects.put(statusEffectInstance.getEffect(), statusEffectInstance);
                }
            }
        }

        if (nbtCompound.contains("Health", 99)) {
            this.setHealth(nbtCompound.getFloat("Health"));
        }

        this.damagedTimer = nbtCompound.getShort("HurtTime");
        this.deathTicks = nbtCompound.getShort("DeathTime");
        this.lastAttackedTime = nbtCompound.getInt("HurtByTimestamp");
        if (nbtCompound.contains("Team", 8)) {
            String string = nbtCompound.getString("Team");
            Team team = this.world.getScoreboard().getTeam(string);
            boolean bl = team != null && this.world.getScoreboard().addMemberToTeam(this.getUuidString(), team);
            if (!bl) {
                LOGGER.warn("Unable to add mob to team \"{}\" (that team probably doesn't exist)", string);
            }
        }

        if (nbtCompound.getBoolean("FallFlying")) {
            this.setFlag(7, true);
        }

        if (nbtCompound.contains("SleepingX", 99) && nbtCompound.contains("SleepingY", 99) && nbtCompound.contains("SleepingZ", 99)) {
            BlockPos blockPos = new BlockPos(nbtCompound.getInt("SleepingX"), nbtCompound.getInt("SleepingY"), nbtCompound.getInt("SleepingZ"));
            this.m_29785174(blockPos);
            this.syncedData.set(f_34878948, C_76709098.SLEEPING);
            if (!this.firstTick) {
                this.m_57357409(blockPos);
            }
        }

        if (nbtCompound.contains("Brain", 10)) {
            this.f_97351903 = this.m_00351985(new Dynamic<>(NbtOps.INSTANCE, nbtCompound.get("Brain")));
        }
    }

    protected void tickStatusEffects() {
        Iterator<StatusEffect> iterator = this.statusEffects.keySet().iterator();

        try {
            while (iterator.hasNext()) {
                StatusEffect statusEffect = iterator.next();
                StatusEffectInstance statusEffectInstance = this.statusEffects.get(statusEffect);
                if (!statusEffectInstance.tick(this)) {
                    if (!this.world.isClient) {
                        iterator.remove();
                        this.onStatusEffectRemoved(statusEffectInstance);
                    }
                } else if (statusEffectInstance.getDuration() % 600 == 0) {
                    this.onStatusEffectUpgraded(statusEffectInstance, false);
                }
            }
        } catch (ConcurrentModificationException var11) {
        }

        if (this.effectsChanged) {
            if (!this.world.isClient) {
                this.updateVisibility();
            }

            this.effectsChanged = false;
        }

        int i = this.syncedData.get(EFFECT_PARTICLES_COLOR);
        boolean bl = this.syncedData.get(EFFECT_PARTICLES_AMBIENT);
        if (i > 0) {
            boolean bl2;
            if (this.isInvisible()) {
                bl2 = this.random.nextInt(15) == 0;
            } else {
                bl2 = this.random.nextBoolean();
            }

            if (bl) {
                bl2 &= this.random.nextInt(5) == 0;
            }

            if (bl2 && i > 0) {
                double d = (i >> 16 & 0xFF) / 255.0;
                double e = (i >> 8 & 0xFF) / 255.0;
                double f = (i >> 0 & 0xFF) / 255.0;
                this.world
                    .addParticle(
                        bl ? ParticleTypes.AMBIENT_ENTITY_EFFECT : ParticleTypes.ENTITY_EFFECT,
                        this.x + (this.random.nextDouble() - 0.5) * this.m_64705399(),
                        this.y + this.random.nextDouble() * this.m_94915055(),
                        this.z + (this.random.nextDouble() - 0.5) * this.m_64705399(),
                        d,
                        e,
                        f
                    );
            }
        }
    }

    protected void updateVisibility() {
        if (this.statusEffects.isEmpty()) {
            this.clearEffectParticles();
            this.setInvisible(false);
        } else {
            Collection<StatusEffectInstance> collection = this.statusEffects.values();
            this.syncedData.set(EFFECT_PARTICLES_AMBIENT, areAllEffectsAmbient(collection));
            this.syncedData.set(EFFECT_PARTICLES_COLOR, PotionUtils.getColor(collection));
            this.setInvisible(this.hasStatusEffect(StatusEffects.INVISIBILITY));
        }
    }

    public double m_92334041(@Nullable Entity entity) {
        double d = 1.0;
        if (this.isSneaking()) {
            d *= 0.8;
        }

        if (this.isInvisible()) {
            float f = this.m_13261009();
            if (f < 0.1F) {
                f = 0.1F;
            }

            d *= 0.7 * f;
        }

        if (entity != null) {
            ItemStack itemStack = this.getEquipment(EquipmentSlot.HEAD);
            Item item = itemStack.getItem();
            EntityType<?> entityType = entity.getType();
            if (entityType == EntityType.SKELETON && item == Items.SKELETON_SKULL
                || entityType == EntityType.ZOMBIE && item == Items.ZOMBIE_HEAD
                || entityType == EntityType.CREEPER && item == Items.CREEPER_HEAD) {
                d *= 0.5;
            }
        }

        return d;
    }

    public boolean m_86340949(LivingEntity livingEntity) {
        return true;
    }

    public boolean m_42581783(LivingEntity livingEntity, C_33411697 c_33411697) {
        return c_33411697.m_86801959(this, livingEntity);
    }

    public static boolean areAllEffectsAmbient(Collection<StatusEffectInstance> collection) {
        for (StatusEffectInstance statusEffectInstance : collection) {
            if (!statusEffectInstance.isAmbient()) {
                return false;
            }
        }

        return true;
    }

    protected void clearEffectParticles() {
        this.syncedData.set(EFFECT_PARTICLES_AMBIENT, false);
        this.syncedData.set(EFFECT_PARTICLES_COLOR, 0);
    }

    public boolean clearStatusEffects() {
        if (this.world.isClient) {
            return false;
        }

        Iterator<StatusEffectInstance> iterator = this.statusEffects.values().iterator();

        boolean bl;
        for (bl = false; iterator.hasNext(); bl = true) {
            this.onStatusEffectRemoved(iterator.next());
            iterator.remove();
        }

        return bl;
    }

    public Collection<StatusEffectInstance> getStatusEffects() {
        return this.statusEffects.values();
    }

    public Map<StatusEffect, StatusEffectInstance> getEffects() {
        return this.statusEffects;
    }

    public boolean hasStatusEffect(StatusEffect statusEffect) {
        return this.statusEffects.containsKey(statusEffect);
    }

    @Nullable
    public StatusEffectInstance getEffectInstance(StatusEffect statusEffect) {
        return this.statusEffects.get(statusEffect);
    }

    public boolean addStatusEffect(StatusEffectInstance statusEffectInstance) {
        if (!this.canHaveStatusEffect(statusEffectInstance)) {
            return false;
        } else {
            StatusEffectInstance statusEffectInstance2 = this.statusEffects.get(statusEffectInstance.getEffect());
            if (statusEffectInstance2 == null) {
                this.statusEffects.put(statusEffectInstance.getEffect(), statusEffectInstance);
                this.onStatusEffectApplied(statusEffectInstance);
                return true;
            } else if (statusEffectInstance2.combine(statusEffectInstance)) {
                this.onStatusEffectUpgraded(statusEffectInstance2, true);
                return true;
            } else {
                return false;
            }
        }
    }

    public boolean canHaveStatusEffect(StatusEffectInstance statusEffectInstance) {
        if (this.getMobType() == MobType.UNDEAD) {
            StatusEffect statusEffect = statusEffectInstance.getEffect();
            if (statusEffect == StatusEffects.REGENERATION || statusEffect == StatusEffects.POISON) {
                return false;
            }
        }

        return true;
    }

    public boolean isAffectedBySmite() {
        return this.getMobType() == MobType.UNDEAD;
    }

    @Nullable
    public StatusEffectInstance removeEffect(@Nullable StatusEffect statusEffect) {
        return this.statusEffects.remove(statusEffect);
    }

    public boolean removeStatusEffect(StatusEffect statusEffect) {
        StatusEffectInstance statusEffectInstance = this.removeEffect(statusEffect);
        if (statusEffectInstance != null) {
            this.onStatusEffectRemoved(statusEffectInstance);
            return true;
        } else {
            return false;
        }
    }

    protected void onStatusEffectApplied(StatusEffectInstance statusEffectInstance) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            statusEffectInstance.getEffect().addModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
        }
    }

    protected void onStatusEffectUpgraded(StatusEffectInstance statusEffectInstance, boolean bl) {
        this.effectsChanged = true;
        if (bl && !this.world.isClient) {
            StatusEffect statusEffect = statusEffectInstance.getEffect();
            statusEffect.removeModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
            statusEffect.addModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
        }
    }

    protected void onStatusEffectRemoved(StatusEffectInstance statusEffectInstance) {
        this.effectsChanged = true;
        if (!this.world.isClient) {
            statusEffectInstance.getEffect().removeModifiers(this, this.getAttributes(), statusEffectInstance.getAmplifier());
        }
    }

    public void heal(float f) {
        float g = this.getHealth();
        if (g > 0.0F) {
            this.setHealth(g + f);
        }
    }

    public float getHealth() {
        return this.syncedData.get(HEALTH);
    }

    public void setHealth(float f) {
        this.syncedData.set(HEALTH, MathHelper.clamp(f, 0.0F, this.getMaxHealth()));
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.world.isClient) {
            return false;
        }

        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (damageSource.isFire() && this.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
            return false;
        }

        if (this.isSleeping() && !this.world.isClient) {
            this.stopSleeping();
        }

        this.farFromPlayerTicks = 0;
        float g = f;
        if ((damageSource == DamageSource.ANVIL || damageSource == DamageSource.FALLING_BLOCK) && !this.getEquipment(EquipmentSlot.HEAD).isEmpty()) {
            this.getEquipment(EquipmentSlot.HEAD)
                .takeDamageAndBreak((int)(f * 4.0F + this.random.nextFloat() * f * 2.0F), this, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.HEAD));
            f *= 0.75F;
        }

        boolean bl = false;
        float h = 0.0F;
        if (f > 0.0F && this.bypassesShield(damageSource)) {
            this.damageShield(f);
            h = f;
            f = 0.0F;
            if (!damageSource.isProjectile()) {
                Entity entity = damageSource.getSource();
                if (entity instanceof LivingEntity) {
                    this.blockWithShield((LivingEntity)entity);
                }
            }

            bl = true;
        }

        this.walkAnimationSpeed = 1.5F;
        boolean bl2 = true;
        if (this.invulnerableTimer > 10.0F) {
            if (f <= this.lastDamageTaken) {
                return false;
            }

            this.applyDamage(damageSource, f - this.lastDamageTaken);
            this.lastDamageTaken = f;
            bl2 = false;
        } else {
            this.lastDamageTaken = f;
            this.invulnerableTimer = 20;
            this.applyDamage(damageSource, f);
            this.damagedTime = 10;
            this.damagedTimer = this.damagedTime;
        }

        this.damagedSwingDir = 0.0F;
        Entity entity2 = damageSource.getAttacker();
        if (entity2 != null) {
            if (entity2 instanceof LivingEntity) {
                this.setAttacker((LivingEntity)entity2);
            }

            if (entity2 instanceof PlayerEntity) {
                this.playerHitTimer = 100;
                this.attackingPlayer = (PlayerEntity)entity2;
            } else if (entity2 instanceof WolfEntity) {
                WolfEntity wolfEntity = (WolfEntity)entity2;
                if (wolfEntity.isTamed()) {
                    this.playerHitTimer = 100;
                    LivingEntity livingEntity = wolfEntity.getOwner();
                    if (livingEntity != null && livingEntity.getType() == EntityType.PLAYER) {
                        this.attackingPlayer = (PlayerEntity)livingEntity;
                    } else {
                        this.attackingPlayer = null;
                    }
                }
            }
        }

        if (bl2) {
            if (bl) {
                this.world.doEntityEvent(this, (byte)29);
            } else if (damageSource instanceof EntityDamageSource && ((EntityDamageSource)damageSource).hasThorns()) {
                this.world.doEntityEvent(this, (byte)33);
            } else {
                byte b;
                if (damageSource == DamageSource.DROWN) {
                    b = 36;
                } else if (damageSource.isFire()) {
                    b = 37;
                } else if (damageSource == DamageSource.SWEET_BERRY_BUSH) {
                    b = 44;
                } else {
                    b = 2;
                }

                this.world.doEntityEvent(this, b);
            }

            if (damageSource != DamageSource.DROWN && (!bl || f > 0.0F)) {
                this.markDamaged();
            }

            if (entity2 != null) {
                double i = entity2.x - this.x;

                double j;
                for (j = entity2.z - this.z; i * i + j * j < 1.0E-4; j = (Math.random() - Math.random()) * 0.01) {
                    i = (Math.random() - Math.random()) * 0.01;
                }

                this.damagedSwingDir = (float)(MathHelper.fastAtan2(j, i) * 180.0F / (float)Math.PI - this.yaw);
                this.applyKnockback(entity2, 0.4F, i, j);
            } else {
                this.damagedSwingDir = (int)(Math.random() * 2.0) * 180;
            }
        }

        if (this.getHealth() <= 0.0F) {
            if (!this.applyUndyingEffect(damageSource)) {
                SoundEvent soundEvent = this.getDeathSound();
                if (bl2 && soundEvent != null) {
                    this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
                }

                this.die(damageSource);
            }
        } else if (bl2) {
            this.playHurtSound(damageSource);
        }

        boolean bl3 = !bl || f > 0.0F;
        if (bl3) {
            this.lastDamageSource = damageSource;
            this.lastDamagedTime = this.world.getTime();
        }

        if (this instanceof ServerPlayerEntity) {
            CriterionTriggers.ENTITY_HURT_PLAYER.run((ServerPlayerEntity)this, damageSource, g, f, bl);
            if (h > 0.0F && h < 3.4028235E37F) {
                ((ServerPlayerEntity)this).incrementStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(h * 10.0F));
            }
        }

        if (entity2 instanceof ServerPlayerEntity) {
            CriterionTriggers.PLAYER_HURT_ENTITY.run((ServerPlayerEntity)entity2, this, damageSource, g, f, bl);
        }

        return bl3;
    }

    protected void blockWithShield(LivingEntity livingEntity) {
        livingEntity.m_41889401(this);
    }

    protected void m_41889401(LivingEntity livingEntity) {
        livingEntity.applyKnockback(this, 0.5F, livingEntity.x - this.x, livingEntity.z - this.z);
    }

    private boolean applyUndyingEffect(DamageSource damageSource) {
        if (damageSource.isOutOfWorld()) {
            return false;
        }

        ItemStack itemStack = null;

        for (InteractionHand interactionHand : InteractionHand.values()) {
            ItemStack itemStack2 = this.getItemInHand(interactionHand);
            if (itemStack2.getItem() == Items.TOTEM_OF_UNDYING) {
                itemStack = itemStack2.copy();
                itemStack2.decrease(1);
                break;
            }
        }

        if (itemStack != null) {
            if (this instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)this;
                serverPlayerEntity.incrementStat(Stats.USED.get(Items.TOTEM_OF_UNDYING));
                CriterionTriggers.USED_TOTEM.run(serverPlayerEntity, itemStack);
            }

            this.setHealth(1.0F);
            this.clearStatusEffects();
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
            this.world.doEntityEvent(this, (byte)35);
        }

        return itemStack != null;
    }

    @Nullable
    public DamageSource getLastDamageSource() {
        if (this.world.getTime() - this.lastDamagedTime > 40L) {
            this.lastDamageSource = null;
        }

        return this.lastDamageSource;
    }

    protected void playHurtSound(DamageSource damageSource) {
        SoundEvent soundEvent = this.getHurtSound(damageSource);
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    private boolean bypassesShield(DamageSource damageSource) {
        Entity entity = damageSource.getSource();
        boolean bl = false;
        if (entity instanceof AbstractArrowEntity) {
            AbstractArrowEntity abstractArrowEntity = (AbstractArrowEntity)entity;
            if (abstractArrowEntity.m_27494754() > 0) {
                bl = true;
            }
        }

        if (!damageSource.bypassesArmor() && this.isBlockingWithShield() && !bl) {
            Vec3d vec3d = damageSource.getPos();
            if (vec3d != null) {
                Vec3d vec3d2 = this.getRotationVec(1.0F);
                Vec3d vec3d3 = vec3d.subtractFrom(new Vec3d(this.x, this.y, this.z)).normalize();
                vec3d3 = new Vec3d(vec3d3.x, 0.0, vec3d3.z);
                if (vec3d3.dot(vec3d2) < 0.0) {
                    return true;
                }
            }
        }

        return false;
    }

    public void die(DamageSource damageSource) {
        if (!this.dead) {
            Entity entity = damageSource.getAttacker();
            LivingEntity livingEntity = this.getLastAttacker();
            if (this.score >= 0 && livingEntity != null) {
                livingEntity.takeKillScore(this, this.score, damageSource);
            }

            if (entity != null) {
                entity.onKill(this);
            }

            if (this.isSleeping()) {
                this.stopSleeping();
            }

            this.dead = true;
            this.getDamageTracker().resetStatus();
            if (!this.world.isClient) {
                this.m_72373583(damageSource);
                boolean bl = false;
                if (livingEntity instanceof WitherEntity) {
                    if (this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
                        BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
                        BlockState blockState = Blocks.WITHER_ROSE.defaultState();
                        if (this.world.getBlockState(blockPos).isAir() && blockState.canSurvive(this.world, blockPos)) {
                            this.world.setBlockState(blockPos, blockState, 3);
                            bl = true;
                        }
                    }

                    if (!bl) {
                        ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Items.WITHER_ROSE));
                        this.world.addEntity(itemEntity);
                    }
                }
            }

            this.world.doEntityEvent(this, (byte)3);
            this.m_59065105(C_76709098.DYING);
        }
    }

    @Environment(EnvType.CLIENT)
    private void onBrokenItem(ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            if (!this.isSilent()) {
                this.world
                    .playSound(
                        this.x,
                        this.y,
                        this.z,
                        SoundEvents.ENTITY_ITEM_BREAK,
                        this.getSoundCategory(),
                        0.8F,
                        0.8F + this.world.random.nextFloat() * 0.4F,
                        false
                    );
            }

            this.m_01059177(itemStack, 5);
        }
    }

    protected void m_72373583(DamageSource damageSource) {
        Entity entity = damageSource.getAttacker();
        int i;
        if (entity instanceof PlayerEntity) {
            i = EnchantmentHelper.getLootingLevel((LivingEntity)entity);
        } else {
            i = 0;
        }

        boolean bl = this.playerHitTimer > 0;
        if (this.isGrownUp() && this.world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT)) {
            this.m_59025459(damageSource, bl);
            this.dropEquipment(damageSource, i, bl);
        }

        this.m_36977034();
    }

    protected void m_36977034() {
    }

    protected void dropEquipment(DamageSource damageSource, int i, boolean bl) {
    }

    public Identifier m_74652536() {
        return this.getType().m_97928943();
    }

    protected void m_59025459(DamageSource damageSource, boolean bl) {
        Identifier identifier = this.m_74652536();
        LootTable lootTable = this.world.getServer().getLootTables().get(identifier);
        LootContext.Builder builder = this.m_92133372(bl, damageSource);
        lootTable.m_97532956(builder.build(C_70034155.f_42410675), this::dropItem);
    }

    protected LootContext.Builder m_92133372(boolean bl, DamageSource damageSource) {
        LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world)
            .setRandom(this.random)
            .setParameter(LootContextParameters.THIS_ENTITY, this)
            .setParameter(LootContextParameters.POSITION, new BlockPos(this))
            .setParameter(LootContextParameters.DAMAGE_SOURCE, damageSource)
            .setOptionalParameter(LootContextParameters.KILLER_ENTITY, damageSource.getAttacker())
            .setOptionalParameter(LootContextParameters.DIRECT_KILLER_ENTITY, damageSource.getSource());
        if (bl && this.attackingPlayer != null) {
            builder = builder.setParameter(LootContextParameters.LAST_DAMAGE_PLAYER, this.attackingPlayer).setLuck(this.attackingPlayer.getLuck());
        }

        return builder;
    }

    public void applyKnockback(Entity entity, float f, double d, double e) {
        if (!(this.random.nextDouble() < this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).get())) {
            this.velocityDirty = true;
            Vec3d vec3d = this.m_94091929();
            Vec3d vec3d2 = new Vec3d(d, 0.0, e).normalize().scale(f);
            this.m_32166403(vec3d.x / 2.0 - vec3d2.x, this.onGround ? Math.min(0.4, vec3d.y / 2.0 + f) : vec3d.y, vec3d.z / 2.0 - vec3d2.z);
        }
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_GENERIC_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_GENERIC_DEATH;
    }

    protected SoundEvent getFallSound(int i) {
        return i > 4 ? SoundEvents.ENTITY_GENERIC_BIG_FALL : SoundEvents.ENTITY_GENERIC_SMALL_FALL;
    }

    protected SoundEvent m_47105887(ItemStack itemStack) {
        return SoundEvents.ENTITY_GENERIC_DRINK;
    }

    public SoundEvent m_45465396(ItemStack itemStack) {
        return SoundEvents.ENTITY_GENERIC_EAT;
    }

    public boolean isClimbing() {
        if (this.isSpectator()) {
            return false;
        }

        BlockState blockState = this.m_83221421();
        Block block = blockState.getBlock();
        return block != Blocks.LADDER && block != Blocks.VINE && block != Blocks.SCAFFOLDING
            ? block instanceof TrapdoorBlock && this.canClimbTrapdoor(new BlockPos(this), blockState)
            : true;
    }

    public BlockState m_83221421() {
        return this.world.getBlockState(new BlockPos(this));
    }

    private boolean canClimbTrapdoor(BlockPos blockPos, BlockState blockState) {
        if (blockState.get(TrapdoorBlock.OPEN)) {
            BlockState blockState2 = this.world.getBlockState(blockPos.down());
            if (blockState2.getBlock() == Blocks.LADDER && blockState2.get(LadderBlock.FACING) == blockState.get(TrapdoorBlock.FACING)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isAlive() {
        return !this.removed && this.getHealth() > 0.0F;
    }

    @Override
    public void takeFallDamage(float f, float g) {
        super.takeFallDamage(f, g);
        StatusEffectInstance statusEffectInstance = this.getEffectInstance(StatusEffects.JUMP_BOOST);
        float h = statusEffectInstance == null ? 0.0F : statusEffectInstance.getAmplifier() + 1;
        int i = MathHelper.ceil((f - 3.0F - h) * g);
        if (i > 0) {
            this.playSound(this.getFallSound(i), 1.0F, 1.0F);
            this.takeDamage(DamageSource.FALL, i);
            int j = MathHelper.floor(this.x);
            int k = MathHelper.floor(this.y - 0.2F);
            int l = MathHelper.floor(this.z);
            BlockState blockState = this.world.getBlockState(new BlockPos(j, k, l));
            if (!blockState.isAir()) {
                BlockSounds blockSounds = blockState.m_40112543();
                this.playSound(blockSounds.getFalling(), blockSounds.getVolume() * 0.5F, blockSounds.getPitch() * 0.75F);
            }
        }
    }

    public int getArmorProtection() {
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.ARMOR);
        return MathHelper.floor(entityAttributeInstance.get());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.damagedTime = 10;
        this.damagedTimer = this.damagedTime;
        this.damagedSwingDir = 0.0F;
    }

    protected void damageArmor(float f) {
    }

    protected void damageShield(float f) {
    }

    protected float getDamageAfterArmor(DamageSource damageSource, float f) {
        if (!damageSource.bypassesArmor()) {
            this.damageArmor(f);
            f = DamageHelper.getDamageAfterArmor(f, this.getArmorProtection(), (float)this.getAttribute(EntityAttributes.ARMOR_TOUGHNESS).get());
        }

        return f;
    }

    protected float getDamageAfterEffectsAndEnchantments(DamageSource damageSource, float f) {
        if (damageSource.isUnblockable()) {
            return f;
        }

        if (this.hasStatusEffect(StatusEffects.RESISTANCE) && damageSource != DamageSource.OUT_OF_WORLD) {
            int i = (this.getEffectInstance(StatusEffects.RESISTANCE).getAmplifier() + 1) * 5;
            int j = 25 - i;
            float g = f * j;
            float h = f;
            f = Math.max(g / 25.0F, 0.0F);
            float k = h - f;
            if (k > 0.0F && k < 3.4028235E37F) {
                if (this instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)this).incrementStat(Stats.DAMAGE_RESISTED, Math.round(k * 10.0F));
                } else if (damageSource.getAttacker() instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)damageSource.getAttacker()).incrementStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(k * 10.0F));
                }
            }
        }

        if (f <= 0.0F) {
            return 0.0F;
        }

        int l = EnchantmentHelper.modifyProtection(this.getArmor(), damageSource);
        if (l > 0) {
            f = DamageHelper.getDamageAfterEnchantments(f, l);
        }

        return f;
    }

    protected void applyDamage(DamageSource damageSource, float f) {
        if (!this.isInvulnerable(damageSource)) {
            f = this.getDamageAfterArmor(damageSource, f);
            f = this.getDamageAfterEffectsAndEnchantments(damageSource, f);
            float g = f;
            f = Math.max(f - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (g - f));
            float h = g - f;
            if (h > 0.0F && h < 3.4028235E37F && damageSource.getAttacker() instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)damageSource.getAttacker()).incrementStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(h * 10.0F));
            }

            if (f != 0.0F) {
                float i = this.getHealth();
                this.setHealth(i - f);
                this.getDamageTracker().recordDamage(damageSource, i, f);
                this.setAbsorption(this.getAbsorption() - f);
            }
        }
    }

    public DamageTracker getDamageTracker() {
        return this.damageTracker;
    }

    @Nullable
    public LivingEntity getLastAttacker() {
        if (this.damageTracker.getInitialAttacker() != null) {
            return this.damageTracker.getInitialAttacker();
        } else if (this.attackingPlayer != null) {
            return this.attackingPlayer;
        } else {
            return this.attacker != null ? this.attacker : null;
        }
    }

    public final float getMaxHealth() {
        return (float)this.getAttribute(EntityAttributes.MAX_HEALTH).get();
    }

    public final int getStuckArrows() {
        return this.syncedData.get(STUCK_ARROWS);
    }

    public final void setStuckArrows(int i) {
        this.syncedData.set(STUCK_ARROWS, i);
    }

    private int getArmSwingDuration() {
        if (StatusEffectUtils.hasHaste(this)) {
            return 6 - (1 + StatusEffectUtils.getHasteAmplifier(this));
        } else {
            return this.hasStatusEffect(StatusEffects.MINING_FATIGUE) ? 6 + (1 + this.getEffectInstance(StatusEffects.MINING_FATIGUE).getAmplifier()) * 2 : 6;
        }
    }

    public void swingArm(InteractionHand interactionHand) {
        if (!this.armSwinging || this.armSwingingTicks >= this.getArmSwingDuration() / 2 || this.armSwingingTicks < 0) {
            this.armSwingingTicks = -1;
            this.armSwinging = true;
            this.swingingArm = interactionHand;
            if (this.world instanceof ServerWorld) {
                ((ServerWorld)this.world)
                    .getChunkSource()
                    .m_94809627(this, new EntityAnimationS2CPacket(this, interactionHand == InteractionHand.MAIN_HAND ? 0 : 3));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        switch (b) {
            case 2:
            case 33:
            case 36:
            case 37:
            case 44:
                boolean bl = b == 33;
                boolean bl2 = b == 36;
                boolean bl3 = b == 37;
                boolean bl4 = b == 44;
                this.walkAnimationSpeed = 1.5F;
                this.invulnerableTimer = 20;
                this.damagedTime = 10;
                this.damagedTimer = this.damagedTime;
                this.damagedSwingDir = 0.0F;
                if (bl) {
                    this.playSound(SoundEvents.ENCHANT_THORNS_HIT, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                }

                DamageSource damageSource;
                if (bl3) {
                    damageSource = DamageSource.ON_FIRE;
                } else if (bl2) {
                    damageSource = DamageSource.DROWN;
                } else if (bl4) {
                    damageSource = DamageSource.SWEET_BERRY_BUSH;
                } else {
                    damageSource = DamageSource.GENERIC;
                }

                SoundEvent soundEvent = this.getHurtSound(damageSource);
                if (soundEvent != null) {
                    this.playSound(soundEvent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                }

                this.takeDamage(DamageSource.GENERIC, 0.0F);
                break;
            case 3:
                SoundEvent soundEvent2 = this.getDeathSound();
                if (soundEvent2 != null) {
                    this.playSound(soundEvent2, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                }

                this.setHealth(0.0F);
                this.die(DamageSource.GENERIC);
                break;
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
            case 31:
            case 32:
            case 34:
            case 35:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 45:
            default:
                super.doEvent(b);
                break;
            case 29:
                this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0F, 0.8F + this.world.random.nextFloat() * 0.4F);
                break;
            case 30:
                this.playSound(SoundEvents.ITEM_SHIELD_BREAK, 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);
                break;
            case 46:
                int i = 128;

                for (int j = 0; j < 128; j++) {
                    double d = j / 127.0;
                    float f = (this.random.nextFloat() - 0.5F) * 0.2F;
                    float g = (this.random.nextFloat() - 0.5F) * 0.2F;
                    float h = (this.random.nextFloat() - 0.5F) * 0.2F;
                    double e = MathHelper.m_23874002(d, this.lastX, this.x) + (this.random.nextDouble() - 0.5) * this.m_64705399() * 2.0;
                    double k = MathHelper.m_23874002(d, this.lastY, this.y) + this.random.nextDouble() * this.m_94915055();
                    double l = MathHelper.m_23874002(d, this.lastZ, this.z) + (this.random.nextDouble() - 0.5) * this.m_64705399() * 2.0;
                    this.world.addParticle(ParticleTypes.PORTAL, e, k, l, f, g, h);
                }
                break;
            case 47:
                this.onBrokenItem(this.getEquipment(EquipmentSlot.MAIN_HAND));
                break;
            case 48:
                this.onBrokenItem(this.getEquipment(EquipmentSlot.OFF_HAND));
                break;
            case 49:
                this.onBrokenItem(this.getEquipment(EquipmentSlot.HEAD));
                break;
            case 50:
                this.onBrokenItem(this.getEquipment(EquipmentSlot.CHEST));
                break;
            case 51:
                this.onBrokenItem(this.getEquipment(EquipmentSlot.LEGS));
                break;
            case 52:
                this.onBrokenItem(this.getEquipment(EquipmentSlot.FEET));
        }
    }

    @Override
    protected void voidTick() {
        this.takeDamage(DamageSource.OUT_OF_WORLD, 4.0F);
    }

    protected void updateArmSwing() {
        int i = this.getArmSwingDuration();
        if (this.armSwinging) {
            this.armSwingingTicks++;
            if (this.armSwingingTicks >= i) {
                this.armSwingingTicks = 0;
                this.armSwinging = false;
            }
        } else {
            this.armSwingingTicks = 0;
        }

        this.attackAnimationProgress = (float)this.armSwingingTicks / i;
    }

    public EntityAttributeInstance getAttribute(EntityAttribute entityAttribute) {
        return this.getAttributes().get(entityAttribute);
    }

    public AbstractEntityAttributeContainer getAttributes() {
        if (this.attributes == null) {
            this.attributes = new EntityAttributeContainer();
        }

        return this.attributes;
    }

    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public ItemStack getItemInMainHand() {
        return this.getEquipment(EquipmentSlot.MAIN_HAND);
    }

    public ItemStack getItemInOffHand() {
        return this.getEquipment(EquipmentSlot.OFF_HAND);
    }

    public ItemStack getItemInHand(InteractionHand interactionHand) {
        if (interactionHand == InteractionHand.MAIN_HAND) {
            return this.getEquipment(EquipmentSlot.MAIN_HAND);
        } else if (interactionHand == InteractionHand.OFF_HAND) {
            return this.getEquipment(EquipmentSlot.OFF_HAND);
        } else {
            throw new IllegalArgumentException("Invalid hand " + interactionHand);
        }
    }

    public void setItemInHand(InteractionHand interactionHand, ItemStack itemStack) {
        if (interactionHand == InteractionHand.MAIN_HAND) {
            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
        } else {
            if (interactionHand != InteractionHand.OFF_HAND) {
                throw new IllegalArgumentException("Invalid hand " + interactionHand);
            }

            this.setEquipment(EquipmentSlot.OFF_HAND, itemStack);
        }
    }

    public boolean isEquipmentSlotFilled(EquipmentSlot equipmentSlot) {
        return !this.getEquipment(equipmentSlot).isEmpty();
    }

    @Override
    public abstract Iterable<ItemStack> getArmor();

    public abstract ItemStack getEquipment(EquipmentSlot equipmentSlot);

    @Override
    public abstract void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack);

    public float m_13261009() {
        Iterable<ItemStack> iterable = this.getArmor();
        int i = 0;
        int j = 0;

        for (ItemStack itemStack : iterable) {
            if (!itemStack.isEmpty()) {
                j++;
            }

            i++;
        }

        return i > 0 ? (float)j / i : 0.0F;
    }

    @Override
    public void setSprinting(boolean bl) {
        super.setSprinting(bl);
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (entityAttributeInstance.getModifier(SPRINTING_SPEED_MODIFIER_ID) != null) {
            entityAttributeInstance.removeModifier(SPRINTING_SPEED_MODIFIER);
        }

        if (bl) {
            entityAttributeInstance.addModifier(SPRINTING_SPEED_MODIFIER);
        }
    }

    protected float getSoundVolume() {
        return 1.0F;
    }

    protected float getSoundPitch() {
        return this.isBaby()
            ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
            : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    protected boolean isDead() {
        return this.getHealth() <= 0.0F;
    }

    @Override
    public void push(Entity entity) {
        if (!this.isSleeping()) {
            super.push(entity);
        }
    }

    public void dismountRider(Entity entity) {
        if (!(entity instanceof BoatEntity) && !(entity instanceof HorseBaseEntity)) {
            double l = entity.x;
            double m = entity.getShape().minY + entity.m_94915055();
            double n = entity.z;
            Direction direction = entity.getMovementDirection();
            if (direction != null) {
                Direction direction2 = direction.clockwiseY();
                int[][] is = new int[][]{{0, 1}, {0, -1}, {-1, 1}, {-1, -1}, {1, 1}, {1, -1}, {-1, 0}, {1, 0}, {0, 1}};
                double o = Math.floor(this.x) + 0.5;
                double p = Math.floor(this.z) + 0.5;
                double q = this.getShape().maxX - this.getShape().minX;
                double r = this.getShape().maxZ - this.getShape().minZ;
                Box box = new Box(
                    o - q / 2.0, entity.getShape().minY, p - r / 2.0, o + q / 2.0, Math.floor(entity.getShape().minY) + this.m_94915055(), p + r / 2.0
                );

                for (int[] js : is) {
                    double s = direction.getOffsetX() * js[0] + direction2.getOffsetX() * js[1];
                    double t = direction.getOffsetZ() * js[0] + direction2.getOffsetZ() * js[1];
                    double u = o + s;
                    double v = p + t;
                    Box box2 = box.moved(s, 0.0, t);
                    if (this.world.hasNoCollisions(this, box2)) {
                        BlockPos blockPos = new BlockPos(u, this.y, v);
                        if (this.world.getBlockState(blockPos).isFullBlock(this.world, blockPos, this)) {
                            this.teleport(u, this.y + 1.0, v);
                            return;
                        }

                        BlockPos blockPos2 = new BlockPos(u, this.y - 1.0, v);
                        if (this.world.getBlockState(blockPos2).isFullBlock(this.world, blockPos2, this)
                            || this.world.getFluidState(blockPos2).is(FluidTags.WATER)) {
                            l = u;
                            m = this.y + 1.0;
                            n = v;
                        }
                    } else {
                        BlockPos blockPos3 = new BlockPos(u, this.y + 1.0, v);
                        if (this.world.hasNoCollisions(this, box2.moved(0.0, 1.0, 0.0))
                            && this.world.getBlockState(blockPos3).isFullBlock(this.world, blockPos3, this)) {
                            l = u;
                            m = this.y + 2.0;
                            n = v;
                        }
                    }
                }
            }

            this.teleport(l, m, n);
        } else {
            double d = this.m_64705399() / 2.0F + entity.m_64705399() / 2.0F + 0.4;
            float f;
            if (entity instanceof BoatEntity) {
                f = 0.0F;
            } else {
                f = (float) (Math.PI / 2) * (this.getMainArm() == Arm.RIGHT ? -1 : 1);
            }

            float h = -MathHelper.sin(-this.yaw * (float) (Math.PI / 180.0) - (float) Math.PI + f);
            float i = -MathHelper.cos(-this.yaw * (float) (Math.PI / 180.0) - (float) Math.PI + f);
            double e = Math.abs(h) > Math.abs(i) ? d / Math.abs(h) : d / Math.abs(i);
            double j = this.x + h * e;
            double k = this.z + i * e;
            this.setPosition(j, entity.y + entity.m_94915055() + 0.001, k);
            if (!this.world.hasNoCollisions(this, this.getShape().union(entity.getShape()))) {
                this.setPosition(j, entity.y + entity.m_94915055() + 1.001, k);
                if (!this.world.hasNoCollisions(this, this.getShape().union(entity.getShape()))) {
                    this.setPosition(entity.x, entity.y + this.m_94915055() + 0.001, entity.z);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldShowNameTag() {
        return this.isCustomNameVisible();
    }

    protected float getJumpStrength() {
        return 0.42F;
    }

    protected void jump() {
        float f;
        if (this.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
            f = this.getJumpStrength() + 0.1F * (this.getEffectInstance(StatusEffects.JUMP_BOOST).getAmplifier() + 1);
        } else {
            f = this.getJumpStrength();
        }

        Vec3d vec3d = this.m_94091929();
        this.m_32166403(vec3d.x, f, vec3d.z);
        if (this.isSprinting()) {
            float h = this.yaw * (float) (Math.PI / 180.0);
            this.m_28162558(this.m_94091929().add(-MathHelper.sin(h) * 0.2F, 0.0, MathHelper.cos(h) * 0.2F));
        }

        this.velocityDirty = true;
    }

    @Environment(EnvType.CLIENT)
    protected void knockDownwards() {
        this.m_28162558(this.m_94091929().add(0.0, -0.04F, 0.0));
    }

    protected void m_74407200(Tag<Fluid> tag) {
        this.m_28162558(this.m_94091929().add(0.0, 0.04F, 0.0));
    }

    protected float getBaseMovementSpeedMultiplier() {
        return 0.8F;
    }

    public void moveRelative(Vec3d vec3d) {
        if (this.isLocallyControlled() || this.isLogicalSideForUpdatingMovement()) {
            double d = 0.08;
            boolean bl = this.m_94091929().y <= 0.0;
            if (bl && this.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
                d = 0.01;
                this.fallDistance = 0.0F;
            }

            if (!this.isInWater() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                if (!this.isInLava() || this instanceof PlayerEntity && ((PlayerEntity)this).abilities.flying) {
                    if (this.isFallFlying()) {
                        Vec3d vec3d6 = this.m_94091929();
                        if (vec3d6.y > -0.5) {
                            this.fallDistance = 1.0F;
                        }

                        Vec3d vec3d7 = this.getLookVector();
                        float l = this.pitch * (float) (Math.PI / 180.0);
                        double m = Math.sqrt(vec3d7.x * vec3d7.x + vec3d7.z * vec3d7.z);
                        double n = Math.sqrt(m_23572928(vec3d6));
                        double o = vec3d7.length();
                        float p = MathHelper.cos(l);
                        p = (float)(p * (p * Math.min(1.0, o / 0.4)));
                        vec3d6 = this.m_94091929().add(0.0, d * (-1.0 + p * 0.75), 0.0);
                        if (vec3d6.y < 0.0 && m > 0.0) {
                            double q = vec3d6.y * -0.1 * p;
                            vec3d6 = vec3d6.add(vec3d7.x * q / m, q, vec3d7.z * q / m);
                        }

                        if (l < 0.0F && m > 0.0) {
                            double r = n * -MathHelper.sin(l) * 0.04;
                            vec3d6 = vec3d6.add(-vec3d7.x * r / m, r * 3.2, -vec3d7.z * r / m);
                        }

                        if (m > 0.0) {
                            vec3d6 = vec3d6.add((vec3d7.x / m * n - vec3d6.x) * 0.1, 0.0, (vec3d7.z / m * n - vec3d6.z) * 0.1);
                        }

                        this.m_28162558(vec3d6.m_17023014(0.99F, 0.98F, 0.99F));
                        this.move(MoverType.SELF, this.m_94091929());
                        if (this.collidingHorizontally && !this.world.isClient) {
                            double s = Math.sqrt(m_23572928(this.m_94091929()));
                            double t = n - s;
                            float u = (float)(t * 10.0 - 3.0);
                            if (u > 0.0F) {
                                this.playSound(this.getFallSound((int)u), 1.0F, 1.0F);
                                this.takeDamage(DamageSource.FLY_INTO_WALL, u);
                            }
                        }

                        if (this.onGround && !this.world.isClient) {
                            this.setFlag(7, false);
                        }
                    } else {
                        BlockPos blockPos = new BlockPos(this.x, this.getShape().minY - 1.0, this.z);
                        float v = this.world.getBlockState(blockPos).getBlock().getSlipperiness();
                        float w = this.onGround ? v * 0.91F : 0.91F;
                        this.updateVelocity(this.m_70235197(v), vec3d);
                        this.m_28162558(this.m_19439509(this.m_94091929()));
                        this.move(MoverType.SELF, this.m_94091929());
                        Vec3d vec3d8 = this.m_94091929();
                        if ((this.collidingHorizontally || this.jumping) && this.isClimbing()) {
                            vec3d8 = new Vec3d(vec3d8.x, 0.2, vec3d8.z);
                        }

                        double x = vec3d8.y;
                        if (this.hasStatusEffect(StatusEffects.LEVITATION)) {
                            x += (0.05 * (this.getEffectInstance(StatusEffects.LEVITATION).getAmplifier() + 1) - vec3d8.y) * 0.2;
                            this.fallDistance = 0.0F;
                        } else if (this.world.isClient && !this.world.isChunkLoaded(blockPos)) {
                            if (this.y > 0.0) {
                                x = -0.1;
                            } else {
                                x = 0.0;
                            }
                        } else if (!this.isNoGravity()) {
                            x -= d;
                        }

                        this.m_32166403(vec3d8.x * w, x * 0.98F, vec3d8.z * w);
                    }
                } else {
                    double k = this.y;
                    this.updateVelocity(0.02F, vec3d);
                    this.move(MoverType.SELF, this.m_94091929());
                    this.m_28162558(this.m_94091929().scale(0.5));
                    if (!this.isNoGravity()) {
                        this.m_28162558(this.m_94091929().add(0.0, -d / 4.0, 0.0));
                    }

                    Vec3d vec3d5 = this.m_94091929();
                    if (this.collidingHorizontally && this.canMove(vec3d5.x, vec3d5.y + 0.6F - this.y + k, vec3d5.z)) {
                        this.m_32166403(vec3d5.x, 0.3F, vec3d5.z);
                    }
                }
            } else {
                double e = this.y;
                float f = this.isSprinting() ? 0.9F : this.getBaseMovementSpeedMultiplier();
                float g = 0.02F;
                float h = EnchantmentHelper.getDepthStriderLevel(this);
                if (h > 3.0F) {
                    h = 3.0F;
                }

                if (!this.onGround) {
                    h *= 0.5F;
                }

                if (h > 0.0F) {
                    f += (0.54600006F - f) * h / 3.0F;
                    g += (this.getSpeed() - g) * h / 3.0F;
                }

                if (this.hasStatusEffect(StatusEffects.DOLPHINS_GRACE)) {
                    f = 0.96F;
                }

                this.updateVelocity(g, vec3d);
                this.move(MoverType.SELF, this.m_94091929());
                Vec3d vec3d2 = this.m_94091929();
                if (this.collidingHorizontally && this.isClimbing()) {
                    vec3d2 = new Vec3d(vec3d2.x, 0.2, vec3d2.z);
                }

                this.m_28162558(vec3d2.m_17023014(f, 0.8F, f));
                if (!this.isNoGravity() && !this.isSprinting()) {
                    Vec3d vec3d3 = this.m_94091929();
                    double i;
                    if (bl && Math.abs(vec3d3.y - 0.005) >= 0.003 && Math.abs(vec3d3.y - d / 16.0) < 0.003) {
                        i = -0.003;
                    } else {
                        i = vec3d3.y - d / 16.0;
                    }

                    this.m_32166403(vec3d3.x, i, vec3d3.z);
                }

                Vec3d vec3d4 = this.m_94091929();
                if (this.collidingHorizontally && this.canMove(vec3d4.x, vec3d4.y + 0.6F - this.y + e, vec3d4.z)) {
                    this.m_32166403(vec3d4.x, 0.3F, vec3d4.z);
                }
            }
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double y = this.x - this.lastX;
        double z = this.z - this.lastZ;
        double ab = this instanceof FlyingAnimal ? this.y - this.lastY : 0.0;
        float bb = MathHelper.sqrt(y * y + ab * ab + z * z) * 4.0F;
        if (bb > 1.0F) {
            bb = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (bb - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    private Vec3d m_19439509(Vec3d vec3d) {
        if (this.isClimbing()) {
            this.fallDistance = 0.0F;
            float f = 0.15F;
            double d = MathHelper.clamp(vec3d.x, -0.15F, 0.15F);
            double e = MathHelper.clamp(vec3d.z, -0.15F, 0.15F);
            double g = Math.max(vec3d.y, -0.15F);
            if (g < 0.0 && this.m_83221421().getBlock() != Blocks.SCAFFOLDING && this.isSneaking() && this instanceof PlayerEntity) {
                g = 0.0;
            }

            vec3d = new Vec3d(d, g, e);
        }

        return vec3d;
    }

    private float m_70235197(float f) {
        return this.onGround ? this.getSpeed() * (0.21600002F / (f * f * f)) : this.flyingSpeed;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float f) {
        this.speed = f;
    }

    public boolean tryDamage(Entity entity) {
        this.setLastAttackedMob(entity);
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.tickUsingItem();
        this.m_92607480();
        if (!this.world.isClient) {
            int i = this.getStuckArrows();
            if (i > 0) {
                if (this.arrowDespawnTimer <= 0) {
                    this.arrowDespawnTimer = 20 * (30 - i);
                }

                this.arrowDespawnTimer--;
                if (this.arrowDespawnTimer <= 0) {
                    this.setStuckArrows(i - 1);
                }
            }

            for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                ItemStack itemStack;
                switch (equipmentSlot.getType()) {
                    case HAND:
                        itemStack = this.itemsInHands.get(equipmentSlot.getId());
                        break;
                    case ARMOR:
                        itemStack = this.armor.get(equipmentSlot.getId());
                        break;
                    default:
                        continue;
                }

                ItemStack itemStack4 = this.getEquipment(equipmentSlot);
                if (!ItemStack.matches(itemStack4, itemStack)) {
                    ((ServerWorld)this.world).getChunkSource().m_94809627(this, new EntityEquipmentS2CPacket(this.getNetworkId(), equipmentSlot, itemStack4));
                    if (!itemStack.isEmpty()) {
                        this.getAttributes().removeModifiers(itemStack.getAttributeModifiers(equipmentSlot));
                    }

                    if (!itemStack4.isEmpty()) {
                        this.getAttributes().addModifiers(itemStack4.getAttributeModifiers(equipmentSlot));
                    }

                    switch (equipmentSlot.getType()) {
                        case HAND:
                            this.itemsInHands.set(equipmentSlot.getId(), itemStack4.isEmpty() ? ItemStack.EMPTY : itemStack4.copy());
                            break;
                        case ARMOR:
                            this.armor.set(equipmentSlot.getId(), itemStack4.isEmpty() ? ItemStack.EMPTY : itemStack4.copy());
                    }
                }
            }

            if (this.ticks % 20 == 0) {
                this.getDamageTracker().resetStatus();
            }

            if (!this.isGlowing) {
                boolean bl = this.hasStatusEffect(StatusEffects.GLOWING);
                if (this.getFlag(6) != bl) {
                    this.setFlag(6, bl);
                }
            }

            if (this.isSleeping() && !this.m_42736631()) {
                this.stopSleeping();
            }
        }

        this.mobTick();
        double d = this.x - this.lastX;
        double e = this.z - this.lastZ;
        float f = (float)(d * d + e * e);
        float g = this.bodyYaw;
        float h = 0.0F;
        this.lastWalkProgress = this.walkProgress;
        float j = 0.0F;
        if (f > 0.0025000002F) {
            j = 1.0F;
            h = (float)Math.sqrt(f) * 3.0F;
            float k = (float)MathHelper.fastAtan2(e, d) * (180.0F / (float)Math.PI) - 90.0F;
            float l = MathHelper.abs(MathHelper.wrapDegrees(this.yaw) - k);
            if (95.0F < l && l < 265.0F) {
                g = k - 180.0F;
            } else {
                g = k;
            }
        }

        if (this.attackAnimationProgress > 0.0F) {
            g = this.yaw;
        }

        if (!this.onGround) {
            j = 0.0F;
        }

        this.walkProgress = this.walkProgress + (j - this.walkProgress) * 0.3F;
        this.world.m_29372137().push("headTurn");
        h = this.bodyMovement(g, h);
        this.world.m_29372137().pop();
        this.world.m_29372137().push("rangeChecks");

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        while (this.bodyYaw - this.lastBodyYaw < -180.0F) {
            this.lastBodyYaw -= 360.0F;
        }

        while (this.bodyYaw - this.lastBodyYaw >= 180.0F) {
            this.lastBodyYaw += 360.0F;
        }

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.headYaw - this.lastHeadYaw < -180.0F) {
            this.lastHeadYaw -= 360.0F;
        }

        while (this.headYaw - this.lastHeadYaw >= 180.0F) {
            this.lastHeadYaw += 360.0F;
        }

        this.world.m_29372137().pop();
        this.totalWalkDistance += h;
        if (this.isFallFlying()) {
            this.flyingTicks++;
        } else {
            this.flyingTicks = 0;
        }

        if (this.isSleeping()) {
            this.pitch = 0.0F;
        }
    }

    protected float bodyMovement(float f, float g) {
        float h = MathHelper.wrapDegrees(f - this.bodyYaw);
        this.bodyYaw += h * 0.3F;
        float i = MathHelper.wrapDegrees(this.yaw - this.bodyYaw);
        boolean bl = i < -90.0F || i >= 90.0F;
        if (i < -75.0F) {
            i = -75.0F;
        }

        if (i >= 75.0F) {
            i = 75.0F;
        }

        this.bodyYaw = this.yaw - i;
        if (i * i > 2500.0F) {
            this.bodyYaw += i * 0.2F;
        }

        if (bl) {
            g *= -1.0F;
        }

        return g;
    }

    public void mobTick() {
        if (this.jumpingCooldown > 0) {
            this.jumpingCooldown--;
        }

        if (this.lerpSteps > 0 && !this.isLogicalSideForUpdatingMovement()) {
            double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double f = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double g = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + g / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
            this.setRotation(this.yaw, this.pitch);
        } else if (!this.isLocallyControlled()) {
            this.m_28162558(this.m_94091929().scale(0.98));
        }

        if (this.f_50629512 > 0) {
            this.headYaw = (float)(this.headYaw + MathHelper.wrapDegrees(this.f_37357557 - this.headYaw) / this.f_50629512);
            this.f_50629512--;
        }

        Vec3d vec3d = this.m_94091929();
        double h = vec3d.x;
        double i = vec3d.y;
        double j = vec3d.z;
        if (Math.abs(vec3d.x) < 0.003) {
            h = 0.0;
        }

        if (Math.abs(vec3d.y) < 0.003) {
            i = 0.0;
        }

        if (Math.abs(vec3d.z) < 0.003) {
            j = 0.0;
        }

        this.m_32166403(h, i, j);
        this.world.m_29372137().push("ai");
        if (this.isDead()) {
            this.jumping = false;
            this.sidewaysSpeed = 0.0F;
            this.forwardSpeed = 0.0F;
            this.rotationSpeed = 0.0F;
        } else if (this.isLocallyControlled()) {
            this.world.m_29372137().push("newAi");
            this.serverTickAi();
            this.world.m_29372137().pop();
        }

        this.world.m_29372137().pop();
        this.world.m_29372137().push("jump");
        if (this.jumping) {
            if (!(this.f_85121000 > 0.0) || this.onGround && !(this.f_85121000 > 0.4)) {
                if (this.isInLava()) {
                    this.m_74407200(FluidTags.LAVA);
                } else if ((this.onGround || this.f_85121000 > 0.0 && this.f_85121000 <= 0.4) && this.jumpingCooldown == 0) {
                    this.jump();
                    this.jumpingCooldown = 10;
                }
            } else {
                this.m_74407200(FluidTags.WATER);
            }
        } else {
            this.jumpingCooldown = 0;
        }

        this.world.m_29372137().pop();
        this.world.m_29372137().push("travel");
        this.sidewaysSpeed *= 0.98F;
        this.forwardSpeed *= 0.98F;
        this.rotationSpeed *= 0.9F;
        this.flyingTick();
        Box box = this.getShape();
        this.moveRelative(new Vec3d(this.sidewaysSpeed, this.verticalSpeed, this.forwardSpeed));
        this.world.m_29372137().pop();
        this.world.m_29372137().push("push");
        if (this.f_07017709 > 0) {
            this.f_07017709--;
            this.m_55810680(box, this.getShape());
        }

        this.pushAwayCollidingEntities();
        this.world.m_29372137().pop();
    }

    private void flyingTick() {
        boolean bl = this.getFlag(7);
        if (bl && !this.onGround && !this.isRiding()) {
            ItemStack itemStack = this.getEquipment(EquipmentSlot.CHEST);
            if (itemStack.getItem() == Items.ELYTRA && ElytraItem.canFly(itemStack)) {
                bl = true;
                if (!this.world.isClient && (this.flyingTicks + 1) % 20 == 0) {
                    itemStack.takeDamageAndBreak(1, this, livingEntity -> livingEntity.m_74654843(EquipmentSlot.CHEST));
                }
            } else {
                bl = false;
            }
        } else {
            bl = false;
        }

        if (!this.world.isClient) {
            this.setFlag(7, bl);
        }
    }

    protected void serverTickAi() {
    }

    protected void pushAwayCollidingEntities() {
        List<Entity> list = this.world.getEntities(this, this.getShape(), EntityFilter.canBePushedBy(this));
        if (!list.isEmpty()) {
            int i = this.world.getGameRules().getInt(GameRules.MAX_ENTITY_CRAMMING);
            if (i > 0 && list.size() > i - 1 && this.random.nextInt(4) == 0) {
                int j = 0;

                for (int k = 0; k < list.size(); k++) {
                    if (!list.get(k).isRiding()) {
                        j++;
                    }
                }

                if (j > i - 1) {
                    this.takeDamage(DamageSource.CRAMMING, 6.0F);
                }
            }

            for (int l = 0; l < list.size(); l++) {
                Entity entity = list.get(l);
                this.pushAway(entity);
            }
        }
    }

    protected void m_55810680(Box box, Box box2) {
        Box box3 = box.union(box2);
        List<Entity> list = this.world.getEntities(this, box3);
        if (!list.isEmpty()) {
            for (int i = 0; i < list.size(); i++) {
                Entity entity = list.get(i);
                if (entity instanceof LivingEntity) {
                    this.m_33985211((LivingEntity)entity);
                    this.f_07017709 = 0;
                    this.m_28162558(this.m_94091929().scale(-0.2));
                    break;
                }
            }
        } else if (this.collidingHorizontally) {
            this.f_07017709 = 0;
        }

        if (!this.world.isClient && this.f_07017709 <= 0) {
            this.m_93164879(4, false);
        }
    }

    protected void pushAway(Entity entity) {
        entity.push(this);
    }

    protected void m_33985211(LivingEntity livingEntity) {
    }

    public void m_19218047(int i) {
        this.f_07017709 = i;
        if (!this.world.isClient) {
            this.m_93164879(4, true);
        }
    }

    public boolean isDoingSpinAttack() {
        return (this.syncedData.get(SHARED_FLAGS) & 4) != 0;
    }

    @Override
    public void stopRiding() {
        Entity entity = this.getMount();
        super.stopRiding();
        if (entity != null && entity != this.getMount() && !this.world.isClient) {
            this.dismountRider(entity);
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.lastWalkProgress = this.walkProgress;
        this.walkProgress = 0.0F;
        this.fallDistance = 0.0F;
    }

    public void setJumping(boolean bl) {
        this.jumping = bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void updateTrackedHeadRotation(float f, int i) {
        this.f_37357557 = f;
        this.f_50629512 = i;
    }

    public void sendPickup(Entity entity, int i) {
        if (!entity.removed
            && !this.world.isClient
            && (entity instanceof ItemEntity || entity instanceof AbstractArrowEntity || entity instanceof ExperienceOrbEntity)) {
            ((ServerWorld)this.world).getChunkSource().m_94809627(entity, new EntityPickupS2CPacket(entity.getNetworkId(), this.getNetworkId(), i));
        }
    }

    public boolean canSee(Entity entity) {
        Vec3d vec3d = new Vec3d(this.x, this.y + this.getEyeHeight(), this.z);
        Vec3d vec3d2 = new Vec3d(entity.x, entity.y + entity.getEyeHeight(), entity.z);
        return this.world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this)).getType()
            == HitResult.Type.MISS;
    }

    @Override
    public float getYaw(float f) {
        return f == 1.0F ? this.headYaw : MathHelper.m_59757993(f, this.lastHeadYaw, this.headYaw);
    }

    public boolean isLocallyControlled() {
        return !this.world.isClient;
    }

    @Environment(EnvType.CLIENT)
    public float getAttackAnimationProgress(float f) {
        float g = this.attackAnimationProgress - this.lastAttackAnimationProgress;
        if (g < 0.0F) {
            g++;
        }

        return this.lastAttackAnimationProgress + g * f;
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public boolean isPushable() {
        return this.isAlive() && !this.isClimbing();
    }

    @Override
    protected void markDamaged() {
        this.damaged = this.random.nextDouble() >= this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).get();
    }

    @Override
    public float getHeadYaw() {
        return this.headYaw;
    }

    @Override
    public void setHeadYaw(float f) {
        this.headYaw = f;
    }

    @Override
    public void setBodyYaw(float f) {
        this.bodyYaw = f;
    }

    public float getAbsorption() {
        return this.absorption;
    }

    public void setAbsorption(float f) {
        if (f < 0.0F) {
            f = 0.0F;
        }

        this.absorption = f;
    }

    public void endCombat() {
    }

    public void enterCombat() {
    }

    protected void markEffects() {
        this.effectsChanged = true;
    }

    public abstract Arm getMainArm();

    public boolean isUsingItem() {
        return (this.syncedData.get(SHARED_FLAGS) & 1) > 0;
    }

    public InteractionHand getHandInUse() {
        return (this.syncedData.get(SHARED_FLAGS) & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    private void tickUsingItem() {
        if (this.isUsingItem()) {
            if (ItemStack.matchesItemIgnoreDamage(this.getItemInHand(this.getHandInUse()), this.itemInUse)) {
                this.itemInUse.m_32551016(this.world, this, this.getItemInUseDuration());
                if (this.getItemInUseDuration() <= 25 && this.getItemInUseDuration() % 4 == 0) {
                    this.addItemUseParticles(this.itemInUse, 5);
                }

                if (--this.itemInUseDuration == 0 && !this.world.isClient && !this.itemInUse.m_43369743()) {
                    this.consumeItem();
                }
            } else {
                this.clearItemInUse();
            }
        }
    }

    private void m_92607480() {
        this.lastSwimAmount = this.swimAmount;
        if (this.m_00306336()) {
            this.swimAmount = Math.min(1.0F, this.swimAmount + 0.09F);
        } else {
            this.swimAmount = Math.max(0.0F, this.swimAmount - 0.09F);
        }
    }

    protected void m_93164879(int i, boolean bl) {
        int j = this.syncedData.get(SHARED_FLAGS);
        if (bl) {
            j |= i;
        } else {
            j &= ~i;
        }

        this.syncedData.set(SHARED_FLAGS, (byte)j);
    }

    public void setHandInUse(InteractionHand interactionHand) {
        ItemStack itemStack = this.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && !this.isUsingItem()) {
            this.itemInUse = itemStack;
            this.itemInUseDuration = itemStack.getUseDuration();
            if (!this.world.isClient) {
                this.m_93164879(1, true);
                this.m_93164879(2, interactionHand == InteractionHand.OFF_HAND);
            }
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        super.onDataValueChanged(dataAttribute);
        if (f_26082167.equals(dataAttribute)) {
            if (this.world.isClient) {
                this.getSleepingPos().ifPresent(this::m_57357409);
            }
        } else if (SHARED_FLAGS.equals(dataAttribute) && this.world.isClient) {
            if (this.isUsingItem() && this.itemInUse.isEmpty()) {
                this.itemInUse = this.getItemInHand(this.getHandInUse());
                if (!this.itemInUse.isEmpty()) {
                    this.itemInUseDuration = this.itemInUse.getUseDuration();
                }
            } else if (!this.isUsingItem() && !this.itemInUse.isEmpty()) {
                this.itemInUse = ItemStack.EMPTY;
                this.itemInUseDuration = 0;
            }
        }
    }

    @Override
    public void lookAt(AnchorArgument.Anchor anchor, Vec3d vec3d) {
        super.lookAt(anchor, vec3d);
        this.lastHeadYaw = this.headYaw;
        this.bodyYaw = this.headYaw;
        this.lastBodyYaw = this.bodyYaw;
    }

    protected void addItemUseParticles(ItemStack itemStack, int i) {
        if (!itemStack.isEmpty() && this.isUsingItem()) {
            if (itemStack.getUseAction() == UseAction.DRINK) {
                this.playSound(this.m_47105887(itemStack), 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }

            if (itemStack.getUseAction() == UseAction.EAT) {
                this.m_01059177(itemStack, i);
                this.playSound(
                    this.m_45465396(itemStack), 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F
                );
            }
        }
    }

    private void m_01059177(ItemStack itemStack, int i) {
        for (int j = 0; j < i; j++) {
            Vec3d vec3d = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            vec3d = vec3d.rotateX(-this.pitch * (float) (Math.PI / 180.0));
            vec3d = vec3d.rotateY(-this.yaw * (float) (Math.PI / 180.0));
            double d = -this.random.nextFloat() * 0.6 - 0.3;
            Vec3d vec3d2 = new Vec3d((this.random.nextFloat() - 0.5) * 0.3, d, 0.6);
            vec3d2 = vec3d2.rotateX(-this.pitch * (float) (Math.PI / 180.0));
            vec3d2 = vec3d2.rotateY(-this.yaw * (float) (Math.PI / 180.0));
            vec3d2 = vec3d2.add(this.x, this.y + this.getEyeHeight(), this.z);
            this.world.addParticle(new ItemParticleOptions(ParticleTypes.ITEM, itemStack), vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y + 0.05, vec3d.z);
        }
    }

    protected void consumeItem() {
        if (!this.itemInUse.isEmpty() && this.isUsingItem()) {
            this.addItemUseParticles(this.itemInUse, 16);
            this.setItemInHand(this.getHandInUse(), this.itemInUse.finishUsing(this.world, this));
            this.clearItemInUse();
        }
    }

    public ItemStack getItemInUse() {
        return this.itemInUse;
    }

    public int getItemInUseDuration() {
        return this.itemInUseDuration;
    }

    public int getTicksUsingItem() {
        return this.isUsingItem() ? this.itemInUse.getUseDuration() - this.getItemInUseDuration() : 0;
    }

    public void stopUsingItem() {
        if (!this.itemInUse.isEmpty()) {
            this.itemInUse.stopUsing(this.world, this, this.getItemInUseDuration());
            if (this.itemInUse.m_43369743()) {
                this.tickUsingItem();
            }
        }

        this.clearItemInUse();
    }

    public void clearItemInUse() {
        if (!this.world.isClient) {
            this.m_93164879(1, false);
        }

        this.itemInUse = ItemStack.EMPTY;
        this.itemInUseDuration = 0;
    }

    public boolean isBlockingWithShield() {
        if (this.isUsingItem() && !this.itemInUse.isEmpty()) {
            Item item = this.itemInUse.getItem();
            return item.getUseAction(this.itemInUse) != UseAction.BLOCK ? false : item.getUseDuration(this.itemInUse) - this.itemInUseDuration >= 5;
        } else {
            return false;
        }
    }

    public boolean isFallFlying() {
        return this.getFlag(7);
    }

    @Override
    public boolean m_00306336() {
        return super.m_00306336() || !this.isFallFlying() && this.m_87790814() == C_76709098.FALL_FLYING;
    }

    public boolean tryTeleport(double d, double e, double f, boolean bl) {
        double g = this.x;
        double h = this.y;
        double i = this.z;
        this.x = d;
        this.y = e;
        this.z = f;
        boolean bl2 = false;
        BlockPos blockPos = new BlockPos(this);
        World world = this.world;
        if (world.isChunkLoaded(blockPos)) {
            boolean bl3 = false;

            while (!bl3 && blockPos.getY() > 0) {
                BlockPos blockPos2 = blockPos.down();
                BlockState blockState = world.getBlockState(blockPos2);
                if (blockState.getMaterial().blocksMovement()) {
                    bl3 = true;
                } else {
                    this.y--;
                    blockPos = blockPos2;
                }
            }

            if (bl3) {
                this.teleport(this.x, this.y, this.z);
                if (world.m_96742420(this) && !world.containsFluid(this.getShape())) {
                    bl2 = true;
                }
            }
        }

        if (!bl2) {
            this.teleport(g, h, i);
            return false;
        }

        if (bl) {
            world.doEntityEvent(this, (byte)46);
        }

        if (this instanceof PathFinderMobEntity) {
            ((PathFinderMobEntity)this).getNavigation().stop();
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public int getFlyingTicks() {
        return this.flyingTicks;
    }

    public boolean isAffectedBySplashPotions() {
        return true;
    }

    public boolean canAttack() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void setRecordPlayingNearby(BlockPos blockPos, boolean bl) {
    }

    public boolean m_98611243(ItemStack itemStack) {
        return false;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddMobS2CPacket(this);
    }

    @Override
    public C_40419101 m_60586373(C_76709098 c_76709098) {
        return c_76709098 == C_76709098.SLEEPING ? f_41643368 : super.m_60586373(c_76709098).m_49182340(this.m_46868282());
    }

    public Optional<BlockPos> getSleepingPos() {
        return this.syncedData.get(f_26082167);
    }

    public void m_29785174(BlockPos blockPos) {
        this.syncedData.set(f_26082167, Optional.of(blockPos));
    }

    public void m_75765239() {
        this.syncedData.set(f_26082167, Optional.empty());
    }

    public boolean isSleeping() {
        return this.getSleepingPos().isPresent();
    }

    public void startSleeping(BlockPos blockPos) {
        if (this.isRiding()) {
            this.stopRiding();
        }

        BlockState blockState = this.world.getBlockState(blockPos);
        if (blockState.getBlock() instanceof BedBlock) {
            this.world.setBlockState(blockPos, blockState.set(BedBlock.OCCUPIED, true), 3);
        }

        this.m_59065105(C_76709098.SLEEPING);
        this.m_57357409(blockPos);
        this.m_29785174(blockPos);
        this.m_28162558(Vec3d.ZERO);
        this.velocityDirty = true;
    }

    private void m_57357409(BlockPos blockPos) {
        this.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 0.6875F, blockPos.getZ() + 0.5);
    }

    private boolean m_42736631() {
        return this.getSleepingPos().map(blockPos -> this.world.getBlockState(blockPos).getBlock() instanceof BedBlock).orElse(false);
    }

    public void stopSleeping() {
        this.getSleepingPos().filter(this.world::isChunkLoaded).ifPresent(blockPos -> {
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getBlock() instanceof BedBlock) {
                this.world.setBlockState(blockPos, blockState.set(BedBlock.OCCUPIED, false), 3);
                Vec3d vec3d = BedBlock.getSpawnPoint(this.getType(), this.world, blockPos, 0).orElseGet(() -> {
                    BlockPos blockPos2 = blockPos.up();
                    return new Vec3d(blockPos2.getX() + 0.5, blockPos2.getY() + 0.1, blockPos2.getZ() + 0.5);
                });
                this.setPosition(vec3d.x, vec3d.y, vec3d.z);
            }
        });
        this.m_59065105(C_76709098.STANDING);
        this.m_75765239();
    }

    @Override
    public boolean isInWall() {
        return !this.isSleeping() && super.isInWall();
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Direction m_27021470() {
        BlockPos blockPos = this.getSleepingPos().orElse(null);
        return blockPos != null ? BedBlock.m_86268873(this.world, blockPos) : null;
    }

    @Override
    protected final float m_42089492(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_76709098 == C_76709098.SLEEPING ? 0.2F : this.m_86089714(c_76709098, c_40419101);
    }

    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return super.m_42089492(c_76709098, c_40419101);
    }

    public ItemStack m_73736534(ItemStack itemStack) {
        return ItemStack.EMPTY;
    }

    public ItemStack m_96286136(World world, ItemStack itemStack) {
        if (itemStack.m_25277804()) {
            world.playSound(
                null,
                this.x,
                this.y,
                this.z,
                this.m_45465396(itemStack),
                SoundCategory.ANIMALS,
                1.0F,
                1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.4F
            );
            this.m_56601334(itemStack, world, this);
            itemStack.decrease(1);
        }

        return itemStack;
    }

    private void m_56601334(ItemStack itemStack, World world, LivingEntity livingEntity) {
        Item item = itemStack.getItem();
        if (item.m_12968870()) {
            for (Pair<StatusEffectInstance, Float> pair : item.m_17558683().m_64164743()) {
                if (!world.isClient && pair.getLeft() != null && world.random.nextFloat() < pair.getRight()) {
                    livingEntity.addStatusEffect(new StatusEffectInstance(pair.getLeft()));
                }
            }
        }
    }

    private static byte m_66229982(EquipmentSlot equipmentSlot) {
        switch (equipmentSlot) {
            case MAIN_HAND:
                return 47;
            case OFF_HAND:
                return 48;
            case HEAD:
                return 49;
            case CHEST:
                return 50;
            case FEET:
                return 52;
            case LEGS:
                return 51;
            default:
                return 47;
        }
    }

    public void m_74654843(EquipmentSlot equipmentSlot) {
        this.world.doEntityEvent(this, m_66229982(equipmentSlot));
    }

    public void m_93838015(InteractionHand interactionHand) {
        this.m_74654843(interactionHand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAIN_HAND : EquipmentSlot.OFF_HAND);
    }
}

