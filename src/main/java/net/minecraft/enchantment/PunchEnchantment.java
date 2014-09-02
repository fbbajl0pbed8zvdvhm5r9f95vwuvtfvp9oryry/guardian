package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class PunchEnchantment extends Enchantment {
    public PunchEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.BOW);
        this.setName("arrowKnockback");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 12 + (var1 - 1) * 20;
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + 25;
    }

    @Override
    public int getMaximumLevel() {
        return 2;
    }
}

