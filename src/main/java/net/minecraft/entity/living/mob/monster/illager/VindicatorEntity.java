package net.minecraft.entity.living.mob.monster.illager;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_53420757;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class VindicatorEntity extends IllagerEntity {
    private boolean isJohnny;
    private static final Predicate<Entity> JOHNNY_SELECTOR = entity -> entity instanceof LivingEntity && ((LivingEntity)entity).canAttack();

    public VindicatorEntity(World world) {
        super(EntityType.VINDICATION_ILLAGER, world);
        this.setSize(0.6F, 1.95F);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new VindicatorEntity.C_91566512(this));
        this.goalSelector.addGoal(2, new VindicatorEntity.C_58781782(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        this.targetSelector.addGoal(1, new RevengeGoal(this, C_53420757.class).m_30474081());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(4, new VindicatorEntity.TargetGoal(this));
        this.goalSelector.addGoal(8, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.35F);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(12.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(24.0);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(5.0);
    }

    @Environment(EnvType.CLIENT)
    public boolean isAggressive() {
        return this.isAggressive(1);
    }

    public void setAggressive(boolean bl) {
        this.setAggressive(1, bl);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.isJohnny) {
            nbtCompound.putBoolean("Johnny", true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public IllagerEntity.ArmPosition getArmPosition() {
        return this.isAggressive() ? IllagerEntity.ArmPosition.ATTACKING : IllagerEntity.ArmPosition.CROSSED;
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Johnny", 99)) {
            this.isJohnny = nbtCompound.getBoolean("Johnny");
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        return entityData2;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_AXE));
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        this.setAggressive(this.getAttackTarget() != null);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (super.isAlliedTo(entity)) {
            return true;
        } else {
            return entity instanceof LivingEntity && ((LivingEntity)entity).getMobType() == MobType.ILLAGER
                ? this.getTeam() == null && entity.getTeam() == null
                : false;
        }
    }

    @Override
    public void setCustomName(@Nullable Text text) {
        super.setCustomName(text);
        if (!this.isJohnny && text != null && text.getString().equals("Johnny")) {
            this.isJohnny = true;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_VINDICATION_ILLAGER_HURT;
    }

    @Override
    public void m_26849191(int i, boolean bl) {
    }

    static class C_58781782 extends WanderThroughVillageAtNightGoal {
        public C_58781782(PathFinderMobEntity pathFinderMobEntity) {
            super(pathFinderMobEntity, 1.0, false);
        }

        @Override
        public boolean canStart() {
            VindicatorEntity vindicatorEntity = (VindicatorEntity)this.entity;
            return vindicatorEntity.m_32492631() && vindicatorEntity.m_68664768() && super.canStart();
        }

        @Override
        public void start() {
            super.start();
            this.entity.m_43992679(0);
        }

        @Override
        public void stop() {
            if (this.entity.getNavigation().isDone() || this.entity.getSquaredDistanceTo(this.villageDoor.getPos()) < 4.0) {
                this.doors.add(this.villageDoor);
            }
        }

        @Override
        public boolean shouldContinue() {
            if (this.entity.getNavigation().isDone()) {
                return false;
            }

            float f = this.entity.width + 2.0F;
            return this.entity.getSquaredDistanceTo(this.villageDoor.getPos()) > f * f;
        }
    }

    static class C_91566512 extends BreakDoorGoal {
        public C_91566512(MobEntity mobEntity) {
            super(mobEntity, 6);
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            VindicatorEntity vindicatorEntity = (VindicatorEntity)this.mob;
            return this.mob.world.getDifficulty() == Difficulty.HARD && vindicatorEntity.m_32492631() && vindicatorEntity.m_68664768() && super.canStart();
        }

        @Override
        public void start() {
            super.start();
            this.mob.m_43992679(0);
        }
    }

    static class TargetGoal extends ActiveTargetGoal<LivingEntity> {
        public TargetGoal(VindicatorEntity vindicatorEntity) {
            super(vindicatorEntity, LivingEntity.class, 0, true, true, VindicatorEntity.JOHNNY_SELECTOR);
        }

        @Override
        public boolean canStart() {
            return ((VindicatorEntity)this.mob).isJohnny && super.canStart();
        }

        @Override
        public void start() {
            super.start();
            this.mob.m_43992679(0);
        }
    }
}

