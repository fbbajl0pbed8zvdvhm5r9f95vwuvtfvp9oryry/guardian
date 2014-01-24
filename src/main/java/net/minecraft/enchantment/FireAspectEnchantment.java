package net.minecraft.enchantment;

public class FireAspectEnchantment extends Enchantment {
    protected FireAspectEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.WEAPON);
        this.setKey("fire");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 10 + 20 * (var1 - 1);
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

