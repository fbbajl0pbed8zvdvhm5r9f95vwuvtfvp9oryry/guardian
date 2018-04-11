package net.minecraft.entity.living.mob.monster;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class HuskEntity extends ZombieEntity {
    public HuskEntity(World world) {
        super(EntityType.HUSK, world);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "husk");
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        return super.m_73413713(worldAccess) && worldAccess.hasSkyAccess(new BlockPos(this));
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

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.HUSK;
    }

    @Override
    protected void initMoveGoals() {
        super.initMoveGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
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
        return false;
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return false;
    }
}

