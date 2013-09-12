package net.minecraft.entity;

import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

public class Entities__SpawnEggData {
    public final int id;
    public final int baseColor;
    public final int spotsColor;
    public final Stat killEntityStat;
    public final Stat entityKilledByStat;

    public Entities__SpawnEggData(int var1, int var2, int var3) {
        this.id = var1;
        this.baseColor = var2;
        this.spotsColor = var3;
        this.killEntityStat = Stats.createEntityKillStat(this);
        this.entityKilledByStat = Stats.createKilledByEntityStat(this);
    }
}

