package net.minecraft.entity.living.mob.monster;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.StepAndDestroyBlockGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class ZombieEntity extends MonsterEntity {
    protected static final EntityAttribute REINFORCEMENTS_ATTRIBUTE = new RangedEntityAttribute(null, "zombie.spawnReinforcements", 0.0, 0.0, 1.0)
        .setDisplayName("Spawn Reinforcements Chance");
    private static final UUID BABY_SPEED_ID = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
    private static final AttributeModifier BABY_SPEED_BOOST_MODIFIER = new AttributeModifier(
        BABY_SPEED_ID, "Baby speed boost", 0.5, AttributeModifier.C_61314145.MULTIPLY_BASE
    );
    private static final DataAttribute<Boolean> BABY = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> TYPE = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> AGGRESSIVE = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> CONVERTING_IN_WATER = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.BOOLEAN);
    private final BreakDoorGoal breakDoorGoal = new BreakDoorGoal(this);
    private boolean canBreakDoors;
    private int inWaterTime;
    private int ticksUntilWaterConversion;
    private float zombieWidth = -1.0F;
    private float zombieHeight;

    public ZombieEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.setSize(0.6F, 1.95F);
    }

    public ZombieEntity(World world) {
        this(EntityType.ZOMBIE, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(4, new ZombieEntity.DestroyEggGoal(Blocks.TURTLE_EGG, this, 1.0, 3));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.initMoveGoals();
    }

    protected void initMoveGoals() {
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(6, new WanderThroughVillageAtNightGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.targetSelector.addGoal(1, new RevengeGoal(this).m_30474081(ZombiePigmanEntity.class));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, false));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(5, new ActiveTargetGoal<>(this, TurtleEntity.class, 10, true, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(35.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(3.0);
        this.getAttribute(EntityAttributes.ARMOR).setBase(2.0);
        this.getAttributes().register(REINFORCEMENTS_ATTRIBUTE).setBase(this.random.nextDouble() * 0.1F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(BABY, false);
        this.getSyncedData().register(TYPE, 0);
        this.getSyncedData().register(AGGRESSIVE, false);
        this.getSyncedData().register(CONVERTING_IN_WATER, false);
    }

    public boolean isConvertingInWater() {
        return this.getSyncedData().get(CONVERTING_IN_WATER);
    }

    public void setAggressive(boolean bl) {
        this.getSyncedData().set(AGGRESSIVE, bl);
    }

    @Environment(EnvType.CLIENT)
    public boolean isAggressive() {
        return this.getSyncedData().get(AGGRESSIVE);
    }

    public boolean canBreakDoors() {
        return this.canBreakDoors;
    }

    public void setCanBreakDoors(boolean bl) {
        if (this.shouldBreakDoors()) {
            if (this.canBreakDoors != bl) {
                this.canBreakDoors = bl;
                ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(bl);
                if (bl) {
                    this.goalSelector.addGoal(1, this.breakDoorGoal);
                } else {
                    this.goalSelector.removeGoal(this.breakDoorGoal);
                }
            }
        } else if (this.canBreakDoors) {
            this.goalSelector.removeGoal(this.breakDoorGoal);
            this.canBreakDoors = false;
        }
    }

    protected boolean shouldBreakDoors() {
        return true;
    }

    @Override
    public boolean isBaby() {
        return this.getSyncedData().get(BABY);
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        if (this.isBaby()) {
            this.xpDrop = (int)(this.xpDrop * 2.5F);
        }

        return super.getXpDrop(playerEntity);
    }

    public void setBaby(boolean bl) {
        this.getSyncedData().set(BABY, bl);
        if (this.world != null && !this.world.isClient) {
            EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            entityAttributeInstance.removeModifier(BABY_SPEED_BOOST_MODIFIER);
            if (bl) {
                entityAttributeInstance.addModifier(BABY_SPEED_BOOST_MODIFIER);
            }
        }

        this.updateDimensions(bl);
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (BABY.equals(dataAttribute)) {
            this.updateDimensions(this.isBaby());
        }

        super.onDataValueChanged(dataAttribute);
    }

    protected boolean canConvertInWater() {
        return true;
    }

    @Override
    public void tick() {
        if (!this.world.isClient) {
            if (this.isConvertingInWater()) {
                this.ticksUntilWaterConversion--;
                if (this.ticksUntilWaterConversion < 0) {
                    this.convertInWater();
                }
            } else if (this.canConvertInWater()) {
                if (this.isSubmergedIn(FluidTags.WATER)) {
                    this.inWaterTime++;
                    if (this.inWaterTime >= 600) {
                        this.setTicksUntilWaterConversion(300);
                    }
                } else {
                    this.inWaterTime = -1;
                }
            }
        }

        super.tick();
    }

    @Override
    public void mobTick() {
        boolean bl = this.shouldBurnInDaylight() && this.isAffectedByDaylight();
        if (bl) {
            ItemStack itemStack = this.getEquipment(EquipmentSlot.HEAD);
            if (!itemStack.isEmpty()) {
                if (itemStack.isDamageable()) {
                    itemStack.setDamage(itemStack.getDamage() + this.random.nextInt(2));
                    if (itemStack.getDamage() >= itemStack.getMaxDamage()) {
                        this.onBrokenItem(itemStack);
                        this.setEquipment(EquipmentSlot.HEAD, ItemStack.EMPTY);
                    }
                }

                bl = false;
            }

            if (bl) {
                this.setOnFireFor(8);
            }
        }

        super.mobTick();
    }

    private void setTicksUntilWaterConversion(int i) {
        this.ticksUntilWaterConversion = i;
        this.getSyncedData().set(CONVERTING_IN_WATER, true);
    }

    protected void convertInWater() {
        this.convertTo(new DrownedEntity(this.world));
        this.world.doEvent(null, 1040, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
    }

    protected void convertTo(ZombieEntity zombieEntity) {
        if (!this.world.isClient && !this.removed) {
            zombieEntity.copyPositionAndRotationFrom(this);
            zombieEntity.copy(this.canPickupLoot(), this.canBreakDoors(), this.isBaby(), this.isNoAi());

            for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                ItemStack itemStack = this.getEquipment(equipmentSlot);
                if (!itemStack.isEmpty()) {
                    zombieEntity.setEquipment(equipmentSlot, itemStack);
                    zombieEntity.setInventoryDropChances(equipmentSlot, this.m_77872251(equipmentSlot));
                }
            }

            if (this.hasCustomName()) {
                zombieEntity.setCustomName(this.getCustomName());
                zombieEntity.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(zombieEntity);
            this.remove();
        }
    }

    protected boolean shouldBurnInDaylight() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (super.takeDamage(damageSource, f)) {
            LivingEntity livingEntity = this.getAttackTarget();
            if (livingEntity == null && damageSource.getAttacker() instanceof LivingEntity) {
                livingEntity = (LivingEntity)damageSource.getAttacker();
            }

            if (livingEntity != null
                && this.world.getDifficulty() == Difficulty.HARD
                && this.random.nextFloat() < this.getAttribute(REINFORCEMENTS_ATTRIBUTE).get()
                && this.world.getGameRules().getBoolean("doMobSpawning")) {
                int i = MathHelper.floor(this.x);
                int j = MathHelper.floor(this.y);
                int k = MathHelper.floor(this.z);
                ZombieEntity zombieEntity = new ZombieEntity(this.world);

                for (int l = 0; l < 50; l++) {
                    int m = i + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int n = j + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int o = k + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    if (this.world.getBlockState(new BlockPos(m, n - 1, o)).isFullBlock() && this.world.getRawBrightness(new BlockPos(m, n, o)) < 10) {
                        zombieEntity.setPosition(m, n, o);
                        if (!this.world.isPlayerWithinRange(m, n, o, 7.0)
                            && this.world.isUnobstructed(zombieEntity, zombieEntity.getShape())
                            && this.world.hasNoCollisions(zombieEntity, zombieEntity.getShape())
                            && !this.world.containsFluid(zombieEntity.getShape())) {
                            this.world.addEntity(zombieEntity);
                            zombieEntity.setAttackTarget(livingEntity);
                            zombieEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(zombieEntity)), C_31453009.REINFORCEMENT, null, null);
                            this.getAttribute(REINFORCEMENTS_ATTRIBUTE)
                                .addModifier(new AttributeModifier("Zombie reinforcement caller charge", -0.05F, AttributeModifier.C_61314145.ADDITION));
                            zombieEntity.getAttribute(REINFORCEMENTS_ATTRIBUTE)
                                .addModifier(new AttributeModifier("Zombie reinforcement callee charge", -0.05F, AttributeModifier.C_61314145.ADDITION));
                            break;
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = super.tryDamage(entity);
        if (bl) {
            float f = this.world.getLocalDifficulty(new BlockPos(this)).get();
            if (this.getItemInMainHand().isEmpty() && this.isOnFire() && this.random.nextFloat() < f * 0.3F) {
                entity.setOnFireFor(2 * (int)f);
            }
        }

        return bl;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ZOMBIE_DEATH;
    }

    protected SoundEvent getWalkingSound() {
        return SoundEvents.ENTITY_ZOMBIE_STEP;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(this.getWalkingSound(), 0.15F, 1.0F);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ZOMBIE;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        super.addRandomEquipment(localDifficulty);
        if (this.random.nextFloat() < (this.world.getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
            int i = this.random.nextInt(3);
            if (i == 0) {
                this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            } else {
                this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_SHOVEL));
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.isBaby()) {
            nbtCompound.putBoolean("IsBaby", true);
        }

        nbtCompound.putBoolean("CanBreakDoors", this.canBreakDoors());
        nbtCompound.putInt("InWaterTime", this.isInWater() ? this.inWaterTime : -1);
        nbtCompound.putInt("DrownedConversionTime", this.isConvertingInWater() ? this.ticksUntilWaterConversion : -1);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.getBoolean("IsBaby")) {
            this.setBaby(true);
        }

        this.setCanBreakDoors(nbtCompound.getBoolean("CanBreakDoors"));
        this.inWaterTime = nbtCompound.getInt("InWaterTime");
        if (nbtCompound.contains("DrownedConversionTime", 99) && nbtCompound.getInt("DrownedConversionTime") > -1) {
            this.setTicksUntilWaterConversion(nbtCompound.getInt("DrownedConversionTime"));
        }
    }

    @Override
    public void onKill(LivingEntity livingEntity) {
        super.onKill(livingEntity);
        if ((this.world.getDifficulty() == Difficulty.NORMAL || this.world.getDifficulty() == Difficulty.HARD) && livingEntity instanceof VillagerEntity) {
            if (this.world.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
                return;
            }

            VillagerEntity villagerEntity = (VillagerEntity)livingEntity;
            ZombieVillagerEntity zombieVillagerEntity = new ZombieVillagerEntity(this.world);
            zombieVillagerEntity.copyPositionAndRotationFrom(villagerEntity);
            this.world.removeEntity(villagerEntity);
            zombieVillagerEntity.initialize(
                this.world, this.world.getLocalDifficulty(new BlockPos(zombieVillagerEntity)), C_31453009.CONVERSION, new ZombieEntity.Data(false), null
            );
            zombieVillagerEntity.setProfession(villagerEntity.getProfession());
            zombieVillagerEntity.setBaby(villagerEntity.isBaby());
            zombieVillagerEntity.setNoAi(villagerEntity.isNoAi());
            if (villagerEntity.hasCustomName()) {
                zombieVillagerEntity.setCustomName(villagerEntity.getCustomName());
                zombieVillagerEntity.setCustomNameVisible(villagerEntity.isCustomNameVisible());
            }

            this.world.addEntity(zombieVillagerEntity);
            this.world.doEvent(null, 1026, new BlockPos(this), 0);
        }
    }

    @Override
    public float getEyeHeight() {
        float f = 1.74F;
        if (this.isBaby()) {
            f = (float)(f - 0.81);
        }

        return f;
    }

    @Override
    protected boolean canHoldItem(ItemStack itemStack) {
        return itemStack.getItem() == Items.EGG && this.isBaby() && this.isRiding() ? false : super.canHoldItem(itemStack);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        float f = localDifficulty.getMultiplier();
        this.setCanPickupLoot(this.random.nextFloat() < 0.55F * f);
        if (entityData == null) {
            entityData = new ZombieEntity.Data(worldAccess.getRandom().nextFloat() < 0.05F);
        }

        if (entityData instanceof ZombieEntity.Data) {
            ZombieEntity.Data data = (ZombieEntity.Data)entityData;
            if (data.baby) {
                this.setBaby(true);
                if (worldAccess.getRandom().nextFloat() < 0.05) {
                    List<ChickenEntity> list = worldAccess.getEntities(ChickenEntity.class, this.getShape().grown(5.0, 3.0, 5.0), EntityFilter.NOT_RIDING);
                    if (!list.isEmpty()) {
                        ChickenEntity chickenEntity = list.get(0);
                        chickenEntity.setHasJockey(true);
                        this.startRiding(chickenEntity);
                    }
                } else if (worldAccess.getRandom().nextFloat() < 0.05) {
                    ChickenEntity chickenEntity2 = new ChickenEntity(this.world);
                    chickenEntity2.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    chickenEntity2.initialize(worldAccess, localDifficulty, C_31453009.JOCKEY, null, null);
                    chickenEntity2.setHasJockey(true);
                    worldAccess.addEntity(chickenEntity2);
                    this.startRiding(chickenEntity2);
                }
            }

            this.setCanBreakDoors(this.shouldBreakDoors() && this.random.nextFloat() < f * 0.1F);
            this.addRandomEquipment(localDifficulty);
            this.enchantEquipment(localDifficulty);
        }

        if (this.getEquipment(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localDate = LocalDate.now();
            int i = localDate.get(ChronoField.DAY_OF_MONTH);
            int j = localDate.get(ChronoField.MONTH_OF_YEAR);
            if (j == 10 && i == 31 && this.random.nextFloat() < 0.25F) {
                this.setEquipment(EquipmentSlot.HEAD, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.LIT_PUMPKIN : Blocks.CARVED_PUMPKIN));
                this.armorDropChances[EquipmentSlot.HEAD.getId()] = 0.0F;
            }
        }

        this.applyAttributeModifiers(f);
        return entityData;
    }

    protected void copy(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        this.setCanPickupLoot(bl);
        this.setCanBreakDoors(this.shouldBreakDoors() && bl2);
        this.applyAttributeModifiers(this.world.getLocalDifficulty(new BlockPos(this)).getMultiplier());
        this.setBaby(bl3);
        this.setNoAi(bl4);
    }

    protected void applyAttributeModifiers(float f) {
        this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE)
            .addModifier(new AttributeModifier("Random spawn bonus", this.random.nextDouble() * 0.05F, AttributeModifier.C_61314145.ADDITION));
        double d = this.random.nextDouble() * 1.5 * f;
        if (d > 1.0) {
            this.getAttribute(EntityAttributes.FOLLOW_RANGE)
                .addModifier(new AttributeModifier("Random zombie-spawn bonus", d, AttributeModifier.C_61314145.MULTIPLY_TOTAL));
        }

        if (this.random.nextFloat() < f * 0.05F) {
            this.getAttribute(REINFORCEMENTS_ATTRIBUTE)
                .addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 0.25 + 0.5, AttributeModifier.C_61314145.ADDITION));
            this.getAttribute(EntityAttributes.MAX_HEALTH)
                .addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 3.0 + 1.0, AttributeModifier.C_61314145.MULTIPLY_TOTAL));
            this.setCanBreakDoors(this.shouldBreakDoors());
        }
    }

    public void updateDimensions(boolean bl) {
        this.setDimensions(bl ? 0.5F : 1.0F);
    }

    @Override
    protected final void setSize(float f, float g) {
        boolean bl = this.zombieWidth > 0.0F && this.zombieHeight > 0.0F;
        this.zombieWidth = f;
        this.zombieHeight = g;
        if (!bl) {
            this.setDimensions(1.0F);
        }
    }

    protected final void setDimensions(float f) {
        super.setSize(this.zombieWidth * f, this.zombieHeight * f);
    }

    @Override
    public double getRideHeight() {
        return this.isBaby() ? 0.0 : -0.45;
    }

    @Override
    protected void dropEquipment(DamageSource damageSource, int i, boolean bl) {
        super.dropEquipment(damageSource, i, bl);
        Entity entity = damageSource.getAttacker();
        if (entity instanceof CreeperEntity) {
            CreeperEntity creeperEntity = (CreeperEntity)entity;
            if (creeperEntity.shouldDropMobHead()) {
                creeperEntity.addMobHeadDrop();
                ItemStack itemStack = this.getSkull();
                if (!itemStack.isEmpty()) {
                    this.dropItem(itemStack);
                }
            }
        }
    }

    protected ItemStack getSkull() {
        return new ItemStack(Items.ZOMBIE_HEAD);
    }

    public class Data implements EntityData {
        public boolean baby;

        private Data(boolean bl) {
            this.baby = bl;
        }
    }

    class DestroyEggGoal extends StepAndDestroyBlockGoal {
        DestroyEggGoal(Block block, PathFinderMobEntity pathFinderMobEntity, double d, int i) {
            super(block, pathFinderMobEntity, d, i);
        }

        @Override
        public void tickStepping(WorldAccess worldAccess, BlockPos blockPos) {
            worldAccess.playSound(
                null, blockPos, SoundEvents.ENTITY_ZOMBIE_DESTROY_EGG, SoundCategory.MOBS, 0.5F, 0.9F + ZombieEntity.this.random.nextFloat() * 0.2F
            );
        }

        @Override
        public void onDestroyBlock(World world, BlockPos blockPos) {
            world.playSound(null, blockPos, SoundEvents.ENTITY_TURTLE_EGG_BREAK, SoundCategory.BLOCKS, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
        }

        @Override
        public double getDesiredDistanceToTarget() {
            return 1.3;
        }
    }
}

