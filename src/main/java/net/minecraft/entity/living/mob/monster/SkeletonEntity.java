package net.minecraft.entity.living.mob.monster;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SkeletonEntity extends AbstractSkeletonEntity {
    public SkeletonEntity(World world) {
        super(EntityType.SKELETON, world);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "skeleton");
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SKELETON;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SKELETON_DEATH;
    }

    @Override
    SoundEvent getStepSound() {
        return SoundEvents.ENTITY_SKELETON_STEP;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (damageSource.getAttacker() instanceof CreeperEntity) {
            CreeperEntity creeperEntity = (CreeperEntity)damageSource.getAttacker();
            if (creeperEntity.isCharged() && creeperEntity.shouldDropMobHead()) {
                creeperEntity.addMobHeadDrop();
                this.dropItem(Items.SKELETON_SKULL);
            }
        }
    }

    @Override
    protected AbstractArrowEntity createArrowProjectile(float f) {
        ItemStack itemStack = this.getEquipment(EquipmentSlot.OFF_HAND);
        if (itemStack.getItem() == Items.SPECTRAL_ARROW) {
            SpectralArrowEntity spectralArrowEntity = new SpectralArrowEntity(this.world, this);
            spectralArrowEntity.applyEnchantmentEffects(this, f);
            return spectralArrowEntity;
        }

        AbstractArrowEntity abstractArrowEntity = super.createArrowProjectile(f);
        if (itemStack.getItem() == Items.TIPPED_ARROW && abstractArrowEntity instanceof ArrowEntity) {
            ((ArrowEntity)abstractArrowEntity).setEffects(itemStack);
        }

        return abstractArrowEntity;
    }
}

