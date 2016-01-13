package net.minecraft.entity.living.mob.monster.boss.dragon;

import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.sound.SoundEvents;

public class SittingAttackingPhase extends SittingPhase {
    private int sittingTime;

    public SittingAttackingPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void clientTick() {
        this.dragon
            .world
            .playSound(
                this.dragon.x,
                this.dragon.y,
                this.dragon.z,
                SoundEvents.ENTITY_ENDERDRAGON_GROWL,
                this.dragon.getSoundCategory(),
                2.5F,
                0.8F + this.dragon.getRandom().nextFloat() * 0.3F,
                false
            );
    }

    @Override
    public void serverTick() {
        if (this.sittingTime++ >= 40) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_FLAMING);
        }
    }

    @Override
    public void start() {
        this.sittingTime = 0;
    }

    @Override
    public EnderDragonPhase<SittingAttackingPhase> getPhase() {
        return EnderDragonPhase.SITTING_ATTACKING;
    }
}

