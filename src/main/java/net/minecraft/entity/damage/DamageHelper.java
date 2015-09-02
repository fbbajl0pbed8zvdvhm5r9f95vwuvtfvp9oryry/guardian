package net.minecraft.entity.damage;

public class DamageHelper {
    public static float getDamageAfterArmor(float f, int i) {
        int j = 30 - i;
        float g = f * j;
        return g / 30.0F;
    }

    public static float getDamageAfterEnchantments(float f, int i) {
        int j = 30 - Math.min(i, 20);
        float g = f * j;
        return g / 30.0F;
    }
}

