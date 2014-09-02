package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class FireAspectEnchantment extends Enchantment {
    protected FireAspectEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.WEAPON);
        this.setName("fire");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 10 + 20 * (var1 - 1);
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 2;
    }
}

