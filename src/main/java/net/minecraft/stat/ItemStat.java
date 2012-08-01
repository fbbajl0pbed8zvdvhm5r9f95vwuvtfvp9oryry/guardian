package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ItemStat extends Stat {
    private final int item;

    public ItemStat(int var1, String var2, int var3) {
        super(var1, var2);
        this.item = var3;
    }

    @Environment(EnvType.CLIENT)
    public int getItem() {
        return this.item;
    }
}

