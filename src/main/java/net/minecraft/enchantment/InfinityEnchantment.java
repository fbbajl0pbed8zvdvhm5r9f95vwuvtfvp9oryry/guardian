package net.minecraft.enchantment;

public class InfinityEnchantment extends Enchantment {
    public InfinityEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.BOW);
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

