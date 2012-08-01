package net.minecraft.stat;

public class DistanceStat extends Stat {
    public DistanceStat(int var1, String var2, StatFormatter var3) {
        super(var1, var2, var3);
    }

    public DistanceStat(int var1, String var2) {
        super(var1, var2);
    }

    @Override
    public Stat register() {
        super.register();
        Stats.GENERAL.add(this);
        return this;
    }
}

