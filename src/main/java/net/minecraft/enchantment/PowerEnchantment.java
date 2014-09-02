package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class PowerEnchantment extends Enchantment {
    public PowerEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.BOW);
        this.setName("arrowDamage");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 1 + (var1 - 1) * 10;
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + 15;
    }

    @Override
    public int getMaximumLevel() {
        return 5;
    }
}

