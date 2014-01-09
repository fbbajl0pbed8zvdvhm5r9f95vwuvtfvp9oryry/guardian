package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.MinecartEntity__Type;
import net.minecraft.world.HitResult__Type;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class Minecraft__30089582 {
    static {
        try {
            f_92370153[MinecartEntity__Type.FURNACE.ordinal()] = 1;
        } catch (NoSuchFieldError var8) {
        }

        try {
            f_92370153[MinecartEntity__Type.CHEST.ordinal()] = 2;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_92370153[MinecartEntity__Type.TNT.ordinal()] = 3;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_92370153[MinecartEntity__Type.HOPPER.ordinal()] = 4;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_92370153[MinecartEntity__Type.COMMAND_BLOCK.ordinal()] = 5;
        } catch (NoSuchFieldError var4) {
        }

        f_57361349 = new int[HitResult__Type.values().length];

        try {
            f_57361349[HitResult__Type.ENTITY.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_57361349[HitResult__Type.BLOCK.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_57361349[HitResult__Type.MISS.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

