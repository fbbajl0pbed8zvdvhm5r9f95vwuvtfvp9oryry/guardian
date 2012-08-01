package net.minecraft.enchantment;

public class PowerEnchantment extends Enchantment {
    public PowerEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.BOW);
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

