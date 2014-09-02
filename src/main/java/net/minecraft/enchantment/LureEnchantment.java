package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class LureEnchantment extends Enchantment {
    protected LureEnchantment(int var1, Identifier var2, int var3, EnchantmentTarget var4) {
        super(var1, var2, var3, var4);
        this.setName("fishingSpeed");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 3;
    }
}

