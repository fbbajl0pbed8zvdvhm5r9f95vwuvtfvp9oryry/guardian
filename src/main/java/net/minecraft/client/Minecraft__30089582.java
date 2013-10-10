package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.HitResult__Type;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class Minecraft__30089582 {
    static {
        try {
            f_57361349[HitResult__Type.ENTITY.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_57361349[HitResult__Type.BLOCK.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

