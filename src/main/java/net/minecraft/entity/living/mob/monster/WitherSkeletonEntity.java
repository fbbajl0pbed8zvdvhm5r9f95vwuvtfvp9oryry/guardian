package net.minecraft.entity.living.mob.monster;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class WitherSkeletonEntity extends AbstractSkeletonEntity {
    public WitherSkeletonEntity(EntityType<? extends WitherSkeletonEntity> entityType, World world) {
        super(entityType, world);
        this.immuneToFire = true;
        this.setPathfindingPenalty(PathBlockingType.LAVA, 8.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_SKELETON_DEATH;
    }

    @Override
    SoundEvent getStepSound() {
        return SoundEvents.ENTITY_WITHER_SKELETON_STEP;
    }

    @Override
    protected void dropEquipment(DamageSource damageSource, int i, boolean bl) {
        super.dropEquipment(damageSource, i, bl);
        Entity entity = damageSource.getAttacker();
        if (entity instanceof CreeperEntity) {
            CreeperEntity creeperEntity = (CreeperEntity)entity;
            if (creeperEntity.shouldDropMobHead()) {
                creeperEntity.addMobHeadDrop();
                this.dropItem(Items.WITHER_SKELETON_SKULL);
            }
        }
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.STONE_SWORD));
    }

    @Override
    protected void enchantEquipment(LocalDifficulty localDifficulty) {
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        EntityData entityData2 = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(4.0);
        this.updateAttackType();
        return entityData2;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 2.1F;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        if (!super.tryDamage(entity)) {
            return false;
        }

        if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 200));
        }

        return true;
    }

    @Override
    protected AbstractArrowEntity createArrowProjectile(ItemStack itemStack, float f) {
        AbstractArrowEntity abstractArrowEntity = super.createArrowProjectile(itemStack, f);
        abstractArrowEntity.setOnFireFor(100);
        return abstractArrowEntity;
    }

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance statusEffectInstance) {
        return statusEffectInstance.getEffect() == StatusEffects.WITHER ? false : super.canHaveStatusEffect(statusEffectInstance);
    }
}

