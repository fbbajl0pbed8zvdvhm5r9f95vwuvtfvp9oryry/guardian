package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class RespirationEnchantment extends Enchantment {
    public RespirationEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.HEAD);
        this.setName("oxygen");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 10 * var1;
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + 30;
    }

    @Override
    public int getMaximumLevel() {
        return 3;
    }
}

