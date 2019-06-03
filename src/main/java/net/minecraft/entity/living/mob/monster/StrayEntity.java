package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class StrayEntity extends AbstractSkeletonEntity {
    public StrayEntity(EntityType<? extends StrayEntity> entityType, World world) {
        super(entityType, world);
    }

    public static boolean m_34222753(EntityType<StrayEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random) {
        return m_49546421(entityType, worldAccess, c_31453009, blockPos, random) && (c_31453009 == C_31453009.SPAWNER || worldAccess.hasSkyAccess(blockPos));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_STRAY_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_STRAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_STRAY_DEATH;
    }

    @Override
    SoundEvent getStepSound() {
        return SoundEvents.ENTITY_STRAY_STEP;
    }

    @Override
    protected AbstractArrowEntity createArrowProjectile(ItemStack itemStack, float f) {
        AbstractArrowEntity abstractArrowEntity = super.createArrowProjectile(itemStack, f);
        if (abstractArrowEntity instanceof ArrowEntity) {
            ((ArrowEntity)abstractArrowEntity).addEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 600));
        }

        return abstractArrowEntity;
    }
}

