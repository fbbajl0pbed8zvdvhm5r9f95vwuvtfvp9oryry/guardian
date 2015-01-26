package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class KnockbackEnchantment extends Enchantment {
    protected KnockbackEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.WEAPON);
        this.setKey("knockback");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 5 + 20 * (i - 1);
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return super.getMinXpRequirement(i) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }
}

