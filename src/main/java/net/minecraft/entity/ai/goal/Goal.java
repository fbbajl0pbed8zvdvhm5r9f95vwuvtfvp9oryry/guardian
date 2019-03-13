package net.minecraft.entity.ai.goal;

import java.util.EnumSet;

public abstract class Goal {
    private final EnumSet<Goal.C_6614172> controls = EnumSet.noneOf(Goal.C_6614172.class);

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

    public void setControls(EnumSet<Goal.C_6614172> enumSet) {
        this.controls.clear();
        this.controls.addAll(enumSet);
    }

    public EnumSet<Goal.C_6614172> getControls() {
        return this.controls;
    }

    public enum C_6614172 {
        f_0740888,
        f_7007310,
        f_8551593,
        f_7351205;
    }
}

