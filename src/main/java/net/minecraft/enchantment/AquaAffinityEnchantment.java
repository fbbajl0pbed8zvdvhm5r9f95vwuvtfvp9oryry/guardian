package net.minecraft.enchantment;

import net.minecraft.util.Identifier;

public class AquaAffinityEnchantment extends Enchantment {
    public AquaAffinityEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.HEAD);
        this.setName("waterWorker");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 1;
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + 40;
    }

    @Override
    public int getMaximumLevel() {
        return 1;
    }
}

