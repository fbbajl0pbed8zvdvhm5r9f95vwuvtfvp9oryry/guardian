package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class PowerEnchantment extends Enchantment {
    public PowerEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.BOW);
        this.setKey("arrowDamage");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 1 + (i - 1) * 10;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 15;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }
}

