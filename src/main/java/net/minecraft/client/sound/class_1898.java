package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_1898 {
    FILE("file"),
    SOUND_EVENT("event");

    private final String field_8160;

    class_1898(String var3) {
        this.field_8160 = var3;
    }

    public static class_1898 method_7071(String var0) {
        for (class_1898 var4 : values()) {
            if (var4.field_8160.equals(var0)) {
                return var4;
            }
        }

        return null;
    }
}

