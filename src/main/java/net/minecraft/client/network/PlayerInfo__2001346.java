package net.minecraft.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class PlayerInfo__2001346 {
    static {
        try {
            f_1389480[Type.SKIN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_1389480[Type.CAPE.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

