package net.minecraft.entity.living.mob.monster;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class WitherSkeletonEntity extends AbstractSkeletonEntity {
    public WitherSkeletonEntity(World world) {
        super(EntityType.WITHER_SKELETON, world);
        this.setSize(0.7F, 2.4F);
        this.immuneToFire = true;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "wither_skeleton");
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.WITHER_SKELETON;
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
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (damageSource.getAttacker() instanceof CreeperEntity) {
            CreeperEntity creeperEntity = (CreeperEntity)damageSource.getAttacker();
            if (creeperEntity.isCharged() && creeperEntity.shouldDropMobHead()) {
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
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable ItemStack itemStack) {
        EntityData entityData2 = super.initialize(localDifficulty, entityData, itemStack);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(4.0);
        this.updateAttackType();
        return entityData2;
    }

    @Override
    public float getEyeHeight() {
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
    protected AbstractArrowEntity createArrowProjectile(float f) {
        AbstractArrowEntity abstractArrowEntity = super.createArrowProjectile(f);
        abstractArrowEntity.setOnFireFor(100);
        return abstractArrowEntity;
    }
}

