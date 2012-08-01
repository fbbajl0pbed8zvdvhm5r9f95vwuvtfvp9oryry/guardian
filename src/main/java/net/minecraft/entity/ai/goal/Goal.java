package net.minecraft.entity.ai.goal;

public abstract class Goal {
    private int controls = 0;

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

    public void setControls(int var1) {
        this.controls = var1;
    }

    public int getControls() {
        return this.controls;
    }
}

