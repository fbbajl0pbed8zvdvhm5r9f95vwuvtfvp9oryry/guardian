package net.minecraft.stat;

public class StatCounter {
    private int value;
    private StatProgress progress;

    public int getValue() {
        return this.value;
    }

    public void setValue(int var1) {
        this.value = var1;
    }

    public StatProgress getProgress() {
        return this.progress;
    }

    public void setProgress(StatProgress var1) {
        this.progress = var1;
    }
}

