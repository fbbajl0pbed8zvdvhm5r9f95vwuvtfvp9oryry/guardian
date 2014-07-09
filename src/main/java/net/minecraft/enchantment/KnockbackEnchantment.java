package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class KnockbackEnchantment extends Enchantment {
    protected KnockbackEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentCategory.WEAPON);
        this.setKey("knockback");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 5 + 20 * (var1 - 1);
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }
}

