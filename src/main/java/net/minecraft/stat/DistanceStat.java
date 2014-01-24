package net.minecraft.stat;

import net.minecraft.text.Text;

public class DistanceStat extends Stat {
    public DistanceStat(String var1, Text var2, StatFormatter var3) {
        super(var1, var2, var3);
    }

    public DistanceStat(String var1, Text var2) {
        super(var1, var2);
    }

    @Override
    public Stat register() {
        super.register();
        Stats.GENERAL.add(this);
        return this;
    }
}

