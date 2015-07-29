package net.minecraft.enchantment;

import net.minecraft.util.WeightedPicker;

public class EnchantmentEntry extends WeightedPicker.Entry {
    public final Enchantment enchantment;
    public final int level;

    public EnchantmentEntry(Enchantment enchantment, int i) {
        super(enchantment.getRarity().getWeight());
        this.enchantment = enchantment;
        this.level = i;
    }
}

