package net.minecraft.stat;

public class StatCounter {
    private int value;
    private StatProgress progress;

    public int getValue() {
        return this.value;
    }

    public void setValue(int i) {
        this.value = i;
    }

    public <T extends StatProgress> T getProgress() {
        return (T)this.progress;
    }

    public void setProgress(StatProgress statProgress) {
        this.progress = statProgress;
    }
}

