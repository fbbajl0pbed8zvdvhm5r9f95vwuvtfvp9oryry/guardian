package net.minecraft.enchantment;

import net.minecraft.resource.Identifier;

public class AquaAffinityEnchantment extends Enchantment {
    public AquaAffinityEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentCategory.ARMOR_HEAD);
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

