package net.minecraft.enchantment;

public class PunchEnchantment extends Enchantment {
    public PunchEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.BOW);
        this.setKey("arrowKnockback");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 12 + (var1 - 1) * 20;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 25;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }
}

