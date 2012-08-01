package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class CraftingStat extends Stat {
    private final int field_3006;

    public CraftingStat(int var1, String var2, int var3) {
        super(var1, var2);
        this.field_3006 = var3;
    }

    @Environment(EnvType.CLIENT)
    public int method_2260() {
        return this.field_3006;
    }
}

