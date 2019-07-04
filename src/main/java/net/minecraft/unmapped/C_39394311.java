package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.BerryBushBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.FishEntity;
import net.minecraft.entity.living.mob.water.SchoolingFishEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class C_39394311 extends AnimalEntity {
    private static final DataAttribute<Integer> f_69507917 = SyncedData.registerSerializer(C_39394311.class, DataSerializers.INTEGER);
    private static final DataAttribute<Byte> f_22063435 = SyncedData.registerSerializer(C_39394311.class, DataSerializers.BYTE);
    private static final DataAttribute<Optional<UUID>> f_54159250 = SyncedData.registerSerializer(C_39394311.class, DataSerializers.UUID);
    private static final DataAttribute<Optional<UUID>> f_69474141 = SyncedData.registerSerializer(C_39394311.class, DataSerializers.UUID);
    private static final Predicate<ItemEntity> f_24608389 = itemEntity -> !itemEntity.hasPickUpDelay() && itemEntity.isAlive();
    private static final Predicate<Entity> f_45652590 = entity -> {
        if (!(entity instanceof LivingEntity)) {
            return false;
        }

        LivingEntity livingEntity = (LivingEntity)entity;
        return livingEntity.getLastAttackedMob() != null && livingEntity.getLastAttackTime() < livingEntity.ticks + 600;
    };
    private static final Predicate<Entity> f_06274895 = entity -> entity instanceof ChickenEntity || entity instanceof RabbitEntity;
    private static final Predicate<Entity> f_96813380 = entity -> !entity.isSneaking() && EntityFilter.NOT_SPECTATOR_NOT_CREATIVE.test(entity);
    private Goal f_43657682;
    private Goal f_81210464;
    private Goal f_76935424;
    private float f_83360534;
    private float f_73130008;
    private float f_53575421;
    private float f_06475240;
    private int f_01669225;

    public C_39394311(EntityType<? extends C_39394311> entityType, World world) {
        super(entityType, world);
        this.lookControl = new C_39394311.C_44814700();
        this.movementControl = new C_39394311.C_24864174();
        this.setPathfindingPenalty(PathBlockingType.DANGER_OTHER, 0.0F);
        this.setPathfindingPenalty(PathBlockingType.DAMAGE_OTHER, 0.0F);
        this.setCanPickupLoot(true);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_54159250, Optional.empty());
        this.syncedData.register(f_69474141, Optional.empty());
        this.syncedData.register(f_69507917, 0);
        this.syncedData.register(f_22063435, (byte)0);
    }

    @Override
    protected void initGoals() {
        this.f_43657682 = new ActiveTargetGoal<>(
            this, AnimalEntity.class, 10, false, false, livingEntity -> livingEntity instanceof ChickenEntity || livingEntity instanceof RabbitEntity
        );
        this.f_81210464 = new ActiveTargetGoal<>(this, TurtleEntity.class, 10, false, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER);
        this.f_76935424 = new ActiveTargetGoal<>(this, FishEntity.class, 20, false, false, livingEntity -> livingEntity instanceof SchoolingFishEntity);
        this.goalSelector.addGoal(0, new C_39394311.C_37775922());
        this.goalSelector.addGoal(1, new C_39394311.C_94197101());
        this.goalSelector.addGoal(2, new C_39394311.C_24494640(2.2));
        this.goalSelector
            .addGoal(
                3,
                new FleeEntityGoal<>(
                    this,
                    PlayerEntity.class,
                    16.0F,
                    1.6,
                    1.4,
                    livingEntity -> f_96813380.test(livingEntity) && !this.m_98940212(livingEntity.getUuid()) && !this.m_28848187()
                )
            );
        this.goalSelector
            .addGoal(
                3, new FleeEntityGoal<>(this, WolfEntity.class, 8.0F, 1.6, 1.4, livingEntity -> !((WolfEntity)livingEntity).isTamed() && !this.m_28848187())
            );
        this.goalSelector.addGoal(4, new C_39394311.C_50130364());
        this.goalSelector.addGoal(5, new C_39394311.C_89452161());
        this.goalSelector.addGoal(5, new C_39394311.C_12559332(1.0));
        this.goalSelector.addGoal(5, new C_39394311.C_27821556(1.25));
        this.goalSelector.addGoal(6, new C_39394311.C_87784415(1.2F, true));
        this.goalSelector.addGoal(6, new C_39394311.C_77446132());
        this.goalSelector.addGoal(7, new C_39394311.C_30978607(this, 1.25));
        this.goalSelector.addGoal(8, new C_39394311.C_13539479(32, 200));
        this.goalSelector.addGoal(9, new C_39394311.C_72085658(1.2F, 12, 2));
        this.goalSelector.addGoal(9, new PounceAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(10, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(10, new C_39394311.C_96921829());
        this.goalSelector.addGoal(11, new C_39394311.C_43161838(this, PlayerEntity.class, 24.0F));
        this.goalSelector.addGoal(12, new C_39394311.C_11210901());
        this.targetSelector
            .addGoal(
                3,
                new C_39394311.C_95215426(
                    LivingEntity.class, false, false, livingEntity -> f_45652590.test(livingEntity) && !this.m_98940212(livingEntity.getUuid())
                )
            );
    }

    @Override
    public SoundEvent m_45465396(ItemStack itemStack) {
        return SoundEvents.ENTITY_FOX_EAT;
    }

    @Override
    public void mobTick() {
        if (!this.world.isClient && this.isAlive() && this.isLocallyControlled()) {
            this.f_01669225++;
            ItemStack itemStack = this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (this.m_60009053(itemStack)) {
                if (this.f_01669225 > 600) {
                    ItemStack itemStack2 = itemStack.finishUsing(this.world, this);
                    if (!itemStack2.isEmpty()) {
                        this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack2);
                    }

                    this.f_01669225 = 0;
                } else if (this.f_01669225 > 560 && this.random.nextFloat() < 0.1F) {
                    this.playSound(this.m_45465396(itemStack), 1.0F, 1.0F);
                    this.world.doEntityEvent(this, (byte)45);
                }
            }

            LivingEntity livingEntity = this.getAttackTarget();
            if (livingEntity == null || !livingEntity.isAlive()) {
                this.m_68146568(false);
                this.m_16695670(false);
            }
        }

        if (this.isSleeping() || this.isDead()) {
            this.jumping = false;
            this.sidewaysSpeed = 0.0F;
            this.forwardSpeed = 0.0F;
            this.rotationSpeed = 0.0F;
        }

        super.mobTick();
        if (this.m_28848187() && this.random.nextFloat() < 0.05F) {
            this.playSound(SoundEvents.ENTITY_FOX_AGGRO, 1.0F, 1.0F);
        }
    }

    @Override
    protected boolean isDead() {
        return this.getHealth() <= 0.0F;
    }

    private boolean m_60009053(ItemStack itemStack) {
        return itemStack.getItem().m_12968870() && this.getAttackTarget() == null && this.onGround && !this.isSleeping();
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        if (this.random.nextFloat() < 0.2F) {
            float f = this.random.nextFloat();
            ItemStack itemStack;
            if (f < 0.05F) {
                itemStack = new ItemStack(Items.EMERALD);
            } else if (f < 0.2F) {
                itemStack = new ItemStack(Items.EGG);
            } else if (f < 0.4F) {
                itemStack = this.random.nextBoolean() ? new ItemStack(Items.RABBIT_FOOT) : new ItemStack(Items.RABBIT_HIDE);
            } else if (f < 0.6F) {
                itemStack = new ItemStack(Items.WHEAT);
            } else if (f < 0.8F) {
                itemStack = new ItemStack(Items.LEATHER);
            } else {
                itemStack = new ItemStack(Items.FEATHER);
            }

            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 45) {
            ItemStack itemStack = this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                for (int i = 0; i < 8; i++) {
                    Vec3d vec3d = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                        .rotateX(-this.pitch * (float) (Math.PI / 180.0))
                        .rotateY(-this.yaw * (float) (Math.PI / 180.0));
                    this.world
                        .addParticle(
                            new ItemParticleOptions(ParticleTypes.ITEM, itemStack),
                            this.x + this.getLookVector().x / 2.0,
                            this.y,
                            this.z + this.getLookVector().z / 2.0,
                            vec3d.x,
                            vec3d.y + 0.05,
                            vec3d.z
                        );
                }
            }
        } else {
            super.doEvent(b);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(32.0);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(2.0);
    }

    public C_39394311 makeChild(PassiveEntity passiveEntity) {
        C_39394311 c_39394311 = EntityType.FOX.create(this.world);
        c_39394311.m_20895243(this.random.nextBoolean() ? this.m_47712991() : ((C_39394311)passiveEntity).m_47712991());
        return c_39394311;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        Biome biome = worldAccess.getBiome(new BlockPos(this));
        C_39394311.C_42028780 c_42028780 = C_39394311.C_42028780.m_23564396(biome);
        boolean bl = false;
        if (entityData instanceof C_39394311.C_27427126) {
            c_42028780 = ((C_39394311.C_27427126)entityData).f_15538671;
            if (((C_39394311.C_27427126)entityData).f_15569508 >= 2) {
                bl = true;
            } else {
                ((C_39394311.C_27427126)entityData).f_15569508++;
            }
        } else {
            entityData = new C_39394311.C_27427126(c_42028780);
            ((C_39394311.C_27427126)entityData).f_15569508++;
        }

        this.m_20895243(c_42028780);
        if (bl) {
            this.setBreedingAge(-24000);
        }

        this.m_23194806();
        this.addRandomEquipment(localDifficulty);
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    private void m_23194806() {
        if (this.m_47712991() == C_39394311.C_42028780.RED) {
            this.targetSelector.addGoal(4, this.f_43657682);
            this.targetSelector.addGoal(4, this.f_81210464);
            this.targetSelector.addGoal(6, this.f_76935424);
        } else {
            this.targetSelector.addGoal(4, this.f_76935424);
            this.targetSelector.addGoal(6, this.f_43657682);
            this.targetSelector.addGoal(6, this.f_81210464);
        }
    }

    @Override
    protected void eat(PlayerEntity playerEntity, ItemStack itemStack) {
        if (this.isBreedingItem(itemStack)) {
            this.playSound(this.m_45465396(itemStack), 1.0F, 1.0F);
        }

        super.eat(playerEntity, itemStack);
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return this.isBaby() ? c_40419101.f_84971353 * 0.85F : 0.4F;
    }

    public C_39394311.C_42028780 m_47712991() {
        return C_39394311.C_42028780.m_27991439(this.syncedData.get(f_69507917));
    }

    private void m_20895243(C_39394311.C_42028780 c_42028780) {
        this.syncedData.set(f_69507917, c_42028780.m_67374601());
    }

    private List<UUID> m_63401725() {
        List<UUID> list = Lists.newArrayList();
        list.add(this.syncedData.get(f_54159250).orElse(null));
        list.add(this.syncedData.get(f_69474141).orElse(null));
        return list;
    }

    private void m_91058395(@Nullable UUID uUID) {
        if (this.syncedData.get(f_54159250).isPresent()) {
            this.syncedData.set(f_69474141, Optional.ofNullable(uUID));
        } else {
            this.syncedData.set(f_54159250, Optional.ofNullable(uUID));
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        List<UUID> list = this.m_63401725();
        NbtList nbtList = new NbtList();

        for (UUID uUID : list) {
            if (uUID != null) {
                nbtList.add(NbtUtils.writeUuid(uUID));
            }
        }

        nbtCompound.put("TrustedUUIDs", nbtList);
        nbtCompound.putBoolean("Sleeping", this.isSleeping());
        nbtCompound.putString("Type", this.m_47712991().m_77447467());
        nbtCompound.putBoolean("Sitting", this.m_51714212());
        nbtCompound.putBoolean("Crouching", this.m_58217862());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        NbtList nbtList = nbtCompound.getList("TrustedUUIDs", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            this.m_91058395(NbtUtils.readUuid(nbtList.getCompound(i)));
        }

        this.m_11045464(nbtCompound.getBoolean("Sleeping"));
        this.m_20895243(C_39394311.C_42028780.m_70284107(nbtCompound.getString("Type")));
        this.m_10907762(nbtCompound.getBoolean("Sitting"));
        this.m_68146568(nbtCompound.getBoolean("Crouching"));
        this.m_23194806();
    }

    public boolean m_51714212() {
        return this.m_99723251(1);
    }

    public void m_10907762(boolean bl) {
        this.m_88132736(1, bl);
    }

    public boolean m_38387856() {
        return this.m_99723251(64);
    }

    private void m_74017729(boolean bl) {
        this.m_88132736(64, bl);
    }

    private boolean m_28848187() {
        return this.m_99723251(128);
    }

    private void m_84406137(boolean bl) {
        this.m_88132736(128, bl);
    }

    @Override
    public boolean isSleeping() {
        return this.m_99723251(32);
    }

    private void m_11045464(boolean bl) {
        this.m_88132736(32, bl);
    }

    private void m_88132736(int i, boolean bl) {
        if (bl) {
            this.syncedData.set(f_22063435, (byte)(this.syncedData.get(f_22063435) | i));
        } else {
            this.syncedData.set(f_22063435, (byte)(this.syncedData.get(f_22063435) & ~i));
        }
    }

    private boolean m_99723251(int i) {
        return (this.syncedData.get(f_22063435) & i) != 0;
    }

    @Override
    public boolean m_98611243(ItemStack itemStack) {
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        return !this.getEquipment(equipmentSlot).isEmpty() ? false : equipmentSlot == EquipmentSlot.MAIN_HAND && super.m_98611243(itemStack);
    }

    @Override
    protected boolean canHoldItem(ItemStack itemStack) {
        Item item = itemStack.getItem();
        ItemStack itemStack2 = this.getEquipment(EquipmentSlot.MAIN_HAND);
        return itemStack2.isEmpty() || this.f_01669225 > 0 && item.m_12968870() && !itemStack2.getItem().m_12968870();
    }

    private void m_32718354(ItemStack itemStack) {
        if (!itemStack.isEmpty() && !this.world.isClient) {
            ItemEntity itemEntity = new ItemEntity(this.world, this.x + this.getLookVector().x, this.y + 1.0, this.z + this.getLookVector().z, itemStack);
            itemEntity.setPickUpDelay(40);
            itemEntity.setThrower(this.getUuid());
            this.playSound(SoundEvents.ENTITY_FOX_SPIT, 1.0F, 1.0F);
            this.world.addEntity(itemEntity);
        }
    }

    private void m_77628505(ItemStack itemStack) {
        ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, itemStack);
        this.world.addEntity(itemEntity);
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        if (this.canHoldItem(itemStack)) {
            int i = itemStack.getSize();
            if (i > 1) {
                this.m_77628505(itemStack.split(i - 1));
            }

            this.m_32718354(this.getEquipment(EquipmentSlot.MAIN_HAND));
            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack.split(1));
            this.handDropChances[EquipmentSlot.MAIN_HAND.getId()] = 2.0F;
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
            this.f_01669225 = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isLocallyControlled()) {
            boolean bl = this.isInWater();
            if (bl || this.getAttackTarget() != null || this.world.isThundering()) {
                this.m_45195199();
            }

            if (bl || this.isSleeping()) {
                this.m_10907762(false);
            }

            if (this.m_38387856() && this.world.random.nextFloat() < 0.2F) {
                BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
                BlockState blockState = this.world.getBlockState(blockPos);
                this.world.m_19194712(2001, blockPos, Block.serialize(blockState));
            }
        }

        this.f_73130008 = this.f_83360534;
        if (this.m_16935265()) {
            this.f_83360534 = this.f_83360534 + (1.0F - this.f_83360534) * 0.4F;
        } else {
            this.f_83360534 = this.f_83360534 + (0.0F - this.f_83360534) * 0.4F;
        }

        this.f_06475240 = this.f_53575421;
        if (this.m_58217862()) {
            this.f_53575421 += 0.2F;
            if (this.f_53575421 > 3.0F) {
                this.f_53575421 = 3.0F;
            }
        } else {
            this.f_53575421 = 0.0F;
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack.getItem() == Items.SWEET_BERRIES;
    }

    @Override
    protected void m_49863857(PlayerEntity playerEntity, PassiveEntity passiveEntity) {
        ((C_39394311)passiveEntity).m_91058395(playerEntity.getUuid());
    }

    public boolean m_18684396() {
        return this.m_99723251(16);
    }

    public void m_33003479(boolean bl) {
        this.m_88132736(16, bl);
    }

    public boolean m_69183655() {
        return this.f_53575421 == 3.0F;
    }

    public void m_68146568(boolean bl) {
        this.m_88132736(4, bl);
    }

    public boolean m_58217862() {
        return this.m_99723251(4);
    }

    public void m_16695670(boolean bl) {
        this.m_88132736(8, bl);
    }

    public boolean m_16935265() {
        return this.m_99723251(8);
    }

    @Override
    public void setAttackTarget(@Nullable LivingEntity livingEntity) {
        if (this.m_28848187() && livingEntity == null) {
            this.m_84406137(false);
        }

        super.setAttackTarget(livingEntity);
    }

    @Environment(EnvType.CLIENT)
    public float m_44641234(float f) {
        return MathHelper.m_59757993(f, this.f_73130008, this.f_83360534) * 0.11F * (float) Math.PI;
    }

    @Environment(EnvType.CLIENT)
    public float m_75739102(float f) {
        return MathHelper.m_59757993(f, this.f_06475240, this.f_53575421);
    }

    @Override
    public void takeFallDamage(float f, float g) {
        int i = MathHelper.ceil((f - 5.0F) * g);
        if (i > 0) {
            this.takeDamage(DamageSource.FALL, i);
            if (this.hasPassengers()) {
                for (Entity entity : this.getAllUniquePassengers()) {
                    entity.takeDamage(DamageSource.FALL, i);
                }
            }

            BlockState blockState = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.lastYaw, this.z));
            if (!blockState.isAir() && !this.isSilent()) {
                BlockSounds blockSounds = blockState.m_40112543();
                this.world
                    .playSound(
                        null,
                        this.x,
                        this.y,
                        this.z,
                        blockSounds.getStepping(),
                        this.getSoundCategory(),
                        blockSounds.getVolume() * 0.5F,
                        blockSounds.getPitch() * 0.75F
                    );
            }
        }
    }

    private void m_45195199() {
        this.m_11045464(false);
    }

    private void m_79817924() {
        this.m_16695670(false);
        this.m_68146568(false);
        this.m_10907762(false);
        this.m_11045464(false);
        this.m_84406137(false);
        this.m_74017729(false);
    }

    private boolean m_89334314() {
        return !this.isSleeping() && !this.m_51714212() && !this.m_38387856();
    }

    @Override
    public void playAmbientSound() {
        SoundEvent soundEvent = this.getAmbientSound();
        if (soundEvent == SoundEvents.ENTITY_FOX_SCREECH) {
            this.playSound(soundEvent, 2.0F, this.getSoundPitch());
        } else {
            super.playAmbientSound();
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return SoundEvents.ENTITY_FOX_SLEEP;
        }

        if (!this.world.isSunny() && this.random.nextFloat() < 0.1F) {
            List<PlayerEntity> list = this.world.m_07436051(PlayerEntity.class, this.getShape().grown(16.0, 16.0, 16.0), EntityFilter.NOT_SPECTATOR);
            if (list.isEmpty()) {
                return SoundEvents.ENTITY_FOX_SCREECH;
            }
        }

        return SoundEvents.ENTITY_FOX_AMBIENT;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_FOX_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_FOX_DEATH;
    }

    private boolean m_98940212(UUID uUID) {
        return this.m_63401725().contains(uUID);
    }

    @Override
    protected void m_72373583(DamageSource damageSource) {
        ItemStack itemStack = this.getEquipment(EquipmentSlot.MAIN_HAND);
        if (!itemStack.isEmpty()) {
            this.dropItem(itemStack);
            this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
        }

        super.m_72373583(damageSource);
    }

    public static boolean m_64501812(C_39394311 c_39394311, LivingEntity livingEntity) {
        double d = livingEntity.z - c_39394311.z;
        double e = livingEntity.x - c_39394311.x;
        double f = d / e;
        int i = 6;

        for (int j = 0; j < 6; j++) {
            double g = f == 0.0 ? 0.0 : d * (j / 6.0F);
            double h = f == 0.0 ? e * (j / 6.0F) : g / f;

            for (int k = 1; k < 4; k++) {
                if (!c_39394311.world.getBlockState(new BlockPos(c_39394311.x + h, c_39394311.y + k, c_39394311.z + g)).getMaterial().isReplaceable()) {
                    return false;
                }
            }
        }

        return true;
    }

    class C_11210901 extends C_39394311.C_93834075 {
        private double f_20727949;
        private double f_50486381;
        private int f_47675759;
        private int f_93541749;

        public C_11210901() {
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            return C_39394311.this.getAttacker() == null
                && C_39394311.this.getRandom().nextFloat() < 0.02F
                && !C_39394311.this.isSleeping()
                && C_39394311.this.getAttackTarget() == null
                && C_39394311.this.getNavigation().isDone()
                && !this.m_39635856()
                && !C_39394311.this.m_18684396()
                && !C_39394311.this.m_58217862();
        }

        @Override
        public boolean shouldContinue() {
            return this.f_93541749 > 0;
        }

        @Override
        public void start() {
            this.m_62897300();
            this.f_93541749 = 2 + C_39394311.this.getRandom().nextInt(3);
            C_39394311.this.m_10907762(true);
            C_39394311.this.getNavigation().stop();
        }

        @Override
        public void stop() {
            C_39394311.this.m_10907762(false);
        }

        @Override
        public void tick() {
            this.f_47675759--;
            if (this.f_47675759 <= 0) {
                this.f_93541749--;
                this.m_62897300();
            }

            C_39394311.this.getLookControl()
                .lookAt(
                    C_39394311.this.x + this.f_20727949,
                    C_39394311.this.y + C_39394311.this.getEyeHeight(),
                    C_39394311.this.z + this.f_50486381,
                    C_39394311.this.getMaxHeadRotation(),
                    C_39394311.this.getLookPitchSpeed()
                );
        }

        private void m_62897300() {
            double d = (Math.PI * 2) * C_39394311.this.getRandom().nextDouble();
            this.f_20727949 = Math.cos(d);
            this.f_50486381 = Math.sin(d);
            this.f_47675759 = 80 + C_39394311.this.getRandom().nextInt(20);
        }
    }

    class C_12559332 extends AnimalBreedGoal {
        public C_12559332(double d) {
            super(C_39394311.this, d);
        }

        @Override
        public void start() {
            ((C_39394311)this.animal).m_79817924();
            ((C_39394311)this.mate).m_79817924();
            super.start();
        }

        @Override
        protected void breed() {
            C_39394311 c_39394311 = (C_39394311)this.animal.makeChild(this.mate);
            if (c_39394311 != null) {
                ServerPlayerEntity serverPlayerEntity = this.animal.getLoveCausingPlayer();
                ServerPlayerEntity serverPlayerEntity2 = this.mate.getLoveCausingPlayer();
                ServerPlayerEntity serverPlayerEntity3 = serverPlayerEntity;
                if (serverPlayerEntity != null) {
                    c_39394311.m_91058395(serverPlayerEntity.getUuid());
                } else {
                    serverPlayerEntity3 = serverPlayerEntity2;
                }

                if (serverPlayerEntity2 != null && serverPlayerEntity != serverPlayerEntity2) {
                    c_39394311.m_91058395(serverPlayerEntity2.getUuid());
                }

                if (serverPlayerEntity3 != null) {
                    serverPlayerEntity3.incrementStat(Stats.ANIMALS_BRED);
                    CriterionTriggers.BRED_ANIMALS.run(serverPlayerEntity3, this.animal, this.mate, c_39394311);
                }

                int i = 6000;
                this.animal.setBreedingAge(6000);
                this.mate.setBreedingAge(6000);
                this.animal.resetLoveTicks();
                this.mate.resetLoveTicks();
                c_39394311.setBreedingAge(-24000);
                c_39394311.setPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
                this.world.addEntity(c_39394311);
                this.world.doEntityEvent(this.animal, (byte)18);
                if (this.world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT)) {
                    this.world
                        .addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, this.animal.getRandom().nextInt(7) + 1));
                }
            }
        }
    }

    class C_13539479 extends C_74917047 {
        public C_13539479(int i, int j) {
            super(C_39394311.this, j);
        }

        @Override
        public void start() {
            C_39394311.this.m_79817924();
            super.start();
        }

        @Override
        public boolean canStart() {
            return super.canStart() && this.m_77035130();
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && this.m_77035130();
        }

        private boolean m_77035130() {
            return !C_39394311.this.isSleeping() && !C_39394311.this.m_51714212() && !C_39394311.this.m_28848187() && C_39394311.this.getAttackTarget() == null;
        }
    }

    class C_24494640 extends EscapeDangerGoal {
        public C_24494640(double d) {
            super(C_39394311.this, d);
        }

        @Override
        public boolean canStart() {
            return !C_39394311.this.m_28848187() && super.canStart();
        }
    }

    class C_24864174 extends MovementControl {
        public C_24864174() {
            super(C_39394311.this);
        }

        @Override
        public void tick() {
            if (C_39394311.this.m_89334314()) {
                super.tick();
            }
        }
    }

    public static class C_27427126 implements EntityData {
        public final C_39394311.C_42028780 f_15538671;
        public int f_15569508;

        public C_27427126(C_39394311.C_42028780 c_42028780) {
            this.f_15538671 = c_42028780;
        }
    }

    class C_27821556 extends EscapeSunlightGoal {
        private int f_02757072 = 100;

        public C_27821556(double d) {
            super(C_39394311.this, d);
        }

        @Override
        public boolean canStart() {
            if (C_39394311.this.isSleeping() || this.entity.getAttackTarget() != null) {
                return false;
            } else if (C_39394311.this.world.isThundering()) {
                return true;
            } else if (this.f_02757072 > 0) {
                this.f_02757072--;
                return false;
            } else {
                this.f_02757072 = 100;
                BlockPos blockPos = new BlockPos(this.entity);
                return C_39394311.this.world.isSunny()
                    && C_39394311.this.world.hasSkyAccess(blockPos)
                    && !((ServerWorld)C_39394311.this.world).m_26091050(blockPos)
                    && this.m_80574114();
            }
        }

        @Override
        public void start() {
            C_39394311.this.m_79817924();
            super.start();
        }
    }

    class C_30978607 extends FollowParentGoal {
        private final C_39394311 f_76477335;

        public C_30978607(C_39394311 c_39394311, double d) {
            super(c_39394311, d);
            this.f_76477335 = c_39394311;
        }

        @Override
        public boolean canStart() {
            return !this.f_76477335.m_28848187() && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return !this.f_76477335.m_28848187() && super.shouldContinue();
        }

        @Override
        public void start() {
            this.f_76477335.m_79817924();
            super.start();
        }
    }

    class C_37775922 extends SwimGoal {
        public C_37775922() {
            super(C_39394311.this);
        }

        @Override
        public void start() {
            super.start();
            C_39394311.this.m_79817924();
        }

        @Override
        public boolean canStart() {
            return C_39394311.this.isInWater() && C_39394311.this.m_02485546() > 0.25 || C_39394311.this.isInLava();
        }
    }

    public enum C_42028780 {
        RED(
            0,
            "red",
            Biomes.TAIGA,
            Biomes.TAIGA_HILLS,
            Biomes.MUTATED_TAIGA,
            Biomes.REDWOOD_TAIGA,
            Biomes.MUTATED_REDWOOD_TAIGA,
            Biomes.REDWOOD_TAIGA_HILLS,
            Biomes.MUTATED_REDWOOD_TAIGA_HILLS
        ),
        SNOW(1, "snow", Biomes.TAIGA_COLD, Biomes.TAIGA_COLD_HILLS, Biomes.MUTATED_TAIGA_COLD);

        private static final C_39394311.C_42028780[] f_46434909 = Arrays.stream(values())
            .sorted(Comparator.comparingInt(C_39394311.C_42028780::m_67374601))
            .toArray(C_39394311.C_42028780[]::new);
        private static final Map<String, C_39394311.C_42028780> f_73457808 = Arrays.stream(values())
            .collect(Collectors.toMap(C_39394311.C_42028780::m_77447467, c_42028780 -> (C_39394311.C_42028780)c_42028780));
        private final int f_92105370;
        private final String f_01360123;
        private final List<Biome> f_57310037;

        C_42028780(int i, String string, Biome... biomes) {
            this.f_92105370 = i;
            this.f_01360123 = string;
            this.f_57310037 = Arrays.asList(biomes);
        }

        public String m_77447467() {
            return this.f_01360123;
        }

        public List<Biome> m_84459085() {
            return this.f_57310037;
        }

        public int m_67374601() {
            return this.f_92105370;
        }

        public static C_39394311.C_42028780 m_70284107(String string) {
            return f_73457808.getOrDefault(string, RED);
        }

        public static C_39394311.C_42028780 m_27991439(int i) {
            if (i < 0 || i > f_46434909.length) {
                i = 0;
            }

            return f_46434909[i];
        }

        public static C_39394311.C_42028780 m_23564396(Biome biome) {
            return SNOW.m_84459085().contains(biome) ? SNOW : RED;
        }
    }

    class C_43161838 extends LookAtEntityGoal {
        public C_43161838(MobEntity mobEntity, Class<? extends LivingEntity> class_, float f) {
            super(mobEntity, class_, f);
        }

        @Override
        public boolean canStart() {
            return super.canStart() && !C_39394311.this.m_38387856() && !C_39394311.this.m_16935265();
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && !C_39394311.this.m_38387856() && !C_39394311.this.m_16935265();
        }
    }

    public class C_44814700 extends net.minecraft.entity.ai.control.LookControl {
        public C_44814700() {
            super(C_39394311.this);
        }

        @Override
        public void tick() {
            if (!C_39394311.this.isSleeping()) {
                super.tick();
            }
        }

        @Override
        protected boolean m_65006910() {
            return !C_39394311.this.m_18684396() && !C_39394311.this.m_58217862() && !C_39394311.this.m_16935265() & !C_39394311.this.m_38387856();
        }
    }

    class C_50130364 extends Goal {
        public C_50130364() {
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            if (C_39394311.this.isSleeping()) {
                return false;
            }

            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            return livingEntity != null
                && livingEntity.isAlive()
                && C_39394311.f_06274895.test(livingEntity)
                && C_39394311.this.squaredDistanceTo(livingEntity) > 36.0
                && !C_39394311.this.m_58217862()
                && !C_39394311.this.m_16935265()
                && !C_39394311.this.jumping;
        }

        @Override
        public void start() {
            C_39394311.this.m_10907762(false);
            C_39394311.this.m_74017729(false);
        }

        @Override
        public void stop() {
            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            if (livingEntity != null && C_39394311.m_64501812(C_39394311.this, livingEntity)) {
                C_39394311.this.m_16695670(true);
                C_39394311.this.m_68146568(true);
                C_39394311.this.getNavigation().stop();
                C_39394311.this.getLookControl().setLookatValues(livingEntity, C_39394311.this.getMaxHeadRotation(), C_39394311.this.getLookPitchSpeed());
            } else {
                C_39394311.this.m_16695670(false);
                C_39394311.this.m_68146568(false);
            }
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            C_39394311.this.getLookControl().setLookatValues(livingEntity, C_39394311.this.getMaxHeadRotation(), C_39394311.this.getLookPitchSpeed());
            if (C_39394311.this.squaredDistanceTo(livingEntity) <= 36.0) {
                C_39394311.this.m_16695670(true);
                C_39394311.this.m_68146568(true);
                C_39394311.this.getNavigation().stop();
            } else {
                C_39394311.this.getNavigation().moveTo(livingEntity, 1.5);
            }
        }
    }

    public class C_70899465 implements Predicate<LivingEntity> {
        public boolean test(LivingEntity livingEntity) {
            if (livingEntity instanceof C_39394311) {
                return false;
            } else if (livingEntity instanceof ChickenEntity || livingEntity instanceof RabbitEntity || livingEntity instanceof MonsterEntity) {
                return true;
            } else if (livingEntity instanceof TameableEntity) {
                return !((TameableEntity)livingEntity).isTamed();
            } else if (!(livingEntity instanceof PlayerEntity) || !livingEntity.isSpectator() && !((PlayerEntity)livingEntity).isCreative()) {
                return C_39394311.this.m_98940212(livingEntity.getUuid()) ? false : !livingEntity.isSleeping() && !livingEntity.isSneaking();
            } else {
                return false;
            }
        }
    }

    public class C_72085658 extends GoToBlockGoal {
        protected int f_15715430;

        public C_72085658(double d, int i, int j) {
            super(C_39394311.this, d, i, j);
        }

        @Override
        public double getDesiredDistanceToTarget() {
            return 2.0;
        }

        @Override
        public boolean shouldResetPath() {
            return this.activeTicks % 100 == 0;
        }

        @Override
        protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
            BlockState blockState = worldView.getBlockState(blockPos);
            return blockState.getBlock() == Blocks.SWEET_BERRY_BUSH && blockState.get(BerryBushBlock.AGE) >= 2;
        }

        @Override
        public void tick() {
            if (this.hasReachedTarget()) {
                if (this.f_15715430 >= 40) {
                    this.m_81236759();
                } else {
                    this.f_15715430++;
                }
            } else if (!this.hasReachedTarget() && C_39394311.this.random.nextFloat() < 0.05F) {
                C_39394311.this.playSound(SoundEvents.ENTITY_FOX_SNIFF, 1.0F, 1.0F);
            }

            super.tick();
        }

        protected void m_81236759() {
            if (C_39394311.this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
                BlockState blockState = C_39394311.this.world.getBlockState(this.target);
                if (blockState.getBlock() == Blocks.SWEET_BERRY_BUSH) {
                    int i = blockState.get(BerryBushBlock.AGE);
                    blockState.set(BerryBushBlock.AGE, 1);
                    int j = 1 + C_39394311.this.world.random.nextInt(2) + (i == 3 ? 1 : 0);
                    ItemStack itemStack = C_39394311.this.getEquipment(EquipmentSlot.MAIN_HAND);
                    if (itemStack.isEmpty()) {
                        C_39394311.this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES));
                        j--;
                    }

                    if (j > 0) {
                        Block.dropItem(C_39394311.this.world, this.target, new ItemStack(Items.SWEET_BERRIES, j));
                    }

                    C_39394311.this.playSound(SoundEvents.ITEM_SWEET_BERRIES_PICK_FROM_BUSH, 1.0F, 1.0F);
                    C_39394311.this.world.setBlockState(this.target, blockState.set(BerryBushBlock.AGE, 1), 2);
                }
            }
        }

        @Override
        public boolean canStart() {
            return !C_39394311.this.isSleeping() && super.canStart();
        }

        @Override
        public void start() {
            this.f_15715430 = 0;
            C_39394311.this.m_10907762(false);
            super.start();
        }
    }

    class C_77446132 extends C_39394311.C_93834075 {
        private int f_71534602 = C_39394311.this.random.nextInt(140);

        public C_77446132() {
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK, Goal.C_33472295.JUMP));
        }

        @Override
        public boolean canStart() {
            return C_39394311.this.sidewaysSpeed == 0.0F && C_39394311.this.verticalSpeed == 0.0F && C_39394311.this.forwardSpeed == 0.0F
                ? this.m_97398941() || C_39394311.this.isSleeping()
                : false;
        }

        @Override
        public boolean shouldContinue() {
            return this.m_97398941();
        }

        private boolean m_97398941() {
            if (this.f_71534602 > 0) {
                this.f_71534602--;
                return false;
            } else {
                return C_39394311.this.world.isSunny() && this.m_98603026() && !this.m_39635856();
            }
        }

        @Override
        public void stop() {
            this.f_71534602 = C_39394311.this.random.nextInt(140);
            C_39394311.this.m_79817924();
        }

        @Override
        public void start() {
            C_39394311.this.m_10907762(false);
            C_39394311.this.m_68146568(false);
            C_39394311.this.m_16695670(false);
            C_39394311.this.setJumping(false);
            C_39394311.this.m_11045464(true);
            C_39394311.this.getNavigation().stop();
            C_39394311.this.getMovementControl().update(C_39394311.this.x, C_39394311.this.y, C_39394311.this.z, 0.0);
        }
    }

    class C_87784415 extends MeleeAttackGoal {
        public C_87784415(double d, boolean bl) {
            super(C_39394311.this, d, bl);
        }

        @Override
        protected void tryAttack(LivingEntity livingEntity, double d) {
            double e = this.getReach(livingEntity);
            if (d <= e && this.attackCooldown <= 0) {
                this.attackCooldown = 20;
                this.entity.tryDamage(livingEntity);
                C_39394311.this.playSound(SoundEvents.ENTITY_FOX_BITE, 1.0F, 1.0F);
            }
        }

        @Override
        public void start() {
            C_39394311.this.m_16695670(false);
            super.start();
        }

        @Override
        public boolean canStart() {
            return !C_39394311.this.m_51714212()
                && !C_39394311.this.isSleeping()
                && !C_39394311.this.m_58217862()
                && !C_39394311.this.m_38387856()
                && super.canStart();
        }
    }

    public class C_89452161 extends C_75188721 {
        @Override
        public boolean canStart() {
            if (!C_39394311.this.m_69183655()) {
                return false;
            }

            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            if (livingEntity != null && livingEntity.isAlive()) {
                if (livingEntity.getMovementDirection() != livingEntity.getHorizontalFacing()) {
                    return false;
                }

                boolean bl = C_39394311.m_64501812(C_39394311.this, livingEntity);
                if (!bl) {
                    C_39394311.this.getNavigation().findPath(livingEntity, 0);
                    C_39394311.this.m_68146568(false);
                    C_39394311.this.m_16695670(false);
                }

                return bl;
            } else {
                return false;
            }
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            if (livingEntity != null && livingEntity.isAlive()) {
                double d = C_39394311.this.m_94091929().y;
                return (!(d * d < 0.05F) || !(Math.abs(C_39394311.this.pitch) < 15.0F) || !C_39394311.this.onGround) && !C_39394311.this.m_38387856();
            } else {
                return false;
            }
        }

        @Override
        public boolean canStop() {
            return false;
        }

        @Override
        public void start() {
            C_39394311.this.setJumping(true);
            C_39394311.this.m_33003479(true);
            C_39394311.this.m_16695670(false);
            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            C_39394311.this.getLookControl().setLookatValues(livingEntity, 60.0F, 30.0F);
            Vec3d vec3d = new Vec3d(livingEntity.x - C_39394311.this.x, livingEntity.y - C_39394311.this.y, livingEntity.z - C_39394311.this.z).normalize();
            C_39394311.this.m_28162558(C_39394311.this.m_94091929().add(vec3d.x * 0.8, 0.9, vec3d.z * 0.8));
            C_39394311.this.getNavigation().stop();
        }

        @Override
        public void stop() {
            C_39394311.this.m_68146568(false);
            C_39394311.this.f_53575421 = 0.0F;
            C_39394311.this.f_06475240 = 0.0F;
            C_39394311.this.m_16695670(false);
            C_39394311.this.m_33003479(false);
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = C_39394311.this.getAttackTarget();
            if (livingEntity != null) {
                C_39394311.this.getLookControl().setLookatValues(livingEntity, 60.0F, 30.0F);
            }

            if (!C_39394311.this.m_38387856()) {
                Vec3d vec3d = C_39394311.this.m_94091929();
                if (vec3d.y * vec3d.y < 0.03F && C_39394311.this.pitch != 0.0F) {
                    C_39394311.this.pitch = this.m_94109508(C_39394311.this.pitch, 0.0F, 0.2F);
                } else {
                    double d = Math.sqrt(Entity.m_23572928(vec3d));
                    double e = Math.signum(-vec3d.y) * Math.acos(d / vec3d.length()) * 180.0F / (float)Math.PI;
                    C_39394311.this.pitch = (float)e;
                }
            }

            if (livingEntity != null && C_39394311.this.distanceTo(livingEntity) <= 2.0F) {
                C_39394311.this.tryDamage(livingEntity);
            } else if (C_39394311.this.pitch > 0.0F
                && C_39394311.this.onGround
                && (float)C_39394311.this.m_94091929().y != 0.0F
                && C_39394311.this.world.getBlockState(new BlockPos(C_39394311.this)).getBlock() == Blocks.SNOW_LAYER) {
                C_39394311.this.pitch = 60.0F;
                C_39394311.this.setAttackTarget(null);
                C_39394311.this.m_74017729(true);
            }
        }
    }

    abstract class C_93834075 extends Goal {
        private final C_33411697 f_74926802 = new C_33411697().m_19840068(12.0).m_64308598().m_83486930(C_39394311.this.new C_70899465());

        private C_93834075() {
        }

        protected boolean m_98603026() {
            BlockPos blockPos = new BlockPos(C_39394311.this);
            return !C_39394311.this.world.hasSkyAccess(blockPos) && C_39394311.this.m_52479375(blockPos) >= 0.0F;
        }

        protected boolean m_39635856() {
            return !C_39394311.this.world
                .m_20074467(LivingEntity.class, this.f_74926802, C_39394311.this, C_39394311.this.getShape().grown(12.0, 6.0, 12.0))
                .isEmpty();
        }
    }

    class C_94197101 extends Goal {
        int f_00619137;

        public C_94197101() {
            this.setControls(EnumSet.of(Goal.C_33472295.LOOK, Goal.C_33472295.JUMP, Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            return C_39394311.this.m_38387856();
        }

        @Override
        public boolean shouldContinue() {
            return this.canStart() && this.f_00619137 > 0;
        }

        @Override
        public void start() {
            this.f_00619137 = 40;
        }

        @Override
        public void stop() {
            C_39394311.this.m_74017729(false);
        }

        @Override
        public void tick() {
            this.f_00619137--;
        }
    }

    class C_95215426 extends ActiveTargetGoal<LivingEntity> {
        @Nullable
        private LivingEntity f_88374482;
        private LivingEntity f_65192964;
        private int f_68071096;

        public C_95215426(Class<LivingEntity> class_, boolean bl, boolean bl2, Predicate<LivingEntity> predicate) {
            super(C_39394311.this, class_, 10, bl, bl2, predicate);
        }

        @Override
        public boolean canStart() {
            if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
                return false;
            }

            for (UUID uUID : C_39394311.this.m_63401725()) {
                if (uUID != null && C_39394311.this.world instanceof ServerWorld) {
                    Entity entity = ((ServerWorld)C_39394311.this.world).getEntity(uUID);
                    if (entity instanceof LivingEntity) {
                        LivingEntity livingEntity = (LivingEntity)entity;
                        this.f_65192964 = livingEntity;
                        this.f_88374482 = livingEntity.getAttacker();
                        int i = livingEntity.getLastAttackedTime();
                        return i != this.f_68071096 && this.canTarget(this.f_88374482, C_33411697.f_36661685);
                    }
                }
            }

            return false;
        }

        @Override
        public void start() {
            C_39394311.this.setAttackTarget(this.f_88374482);
            this.target = this.f_88374482;
            if (this.f_65192964 != null) {
                this.f_68071096 = this.f_65192964.getLastAttackedTime();
            }

            C_39394311.this.playSound(SoundEvents.ENTITY_FOX_AGGRO, 1.0F, 1.0F);
            C_39394311.this.m_84406137(true);
            C_39394311.this.m_45195199();
            super.start();
        }
    }

    class C_96921829 extends Goal {
        public C_96921829() {
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            if (!C_39394311.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                return false;
            }

            if (C_39394311.this.getAttackTarget() != null || C_39394311.this.getAttacker() != null) {
                return false;
            }

            if (!C_39394311.this.m_89334314()) {
                return false;
            }

            if (C_39394311.this.getRandom().nextInt(10) != 0) {
                return false;
            }

            List<ItemEntity> list = C_39394311.this.world.m_07436051(ItemEntity.class, C_39394311.this.getShape().grown(8.0, 8.0, 8.0), C_39394311.f_24608389);
            return !list.isEmpty() && C_39394311.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty();
        }

        @Override
        public void tick() {
            List<ItemEntity> list = C_39394311.this.world.m_07436051(ItemEntity.class, C_39394311.this.getShape().grown(8.0, 8.0, 8.0), C_39394311.f_24608389);
            ItemStack itemStack = C_39394311.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (itemStack.isEmpty() && !list.isEmpty()) {
                C_39394311.this.getNavigation().moveTo(list.get(0), 1.2F);
            }
        }

        @Override
        public void start() {
            List<ItemEntity> list = C_39394311.this.world.m_07436051(ItemEntity.class, C_39394311.this.getShape().grown(8.0, 8.0, 8.0), C_39394311.f_24608389);
            if (!list.isEmpty()) {
                C_39394311.this.getNavigation().moveTo(list.get(0), 1.2F);
            }
        }
    }
}

