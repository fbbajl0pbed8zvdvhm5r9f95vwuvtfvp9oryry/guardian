package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_1608 {
    WARNING("Warning!", 16711680),
    INFO("Info!", 8226750);

    public final int field_6345;
    public final String field_6346;

    class_1608(String var3, int var4) {
        this.field_6346 = var3;
        this.field_6345 = var4;
    }
}

