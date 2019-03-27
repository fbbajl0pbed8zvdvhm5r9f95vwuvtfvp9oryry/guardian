package net.minecraft.unmapped;

import net.minecraft.entity.ai.goal.AbstractDoorInteractGoal;
import net.minecraft.entity.living.mob.MobEntity;

public class C_2450671 extends AbstractDoorInteractGoal {
    private final boolean f_8203337;
    private int f_1512497;

    public C_2450671(MobEntity mobEntity, boolean bl) {
        super(mobEntity);
        this.mob = mobEntity;
        this.f_8203337 = bl;
    }

    @Override
    public boolean shouldContinue() {
        return this.f_8203337 && this.f_1512497 > 0 && super.shouldContinue();
    }

    @Override
    public void start() {
        this.f_1512497 = 20;
        this.m_8193224(true);
    }

    @Override
    public void stop() {
        this.m_8193224(false);
    }

    @Override
    public void tick() {
        this.f_1512497--;
        super.tick();
    }
}

