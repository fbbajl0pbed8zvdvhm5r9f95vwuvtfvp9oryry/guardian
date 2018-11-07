package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class StrayEntity extends AbstractSkeletonEntity {
    public StrayEntity(World world) {
        super(EntityType.STRAY, world);
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return super.canSpawn(worldAccess, c_31453009) && (c_31453009 == C_31453009.SPAWNER || worldAccess.hasSkyAccess(new BlockPos(this)));
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.STRAY;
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
    protected AbstractArrowEntity createArrowProjectile(float f) {
        AbstractArrowEntity abstractArrowEntity = super.createArrowProjectile(f);
        if (abstractArrowEntity instanceof ArrowEntity) {
            ((ArrowEntity)abstractArrowEntity).addEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 600));
        }

        return abstractArrowEntity;
    }
}

