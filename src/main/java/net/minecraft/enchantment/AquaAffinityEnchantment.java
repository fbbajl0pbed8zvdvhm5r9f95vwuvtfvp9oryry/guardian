package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class AquaAffinityEnchantment extends Enchantment {
    public AquaAffinityEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.ARMOR_HEAD);
        this.setKey("waterWorker");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 1;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 40;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}

