package net.minecraft.entity.damage;

import net.minecraft.util.math.MathHelper;

public class DamageHelper {
    public static float getDamageAfterArmor(float f, float g) {
        float h = MathHelper.clamp(g - f * 0.5F, g * 0.25F, 20.0F);
        return f * (1.0F - h / 25.0F);
    }

    public static float getDamageAfterEnchantments(float f, float g) {
        float h = MathHelper.clamp(g, 0.0F, 20.0F);
        return f * (1.0F - h / 25.0F);
    }
}

