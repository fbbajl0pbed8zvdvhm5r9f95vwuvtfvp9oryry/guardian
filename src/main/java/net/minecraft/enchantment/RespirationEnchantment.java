package net.minecraft.enchantment;

public class RespirationEnchantment extends Enchantment {
    public RespirationEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.ARMOR_HEAD);
        this.setKey("oxygen");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 10 * var1;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

