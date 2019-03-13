package net.minecraft.unmapped;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.goal.Goal;

public class C_2683313 extends Goal {
    private final Goal f_8998791;
    private final int f_7604257;
    private boolean f_5397300;

    public C_2683313(int i, Goal goal) {
        this.f_7604257 = i;
        this.f_8998791 = goal;
    }

    public boolean m_6026360(C_2683313 c_2683313) {
        return this.canStop() && c_2683313.m_0917186() < this.m_0917186();
    }

    @Override
    public boolean canStart() {
        return this.f_8998791.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.f_8998791.shouldContinue();
    }

    @Override
    public boolean canStop() {
        return this.f_8998791.canStop();
    }

    @Override
    public void start() {
        if (!this.f_5397300) {
            this.f_5397300 = true;
            this.f_8998791.start();
        }
    }

    @Override
    public void stop() {
        if (this.f_5397300) {
            this.f_5397300 = false;
            this.f_8998791.stop();
        }
    }

    @Override
    public void tick() {
        this.f_8998791.tick();
    }

    @Override
    public void setControls(EnumSet<Goal.C_6614172> enumSet) {
        this.f_8998791.setControls(enumSet);
    }

    @Override
    public EnumSet<Goal.C_6614172> getControls() {
        return this.f_8998791.getControls();
    }

    public boolean m_3660703() {
        return this.f_5397300;
    }

    public int m_0917186() {
        return this.f_7604257;
    }

    public Goal m_3622565() {
        return this.f_8998791;
    }

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) {
            return true;
        } else {
            return object != null && this.getClass() == object.getClass() ? this.f_8998791.equals(((C_2683313)object).f_8998791) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.f_8998791.hashCode();
    }
}

