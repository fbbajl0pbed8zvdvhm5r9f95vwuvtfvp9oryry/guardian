package net.minecraft.stat;

public class SimpleStat extends Stat {
    public SimpleStat(int var1, String var2, StatTypeProvider var3) {
        super(var1, var2, var3);
    }

    public SimpleStat(int var1, String var2) {
        super(var1, var2);
    }

    @Override
    public Stat addStat() {
        super.addStat();
        Stats.GENERAL.add(this);
        return this;
    }
}

