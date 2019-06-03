package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class HuskEntity extends ZombieEntity {
    public HuskEntity(EntityType<? extends HuskEntity> entityType, World world) {
        super(entityType, world);
    }

    public static boolean m_9368477(EntityType<HuskEntity> entityType, WorldAccess worldAccess, C_6558498 c_6558498, BlockPos blockPos, Random random) {
        return m_0041776(entityType, worldAccess, c_6558498, blockPos, random) && (c_6558498 == C_6558498.f_3372839 || worldAccess.hasSkyAccess(blockPos));
    }

    @Override
    protected boolean shouldBurnInDaylight() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_HUSK_DEATH;
    }

    @Override
    protected SoundEvent getWalkingSound() {
        return SoundEvents.ENTITY_HUSK_STEP;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = super.tryDamage(entity);
        if (bl && this.getItemInMainHand().isEmpty() && entity instanceof LivingEntity) {
            float f = this.world.getLocalDifficulty(new BlockPos(this)).get();
            ((LivingEntity)entity).addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 140 * (int)f));
        }

        return bl;
    }

    @Override
    protected boolean canConvertInWater() {
        return true;
    }

    @Override
    protected void convertInWater() {
        this.convertTo(EntityType.ZOMBIE);
        this.world.m_7298518(null, 1041, new BlockPos(this), 0);
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }
}

