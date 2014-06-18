package net.minecraft.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class PlayerInfo__33495983 {
    static {
        try {
            f_45807713[Type.SKIN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_45807713[Type.CAPE.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

