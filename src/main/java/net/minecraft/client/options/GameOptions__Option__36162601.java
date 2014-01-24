package net.minecraft.client.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
enum GameOptions__Option__36162601 {
    GameOptions__Option__36162601(String var3, boolean var4, boolean var5, float var6, float var7, float var8) {
    }

    @Override
    protected float roundToStepMultiple(float var1) {
        return MathHelper.smallestEncompassingPowerOfTwo((int)var1);
    }
}

