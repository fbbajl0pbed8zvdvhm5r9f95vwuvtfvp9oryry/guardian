package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class InfinityEnchantment extends Enchantment {
    public InfinityEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.BOW);
        this.setName("arrowInfinite");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 20;
    }

    @Override
    public int getMaximumPower(int var1) {
        return 50;
    }

    @Override
    public int getMaximumLevel() {
        return 1;
    }
}

