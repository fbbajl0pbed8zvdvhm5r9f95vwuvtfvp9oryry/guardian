package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileWeaponItem;

public class MeleeAttack extends Behavior<Mob> {
    private final int cooldownBetweenAttacks;

    public MeleeAttack(int cooldownBetweenAttacks) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.ATTACK_TARGET,
                MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.ATTACK_COOLING_DOWN,
                MemoryStatus.VALUE_ABSENT
            )
        );
        this.cooldownBetweenAttacks = cooldownBetweenAttacks;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Mob owner) {
        LivingEntity livingEntity = this.getAttackTarget(owner);
        return !this.isHoldingUsableProjectileWeapon(owner)
            && BehaviorUtils.canSee(owner, livingEntity)
            && BehaviorUtils.isWithinMeleeAttackRange(owner, livingEntity);
    }

    private boolean isHoldingUsableProjectileWeapon(Mob mob) {
        return mob.isHolding(itemStack -> {
            Item item = itemStack.getItem();
            return item instanceof ProjectileWeaponItem && mob.canFireProjectileWeapon((ProjectileWeaponItem)item);
        });
    }

    protected void start(ServerLevel level, Mob entity, long gameTime) {
        LivingEntity livingEntity = this.getAttackTarget(entity);
        BehaviorUtils.lookAtEntity(entity, livingEntity);
        entity.swing(InteractionHand.MAIN_HAND);
        entity.doHurtTarget(livingEntity);
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, this.cooldownBetweenAttacks);
    }

    private LivingEntity getAttackTarget(Mob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
    }
}

