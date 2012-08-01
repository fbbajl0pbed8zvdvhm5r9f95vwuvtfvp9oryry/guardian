package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Texture;

@Environment(EnvType.CLIENT)
public final class class_315 extends Exception {
    private final int field_878;
    private final int field_879;

    class_315(String var1, Texture var2) {
        super("At line " + var2.method_798() + ", column " + var2.method_797() + ":  " + var1);
        this.field_878 = var2.method_797();
        this.field_879 = var2.method_798();
    }

    class_315(String var1, Throwable var2, Texture var3) {
        super("At line " + var3.method_798() + ", column " + var3.method_797() + ":  " + var1, var2);
        this.field_878 = var3.method_797();
        this.field_879 = var3.method_798();
    }
}

