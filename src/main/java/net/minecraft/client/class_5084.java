package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5084 extends Exception {
    public final int field_22905;
    public final String field_22906;
    public final int field_22907;
    public final String field_22908;

    public class_5084(int var1, String var2, int var3, String var4) {
        super(var2);
        this.field_22905 = var1;
        this.field_22906 = var2;
        this.field_22907 = var3;
        this.field_22908 = var4;
    }

    @Override
    public String toString() {
        return this.field_22907 != -1
            ? "Realms ( ErrorCode: " + this.field_22907 + " ): " + this.field_22908
            : "Realms (" + this.field_22905 + ") " + this.field_22906;
    }
}

