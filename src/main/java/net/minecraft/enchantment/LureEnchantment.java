package net.minecraft.enchantment;

public class LureEnchantment extends Enchantment {
    protected LureEnchantment(int var1, int var2, EnchantmentCategory var3) {
        super(var1, var2, var3);
        this.setKey("fishingSpeed");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

