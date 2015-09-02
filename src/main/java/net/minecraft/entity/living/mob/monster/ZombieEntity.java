package net.minecraft.entity.living.mob.monster;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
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
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class ZombieEntity extends MonsterEntity {
    protected static final EntityAttribute REINFORCEMENTS_ATTRIBUTE = new RangedEntityAttribute(null, "zombie.spawnReinforcements", 0.0, 0.0, 1.0)
        .setDisplayName("Spawn Reinforcements Chance");
    private static final UUID BABY_SPEED_ID = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
    private static final AttributeModifier BABY_SPEED_BOOST_MODIFIER = new AttributeModifier(BABY_SPEED_ID, "Baby speed boost", 0.5, 1);
    private static final DataAttribute<Boolean> BABY = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> TYPE = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> CONVERTING = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> AGGRESSIVE = SyncedData.registerSerializer(ZombieEntity.class, DataSerializers.BOOLEAN);
    private final BreakDoorGoal breakDoorGoal = new BreakDoorGoal(this);
    private int ticksUntilConversion;
    private boolean canBreakDoors = false;
    private float zombieWidth = -1.0F;
    private float zombieHeight;

    public ZombieEntity(World world) {
        super(world);
        this.setSize(0.6F, 1.95F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, PlayerEntity.class, 1.0, false));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.initMoveGoals();
    }

    protected void initMoveGoals() {
        this.goalSelector.addGoal(4, new ZombieAttackGoal(this, VillagerEntity.class, 1.0, true));
        this.goalSelector.addGoal(4, new ZombieAttackGoal(this, IronGolemEntity.class, 1.0, true));
        this.goalSelector.addGoal(6, new WanderThroughVillageAtNightGoal(this, 1.0, false));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, ZombiePigmanEntity.class));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, false));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(35.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(3.0);
        this.getAttributes().register(REINFORCEMENTS_ATTRIBUTE).setBase(this.random.nextDouble() * 0.1F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(BABY, false);
        this.getSyncedData().register(TYPE, 0);
        this.getSyncedData().register(CONVERTING, false);
        this.getSyncedData().register(AGGRESSIVE, false);
    }

    public void setAggressive(boolean bl) {
        this.getSyncedData().set(AGGRESSIVE, bl);
    }

    @Environment(EnvType.CLIENT)
    public boolean isAggressive() {
        return this.getSyncedData().get(AGGRESSIVE);
    }

    @Override
    public int getArmorProtection() {
        int i = super.getArmorProtection() + 2;
        if (i > 20) {
            i = 20;
        }

        return i;
    }

    public boolean canBreakDoors() {
        return this.canBreakDoors;
    }

    public void setCanBreakDoors(boolean bl) {
        if (this.canBreakDoors != bl) {
            this.canBreakDoors = bl;
            ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(bl);
            if (bl) {
                this.goalSelector.addGoal(1, this.breakDoorGoal);
            } else {
                this.goalSelector.removeGoal(this.breakDoorGoal);
            }
        }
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

    public boolean isVillager() {
        return this.getSyncedData().get(TYPE) > 0;
    }

    public int getProfession() {
        return this.getSyncedData().get(TYPE) - 1;
    }

    public void setType(int i) {
        this.getSyncedData().set(TYPE, i + 1);
    }

    public void m_85365071() {
        this.getSyncedData().set(TYPE, 0);
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (dataAttribute == BABY) {
            this.updateDimensions(this.isBaby());
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public void mobTick() {
        if (this.world.isSunny() && !this.world.isClient && !this.isBaby()) {
            float f = this.getBrightness(1.0F);
            BlockPos blockPos = new BlockPos(this.x, Math.round(this.y), this.z);
            if (f > 0.5F && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.world.hasSkyAccess(blockPos)) {
                boolean bl = true;
                ItemStack itemStack = this.getEquipment(EquipmentSlot.HEAD);
                if (itemStack != null) {
                    if (itemStack.isDamageable()) {
                        itemStack.setDamage(itemStack.getDamage() + this.random.nextInt(2));
                        if (itemStack.getDamage() >= itemStack.getMaxDamage()) {
                            this.onBrokenItem(itemStack);
                            this.setEquipment(EquipmentSlot.HEAD, null);
                        }
                    }

                    bl = false;
                }

                if (bl) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.isRiding() && this.getAttackTarget() != null && this.vehicle instanceof ChickenEntity) {
            ((MobEntity)this.vehicle).getNavigation().moveAlong(this.getNavigation().getPath(), 1.5);
        }

        super.mobTick();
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
                && this.random.nextFloat() < this.getAttribute(REINFORCEMENTS_ATTRIBUTE).get()) {
                int i = MathHelper.floor(this.x);
                int j = MathHelper.floor(this.y);
                int k = MathHelper.floor(this.z);
                ZombieEntity zombieEntity = new ZombieEntity(this.world);

                for (int l = 0; l < 50; l++) {
                    int m = i + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int n = j + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    int o = k + MathHelper.nextInt(this.random, 7, 40) * MathHelper.nextInt(this.random, -1, 1);
                    if (World.hasSolidTop(this.world, new BlockPos(m, n - 1, o)) && this.world.getRawBrightness(new BlockPos(m, n, o)) < 10) {
                        zombieEntity.setPosition(m, n, o);
                        if (!this.world.isPlayerWithinRange(m, n, o, 7.0)
                            && this.world.isUnobstructed(zombieEntity.getShape(), zombieEntity)
                            && this.world.getCollisions(zombieEntity, zombieEntity.getShape()).isEmpty()
                            && !this.world.containsLiquid(zombieEntity.getShape())) {
                            this.world.addEntity(zombieEntity);
                            zombieEntity.setAttackTarget(livingEntity);
                            zombieEntity.initialize(this.world.getLocalDifficulty(new BlockPos(zombieEntity)), null);
                            this.getAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Zombie reinforcement caller charge", -0.05F, 0));
                            zombieEntity.getAttribute(REINFORCEMENTS_ATTRIBUTE)
                                .addModifier(new AttributeModifier("Zombie reinforcement callee charge", -0.05F, 0));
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
    public void tick() {
        if (!this.world.isClient && this.isConverting()) {
            int i = this.getTicksUntilConversionDecrement();
            this.ticksUntilConversion -= i;
            if (this.ticksUntilConversion <= 0) {
                this.convertToVillager();
            }
        }

        super.tick();
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = super.tryDamage(entity);
        if (bl) {
            int i = this.world.getDifficulty().getId();
            if (this.getItemInMainHand() == null && this.isOnFire() && this.random.nextFloat() < i * 0.3F) {
                entity.setOnFireFor(2 * i);
            }
        }

        return bl;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.zombie.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombie.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombie.death";
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound("mob.zombie.step", 0.15F, 1.0F);
    }

    @Override
    protected Item getDropItem() {
        return Items.ROTTEN_FLESH;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected void dropRareItem() {
        switch (this.random.nextInt(3)) {
            case 0:
                this.dropItem(Items.IRON_INGOT, 1);
                break;
            case 1:
                this.dropItem(Items.CARROT, 1);
                break;
            case 2:
                this.dropItem(Items.POTATO, 1);
        }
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

        if (this.isVillager()) {
            nbtCompound.putBoolean("IsVillager", true);
            nbtCompound.putInt("VillagerProfession", this.getProfession());
        }

        nbtCompound.putInt("ConversionTime", this.isConverting() ? this.ticksUntilConversion : -1);
        nbtCompound.putBoolean("CanBreakDoors", this.canBreakDoors());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.getBoolean("IsBaby")) {
            this.setBaby(true);
        }

        if (nbtCompound.getBoolean("IsVillager")) {
            if (nbtCompound.contains("VillagerProfession", 99)) {
                this.setType(nbtCompound.getInt("VillagerProfession"));
            } else {
                this.setType(this.world.random.nextInt(5));
            }
        }

        if (nbtCompound.contains("ConversionTime", 99) && nbtCompound.getInt("ConversionTime") > -1) {
            this.setConversionTime(nbtCompound.getInt("ConversionTime"));
        }

        this.setCanBreakDoors(nbtCompound.getBoolean("CanBreakDoors"));
    }

    @Override
    public void onKill(LivingEntity livingEntity) {
        super.onKill(livingEntity);
        if ((this.world.getDifficulty() == Difficulty.NORMAL || this.world.getDifficulty() == Difficulty.HARD) && livingEntity instanceof VillagerEntity) {
            if (this.world.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
                return;
            }

            VillagerEntity villagerEntity = (VillagerEntity)livingEntity;
            ZombieEntity zombieEntity = new ZombieEntity(this.world);
            zombieEntity.copyPositionAndRotationFrom(livingEntity);
            this.world.removeEntity(livingEntity);
            zombieEntity.initialize(this.world.getLocalDifficulty(new BlockPos(zombieEntity)), null);
            zombieEntity.setType(villagerEntity.getProfession());
            if (livingEntity.isBaby()) {
                zombieEntity.setBaby(true);
            }

            zombieEntity.setNoAi(villagerEntity.isNoAi());
            if (villagerEntity.hasCustomName()) {
                zombieEntity.setCustomName(villagerEntity.getCustomName());
                zombieEntity.setCustomNameVisible(villagerEntity.isCustomNameVisible());
            }

            this.world.addEntity(zombieEntity);
            this.world.doEvent(null, 1016, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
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

    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, EntityData entityData) {
        entityData = super.initialize(localDifficulty, entityData);
        float f = localDifficulty.getMultiplier();
        this.setCanPickupLoot(this.random.nextFloat() < 0.55F * f);
        if (entityData == null) {
            entityData = new ZombieEntity.Data(this.world.random.nextFloat() < 0.05F, this.world.random.nextFloat() < 0.05F);
        }

        if (entityData instanceof ZombieEntity.Data) {
            ZombieEntity.Data data = (ZombieEntity.Data)entityData;
            if (data.villager) {
                this.setType(this.random.nextInt(5));
            }

            if (data.baby) {
                this.setBaby(true);
                if (this.world.random.nextFloat() < 0.05) {
                    List<ChickenEntity> list = this.world.getEntitiesOfType(ChickenEntity.class, this.getShape().grown(5.0, 3.0, 5.0), EntityFilter.NOT_RIDING);
                    if (!list.isEmpty()) {
                        ChickenEntity chickenEntity = list.get(0);
                        chickenEntity.setHasJockey(true);
                        this.startRiding(chickenEntity);
                    }
                } else if (this.world.random.nextFloat() < 0.05) {
                    ChickenEntity chickenEntity2 = new ChickenEntity(this.world);
                    chickenEntity2.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                    chickenEntity2.initialize(localDifficulty, null);
                    chickenEntity2.setHasJockey(true);
                    this.world.addEntity(chickenEntity2);
                    this.startRiding(chickenEntity2);
                }
            }
        }

        this.setCanBreakDoors(this.random.nextFloat() < f * 0.1F);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        if (this.getEquipment(EquipmentSlot.HEAD) == null) {
            Calendar calendar = this.world.getCalendar();
            if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setEquipment(EquipmentSlot.HEAD, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.LIT_PUMPKIN : Blocks.PUMPKIN));
                this.armorDropChances[EquipmentSlot.HEAD.getId()] = 0.0F;
            }
        }

        this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).addModifier(new AttributeModifier("Random spawn bonus", this.random.nextDouble() * 0.05F, 0));
        double d = this.random.nextDouble() * 1.5 * f;
        if (d > 1.0) {
            this.getAttribute(EntityAttributes.FOLLOW_RANGE).addModifier(new AttributeModifier("Random zombie-spawn bonus", d, 2));
        }

        if (this.random.nextFloat() < f * 0.05F) {
            this.getAttribute(REINFORCEMENTS_ATTRIBUTE).addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 0.25 + 0.5, 0));
            this.getAttribute(EntityAttributes.MAX_HEALTH).addModifier(new AttributeModifier("Leader zombie bonus", this.random.nextDouble() * 3.0 + 1.0, 2));
            this.setCanBreakDoors(true);
        }

        return entityData;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand, ItemStack itemStack) {
        if (itemStack != null
            && itemStack.getItem() == Items.GOLDEN_APPLE
            && itemStack.getMetadata() == 0
            && this.isVillager()
            && this.hasStatusEffect(StatusEffects.WEAKNESS)) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            if (!this.world.isClient) {
                this.setConversionTime(this.random.nextInt(2401) + 3600);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void setConversionTime(int i) {
        this.ticksUntilConversion = i;
        this.getSyncedData().set(CONVERTING, true);
        this.removeStatusEffect(StatusEffects.WEAKNESS);
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, i, Math.min(this.world.getDifficulty().getId() - 1, 0)));
        this.world.doEntityEvent(this, (byte)16);
    }

    @Override
    protected boolean canDespawn() {
        return !this.isConverting();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 16) {
            if (!this.isSilent()) {
                this.world
                    .playSound(
                        this.x + 0.5,
                        this.y + 0.5,
                        this.z + 0.5,
                        "mob.zombie.remedy",
                        1.0F + this.random.nextFloat(),
                        this.random.nextFloat() * 0.7F + 0.3F,
                        false
                    );
            }
        } else {
            super.doEvent(b);
        }
    }

    public boolean isConverting() {
        return this.getSyncedData().get(CONVERTING);
    }

    protected void convertToVillager() {
        VillagerEntity villagerEntity = new VillagerEntity(this.world);
        villagerEntity.copyPositionAndRotationFrom(this);
        villagerEntity.initialize(this.world.getLocalDifficulty(new BlockPos(villagerEntity)), null);
        villagerEntity.setConvertedZombie();
        if (this.isBaby()) {
            villagerEntity.setBreedingAge(-24000);
        }

        this.world.removeEntity(this);
        villagerEntity.setNoAi(this.isNoAi());
        villagerEntity.setProfession(this.getProfession());
        if (this.hasCustomName()) {
            villagerEntity.setCustomName(this.getCustomName());
            villagerEntity.setCustomNameVisible(this.isCustomNameVisible());
        }

        this.world.addEntity(villagerEntity);
        villagerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0));
        this.world.doEvent(null, 1017, new BlockPos((int)this.x, (int)this.y, (int)this.z), 0);
    }

    protected int getTicksUntilConversionDecrement() {
        int i = 1;
        if (this.random.nextFloat() < 0.01F) {
            int j = 0;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = (int)this.x - 4; k < (int)this.x + 4 && j < 14; k++) {
                for (int l = (int)this.y - 4; l < (int)this.y + 4 && j < 14; l++) {
                    for (int m = (int)this.z - 4; m < (int)this.z + 4 && j < 14; m++) {
                        Block block = this.world.getBlockState(mutable.set(k, l, m)).getBlock();
                        if (block == Blocks.IRON_BARS || block == Blocks.BED) {
                            if (this.random.nextFloat() < 0.3F) {
                                i++;
                            }

                            j++;
                        }
                    }
                }
            }
        }

        return i;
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
        return this.isBaby() ? 0.0 : -0.35;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (damageSource.getAttacker() instanceof CreeperEntity
            && !(this instanceof ZombiePigmanEntity)
            && ((CreeperEntity)damageSource.getAttacker()).isCharged()
            && ((CreeperEntity)damageSource.getAttacker()).shouldDropMobHead()) {
            ((CreeperEntity)damageSource.getAttacker()).addMobHeadDrop();
            this.dropItem(new ItemStack(Items.SKULL, 1, 2), 0.0F);
        }
    }

    class Data implements EntityData {
        public boolean baby = false;
        public boolean villager = false;

        private Data(boolean bl, boolean bl2) {
            this.baby = bl;
            this.villager = bl2;
        }
    }
}

