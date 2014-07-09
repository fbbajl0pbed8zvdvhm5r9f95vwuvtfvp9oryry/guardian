package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class RespirationEnchantment extends Enchantment {
    public RespirationEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentCategory.ARMOR_HEAD);
        this.setKey("oxygen");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 10 * var1;
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}

