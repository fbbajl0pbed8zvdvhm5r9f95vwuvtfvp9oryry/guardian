package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1516 extends Exception {
    public final int field_5923;
    public final String field_5924;
    public final int field_6389;

    public class_1516(int var1, String var2, int var3) {
        super(var2);
        this.field_5923 = var1;
        this.field_5924 = var2;
        this.field_6389 = var3;
    }

    @Override
    public String toString() {
        return this.field_6389 != -1 ? "Realms ( ErrorCode: " + this.field_6389 + " )" : "Realms: " + this.field_5924;
    }
}

