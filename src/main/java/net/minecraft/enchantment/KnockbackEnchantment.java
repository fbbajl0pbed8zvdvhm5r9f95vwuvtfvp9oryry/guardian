package net.minecraft.enchantment;

public class KnockbackEnchantment extends Enchantment {
    protected KnockbackEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.WEAPON);
        this.setKey("knockback");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 5 + 20 * (var1 - 1);
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }
}

