package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class PunchEnchantment extends Enchantment {
    public PunchEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.BOW);
        this.setKey("arrowKnockback");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 12 + (i - 1) * 20;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 25;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }
}

