package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class InfinityEnchantment extends Enchantment {
    public InfinityEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.BOW);
        this.setKey("arrowInfinite");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 20;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}

