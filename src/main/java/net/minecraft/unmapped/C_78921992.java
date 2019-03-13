package net.minecraft.unmapped;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.goal.Goal;

public class C_78921992 extends Goal {
    private final Goal f_14628419;
    private final int f_25783562;
    private boolean f_99318033;

    public C_78921992(int i, Goal goal) {
        this.f_25783562 = i;
        this.f_14628419 = goal;
    }

    public boolean m_19126729(C_78921992 c_78921992) {
        return this.canStop() && c_78921992.m_24577253() < this.m_24577253();
    }

    @Override
    public boolean canStart() {
        return this.f_14628419.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.f_14628419.shouldContinue();
    }

    @Override
    public boolean canStop() {
        return this.f_14628419.canStop();
    }

    @Override
    public void start() {
        if (!this.f_99318033) {
            this.f_99318033 = true;
            this.f_14628419.start();
        }
    }

    @Override
    public void stop() {
        if (this.f_99318033) {
            this.f_99318033 = false;
            this.f_14628419.stop();
        }
    }

    @Override
    public void tick() {
        this.f_14628419.tick();
    }

    @Override
    public void setControls(EnumSet<Goal.C_33472295> enumSet) {
        this.f_14628419.setControls(enumSet);
    }

    @Override
    public EnumSet<Goal.C_33472295> getControls() {
        return this.f_14628419.getControls();
    }

    public boolean m_24698836() {
        return this.f_99318033;
    }

    public int m_24577253() {
        return this.f_25783562;
    }

    public Goal m_77147170() {
        return this.f_14628419;
    }

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) {
            return true;
        } else {
            return object != null && this.getClass() == object.getClass() ? this.f_14628419.equals(((C_78921992)object).f_14628419) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.f_14628419.hashCode();
    }
}

