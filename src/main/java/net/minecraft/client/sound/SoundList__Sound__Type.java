package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum SoundList__Sound__Type {
    FILE("file"),
    EVENT("event");

    private final String name;

    SoundList__Sound__Type(String var3) {
        this.name = var3;
    }

    public static SoundList__Sound__Type byName(String var0) {
        for (SoundList__Sound__Type var4 : values()) {
            if (var4.name.equals(var0)) {
                return var4;
            }
        }

        return null;
    }
}

