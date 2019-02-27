package net.minecraft.entity.living.mob.monster;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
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
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_61943377;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public abstract class AbstractSkeletonEntity extends MonsterEntity implements RangedAttackMob {
    private static final DataAttribute<Boolean> AGGRESSIVE = SyncedData.registerSerializer(AbstractSkeletonEntity.class, DataSerializers.BOOLEAN);
    private final BowAttackGoal<AbstractSkeletonEntity> rangeAttackGoal = new BowAttackGoal<>(this, 1.0, 20, 15.0F);
    private final MeleeAttackGoal meleeAttackGoal = new MeleeAttackGoal(this, 1.2, false) {
        @Override
        public void stop() {
            super.stop();
            AbstractSkeletonEntity.this.setAggressive(false);
        }

        @Override
        public void start() {
            super.start();
            AbstractSkeletonEntity.this.setAggressive(true);
        }
    };

    protected AbstractSkeletonEntity(EntityType<? extends AbstractSkeletonEntity> entityType, World world) {
        super(entityType, world);
        this.updateAttackType();
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(2, new AvoidSunlightGoal(this));
        this.goalSelector.addGoal(3, new EscapeSunlightGoal(this, 1.0));
        this.goalSelector.addGoal(3, new FleeEntityGoal<>(this, WolfEntity.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(5, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, TurtleEntity.class, 10, true, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(AGGRESSIVE, false);
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    abstract SoundEvent getStepSound();

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void mobTick() {
        boolean bl = this.isAffectedByDaylight();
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

    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getMount() instanceof PathFinderMobEntity) {
            PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)this.getMount();
            this.bodyYaw = pathFinderMobEntity.bodyYaw;
        }
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        super.addRandomEquipment(localDifficulty);
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.BOW));
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        this.updateAttackType();
        this.setCanPickupLoot(this.random.nextFloat() < 0.55F * localDifficulty.getMultiplier());
        if (this.getEquipment(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localDate = LocalDate.now();
            int i = localDate.get(ChronoField.DAY_OF_MONTH);
            int j = localDate.get(ChronoField.MONTH_OF_YEAR);
            if (j == 10 && i == 31 && this.random.nextFloat() < 0.25F) {
                this.setEquipment(EquipmentSlot.HEAD, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.LIT_PUMPKIN : Blocks.CARVED_PUMPKIN));
                this.armorDropChances[EquipmentSlot.HEAD.getId()] = 0.0F;
            }
        }

        return entityData;
    }

    public void updateAttackType() {
        if (this.world != null && !this.world.isClient) {
            this.goalSelector.removeGoal(this.meleeAttackGoal);
            this.goalSelector.removeGoal(this.rangeAttackGoal);
            ItemStack itemStack = this.getItemInHand(ProjectileUtils.m_40931483(this, Items.BOW));
            if (itemStack.getItem() == Items.BOW) {
                int i = 20;
                if (this.world.getDifficulty() != Difficulty.HARD) {
                    i = 40;
                }

                this.rangeAttackGoal.setAttackInterval(i);
                this.goalSelector.addGoal(4, this.rangeAttackGoal);
            } else {
                this.goalSelector.addGoal(4, this.meleeAttackGoal);
            }
        }
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        ItemStack itemStack = this.m_73736534();
        AbstractArrowEntity abstractArrowEntity = this.createArrowProjectile(itemStack, f);
        double d = livingEntity.x - this.x;
        double e = livingEntity.getShape().minY + livingEntity.m_94915055() / 3.0F - abstractArrowEntity.y;
        double g = livingEntity.z - this.z;
        double h = MathHelper.sqrt(d * d + g * g);
        abstractArrowEntity.dispense(d, e + h * 0.2F, g, 1.6F, 14 - this.world.getDifficulty().getId() * 4);
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(abstractArrowEntity);
    }

    protected AbstractArrowEntity createArrowProjectile(ItemStack itemStack, float f) {
        return ProjectileUtils.m_26598141(this, itemStack, f);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.updateAttackType();
    }

    @Override
    public void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        super.setEquipment(equipmentSlot, itemStack);
        if (!this.world.isClient) {
            this.updateAttackType();
        }
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 1.74F;
    }

    @Override
    public double getRideHeight() {
        return -0.6;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAggressive() {
        return this.syncedData.get(AGGRESSIVE);
    }

    @Override
    public void setAggressive(boolean bl) {
        this.syncedData.set(AGGRESSIVE, bl);
    }

    @Override
    public ItemStack m_73736534() {
        ItemStack itemStack = C_61943377.m_57582019(this, C_61943377.f_08708715);
        return itemStack.isEmpty() ? new ItemStack(Items.ARROW) : itemStack;
    }
}

