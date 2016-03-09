package net.minecraft.entity.damage;

import net.minecraft.util.math.MathHelper;

public class DamageHelper {
    public static float getDamageAfterArmor(float f, float g, float h) {
        float i = 2.0F + h / 4.0F;
        float j = MathHelper.clamp(g - f / i, g * 0.2F, 20.0F);
        return f * (1.0F - j / 25.0F);
    }

    public static float getDamageAfterEnchantments(float f, float g) {
        float h = MathHelper.clamp(g, 0.0F, 20.0F);
        return f * (1.0F - h / 25.0F);
    }
}

