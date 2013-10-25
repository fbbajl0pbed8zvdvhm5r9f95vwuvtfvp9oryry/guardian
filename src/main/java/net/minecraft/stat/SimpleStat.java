package net.minecraft.stat;

import net.minecraft.text.Text;

public class SimpleStat extends Stat {
    public SimpleStat(String var1, Text var2, StatTypeProvider var3) {
        super(var1, var2, var3);
    }

    public SimpleStat(String var1, Text var2) {
        super(var1, var2);
    }

    @Override
    public Stat addStat() {
        super.addStat();
        Stats.GENERAL.add(this);
        return this;
    }
}

