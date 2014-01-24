package net.minecraft.enchantment;

public class InfinityEnchantment extends Enchantment {
    public InfinityEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.BOW);
        this.setKey("arrowInfinite");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 20;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}

