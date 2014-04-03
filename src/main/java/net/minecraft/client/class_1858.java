package net.minecraft.client;

import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_1858 {
    static {
        try {
            field_7954[Type.SKIN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_7954[Type.CAPE.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

