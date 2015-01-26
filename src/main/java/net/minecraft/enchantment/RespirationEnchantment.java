package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class RespirationEnchantment extends Enchantment {
    public RespirationEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.ARMOR_HEAD);
        this.setKey("oxygen");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 10 * i;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

