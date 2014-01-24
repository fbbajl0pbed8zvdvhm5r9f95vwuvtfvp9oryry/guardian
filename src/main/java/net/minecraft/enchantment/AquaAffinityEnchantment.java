package net.minecraft.enchantment;

public class AquaAffinityEnchantment extends Enchantment {
    public AquaAffinityEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.ARMOR_HEAD);
        this.setKey("waterWorker");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 1;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 40;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}

