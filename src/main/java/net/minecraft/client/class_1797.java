package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
enum class_1797 {
    class_1797(String var3, boolean var4, boolean var5, float var6, float var7, float var8) {
    }

    @Override
    protected float method_6664(float var1) {
        return MathHelper.smallestEncompassingPowerOfTwo((int)var1);
    }
}

