package net.minecraft.entity.living.mob.monster;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.BowAttackGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SkeletonEntity extends MonsterEntity implements RangedAttackMob {
    private static final DataAttribute<Integer> TYPE = SyncedData.registerSerializer(SkeletonEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> AGGRESSIVE = SyncedData.registerSerializer(SkeletonEntity.class, DataSerializers.BOOLEAN);
    private final BowAttackGoal rangeAttackGoal = new BowAttackGoal(this, 1.0, 20, 15.0F);
    private final MeleeAttackGoal meleeAttackGoal = new MeleeAttackGoal(this, PlayerEntity.class, 1.2, false) {
        @Override
        public void stop() {
            super.stop();
            SkeletonEntity.this.setAggressive(false);
        }

        @Override
        public void start() {
            super.start();
            SkeletonEntity.this.setAggressive(true);
        }
    };

    public SkeletonEntity(World world) {
        super(world);
        this.updateAttackType();
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new AvoidSunlightGoal(this));
        this.goalSelector.addGoal(3, new EscapeSunlightGoal(this, 1.0));
        this.goalSelector.addGoal(3, new FleeEntityGoal<>(this, WolfEntity.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(TYPE, 0);
        this.syncedData.register(AGGRESSIVE, false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_SKELETON_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean tryDamage(Entity entity) {
        if (super.tryDamage(entity)) {
            if (this.getType() == 1 && entity instanceof LivingEntity) {
                ((LivingEntity)entity).addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 200));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void mobTick() {
        if (this.world.isSunny() && !this.world.isClient) {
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

        if (this.world.isClient) {
            this.onTypeChanged(this.getType());
        }

        super.mobTick();
    }

    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getMount() instanceof PathFinderMobEntity) {
            PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)this.getMount();
            this.bodyYaw = pathFinderMobEntity.bodyYaw;
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (damageSource.getSource() instanceof AbstractArrowEntity && damageSource.getAttacker() instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)damageSource.getAttacker();
            double d = playerEntity.x - this.x;
            double e = playerEntity.z - this.z;
            if (d * d + e * e >= 2500.0) {
                playerEntity.incrementStat(Achievements.KILL_SKELETON_FROM_DISTANCE);
            }
        } else if (damageSource.getAttacker() instanceof CreeperEntity
            && ((CreeperEntity)damageSource.getAttacker()).isCharged()
            && ((CreeperEntity)damageSource.getAttacker()).shouldDropMobHead()) {
            ((CreeperEntity)damageSource.getAttacker()).addMobHeadDrop();
            this.dropItem(new ItemStack(Items.SKULL, 1, this.getType() == 1 ? 1 : 0), 0.0F);
        }
    }

    @Override
    protected Item getDropItem() {
        return Items.ARROW;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        if (this.getType() == 1) {
            int j = this.random.nextInt(3 + i) - 1;

            for (int k = 0; k < j; k++) {
                this.dropItem(Items.COAL, 1);
            }
        } else {
            int l = this.random.nextInt(3 + i);

            for (int m = 0; m < l; m++) {
                this.dropItem(Items.ARROW, 1);
            }
        }

        int n = this.random.nextInt(3 + i);

        for (int o = 0; o < n; o++) {
            this.dropItem(Items.BONE, 1);
        }
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return this.getType() == 1 ? BuiltInLootTables.WITHER_SKELETON : BuiltInLootTables.SKELETON;
    }

    @Override
    protected void dropRareItem() {
        if (this.getType() == 1) {
            this.dropItem(new ItemStack(Items.SKULL, 1, 1), 0.0F);
        }
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        super.addRandomEquipment(localDifficulty);
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.BOW));
    }

    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, EntityData entityData) {
        entityData = super.initialize(localDifficulty, entityData);
        if (this.world.dimension instanceof NetherDimension && this.getRandom().nextInt(5) > 0) {
            this.goalSelector.addGoal(4, this.meleeAttackGoal);
            this.setType(1);
            this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.STONE_SWORD));
            this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(4.0);
        } else {
            this.goalSelector.addGoal(4, this.rangeAttackGoal);
            this.addRandomEquipment(localDifficulty);
            this.enchantEquipment(localDifficulty);
        }

        this.setCanPickupLoot(this.random.nextFloat() < 0.55F * localDifficulty.getMultiplier());
        if (this.getEquipment(EquipmentSlot.HEAD) == null) {
            Calendar calendar = this.world.getCalendar();
            if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31 && this.random.nextFloat() < 0.25F) {
                this.setEquipment(EquipmentSlot.HEAD, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.LIT_PUMPKIN : Blocks.PUMPKIN));
                this.armorDropChances[EquipmentSlot.HEAD.getId()] = 0.0F;
            }
        }

        return entityData;
    }

    public void updateAttackType() {
        if (this.world != null && !this.world.isClient) {
            this.goalSelector.removeGoal(this.meleeAttackGoal);
            this.goalSelector.removeGoal(this.rangeAttackGoal);
            ItemStack itemStack = this.getItemInMainHand();
            if (itemStack != null && itemStack.getItem() == Items.BOW) {
                this.goalSelector.addGoal(4, this.rangeAttackGoal);
            } else {
                this.goalSelector.addGoal(4, this.meleeAttackGoal);
            }
        }
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        AbstractArrowEntity abstractArrowEntity = new AbstractArrowEntity(this.world, this);
        double d = livingEntity.x - this.x;
        double e = livingEntity.getShape().minY + livingEntity.height / 3.0F - abstractArrowEntity.y;
        double g = livingEntity.z - this.z;
        double h = MathHelper.sqrt(d * d + g * g);
        abstractArrowEntity.dispense(d, e + h * 0.2F, g, 1.6F, 14 - this.world.getDifficulty().getId() * 4);
        int i = EnchantmentHelper.getLevel(Enchantments.POWER, this);
        int j = EnchantmentHelper.getLevel(Enchantments.PUNCH, this);
        abstractArrowEntity.setDamage(f * 2.0F + (this.random.nextGaussian() * 0.25 + this.world.getDifficulty().getId() * 0.11F));
        if (i > 0) {
            abstractArrowEntity.setDamage(abstractArrowEntity.getDamage() + i * 0.5 + 0.5);
        }

        if (j > 0) {
            abstractArrowEntity.setPunchLevel(j);
        }

        if (EnchantmentHelper.getLevel(Enchantments.FLAME, this) > 0 || this.getType() == 1) {
            abstractArrowEntity.setOnFireFor(100);
        }

        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(abstractArrowEntity);
    }

    public int getType() {
        return this.syncedData.get(TYPE);
    }

    public void setType(int i) {
        this.syncedData.set(TYPE, i);
        this.immuneToFire = i == 1;
        this.onTypeChanged(i);
    }

    private void onTypeChanged(int i) {
        if (i == 1) {
            this.setSize(0.7F, 2.4F);
        } else {
            this.setSize(0.6F, 1.99F);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("SkeletonType", 99)) {
            int i = nbtCompound.getByte("SkeletonType");
            this.setType(i);
        }

        this.updateAttackType();
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putByte("SkeletonType", (byte)this.getType());
    }

    @Override
    public void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        super.setEquipment(equipmentSlot, itemStack);
        if (!this.world.isClient && equipmentSlot == EquipmentSlot.MAIN_HAND) {
            this.updateAttackType();
        }
    }

    @Override
    public float getEyeHeight() {
        return this.getType() == 1 ? 2.1F : 1.74F;
    }

    @Override
    public double getRideHeight() {
        return -0.35;
    }

    @Environment(EnvType.CLIENT)
    public boolean isAggressive() {
        return this.syncedData.get(AGGRESSIVE);
    }

    public void setAggressive(boolean bl) {
        this.syncedData.set(AGGRESSIVE, bl);
    }
}

