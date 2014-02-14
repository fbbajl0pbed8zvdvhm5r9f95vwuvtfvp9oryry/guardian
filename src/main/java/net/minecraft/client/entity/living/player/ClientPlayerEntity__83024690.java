package net.minecraft.client.entity.living.player;

import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ClientPlayerEntity__83024690 {
    static {
        try {
            f_83385689[Type.SKIN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_83385689[Type.CAPE.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

