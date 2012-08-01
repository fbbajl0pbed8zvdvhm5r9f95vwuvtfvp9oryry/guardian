package net.minecraft.enchantment;

public class UnbreakingEnchantment extends Enchantment {
    protected UnbreakingEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.DIGGER);
        this.setName("durability");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 5 + (var1 - 1) * 8;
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

