package net.minecraft.enchantment;

public class EfficiencyEnchantment extends Enchantment {
    protected EfficiencyEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.DIGGER);
        this.setName("digging");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 1 + 10 * (var1 - 1);
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 5;
    }
}

