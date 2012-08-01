package net.minecraft.enchantment;

public class KnockbackEnchantment extends Enchantment {
    protected KnockbackEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.WEAPON);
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

