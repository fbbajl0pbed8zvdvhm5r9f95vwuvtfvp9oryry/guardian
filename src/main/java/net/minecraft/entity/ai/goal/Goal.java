package net.minecraft.entity.ai.goal;

import java.util.EnumSet;

public abstract class Goal {
    private final EnumSet<Goal.C_33472295> controls = EnumSet.noneOf(Goal.C_33472295.class);

    public abstract boolean canStart();

    public boolean shouldContinue() {
        return this.canStart();
    }

    public boolean canStop() {
        return true;
    }

    public void start() {
    }

    public void stop() {
    }

    public void tick() {
    }

    public void setControls(EnumSet<Goal.C_33472295> enumSet) {
        this.controls.clear();
        this.controls.addAll(enumSet);
    }

    public EnumSet<Goal.C_33472295> getControls() {
        return this.controls;
    }

    public enum C_33472295 {
        MOVE,
        LOOK,
        JUMP,
        TARGET;
    }
}

