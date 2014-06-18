package net.minecraft.enchantment;

public class DepthStriderEnchantment extends Enchantment {
    public DepthStriderEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.ARMOR_FEET);
        this.setKey("waterWalker");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return var1 * 10;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 15;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

