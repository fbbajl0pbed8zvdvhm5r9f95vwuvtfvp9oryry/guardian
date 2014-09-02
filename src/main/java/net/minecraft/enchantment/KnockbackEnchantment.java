package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class KnockbackEnchantment extends Enchantment {
    protected KnockbackEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.WEAPON);
        this.setName("knockback");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 5 + 20 * (var1 - 1);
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

