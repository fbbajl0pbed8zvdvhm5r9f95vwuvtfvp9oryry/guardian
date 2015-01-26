package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class DepthStriderEnchantment extends Enchantment {
    public DepthStriderEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.ARMOR_FEET);
        this.setKey("waterWalker");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return i * 10;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 15;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

