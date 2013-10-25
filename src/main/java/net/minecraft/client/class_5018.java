package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_5018 {
    WARNING("Warning!", 16711680),
    INFO("Info!", 8226750);

    public final int field_22647;
    public final String field_22648;

    class_5018(String var3, int var4) {
        this.field_22648 = var3;
        this.field_22647 = var4;
    }
}

