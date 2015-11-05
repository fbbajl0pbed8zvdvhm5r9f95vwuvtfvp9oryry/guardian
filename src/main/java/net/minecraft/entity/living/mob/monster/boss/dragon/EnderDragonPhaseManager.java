package net.minecraft.entity.living.mob.monster.boss.dragon;

import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnderDragonPhaseManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final EnderDragonEntity dragon;
    private final EnderDragonPhaseInstance[] phases = new EnderDragonPhaseInstance[EnderDragonPhase.getCount()];
    private EnderDragonPhaseInstance currentPhase;

    public EnderDragonPhaseManager(EnderDragonEntity enderDragonEntity) {
        this.dragon = enderDragonEntity;
        this.setPhase(EnderDragonPhase.HOLDING_PATTERN);
    }

    public void setPhase(EnderDragonPhase<?> enderDragonPhase) {
        if (this.currentPhase == null || enderDragonPhase != this.currentPhase.getPhase()) {
            if (this.currentPhase != null) {
                this.currentPhase.end();
            }

            this.currentPhase = this.getPhase((EnderDragonPhase<EnderDragonPhaseInstance>)enderDragonPhase);
            if (!this.dragon.world.isClient) {
                this.dragon.getSyncedData().set(EnderDragonEntity.PHASE_TYPE, enderDragonPhase.getId());
            }

            LOGGER.debug("Dragon is now in phase {} on the {}", enderDragonPhase, this.dragon.world.isClient ? "client" : "server");
            this.currentPhase.start();
        }
    }

    public EnderDragonPhaseInstance getCurrentPhase() {
        return this.currentPhase;
    }

    public <T extends EnderDragonPhaseInstance> T getPhase(EnderDragonPhase<T> enderDragonPhase) {
        int i = enderDragonPhase.getId();
        if (this.phases[i] == null) {
            this.phases[i] = enderDragonPhase.create(this.dragon);
        }

        return (T)this.phases[i];
    }
}

