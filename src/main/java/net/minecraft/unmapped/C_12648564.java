package net.minecraft.unmapped;

import net.minecraft.entity.ai.goal.AbstractDoorInteractGoal;
import net.minecraft.entity.living.mob.MobEntity;

public class C_12648564 extends AbstractDoorInteractGoal {
    private final boolean f_98930476;
    private int f_59228515;

    public C_12648564(MobEntity mobEntity, boolean bl) {
        super(mobEntity);
        this.mob = mobEntity;
        this.f_98930476 = bl;
    }

    @Override
    public boolean shouldContinue() {
        return this.f_98930476 && this.f_59228515 > 0 && super.shouldContinue();
    }

    @Override
    public void start() {
        this.f_59228515 = 20;
        this.m_25874961(true);
    }

    @Override
    public void stop() {
        this.m_25874961(false);
    }

    @Override
    public void tick() {
        this.f_59228515--;
        super.tick();
    }
}

