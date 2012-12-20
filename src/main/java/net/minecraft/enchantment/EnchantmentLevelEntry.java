package net.minecraft.enchantment;

import net.minecraft.util.collection.Weight;

/**
 * Represents an entry in an enchantments array, i.e. a pair between
 * enchantment and level. This is also a weighted entry and is available
 * for the weighted picker to pick from a list.
 * 
 * <p>This is usually used where multiple enchantment to level mappings can
 * exist, such as in enchanting logic. In other cases, vanilla prefers
 * {@code Map<Enchantment, Integer>} over {@code List<EnchantmentLevelEntry>}.
 * 
 * <p>This class is immutable. It does not override hashCode or equals.
 */
public class EnchantmentLevelEntry extends Weight {
    public final Enchantment enchantment;
    public final int level;

    public EnchantmentLevelEntry(Enchantment var1, int var2) {
        super(var1.getEnchantmentType());
        this.enchantment = var1;
        this.level = var2;
    }

    public EnchantmentLevelEntry(int var1, int var2) {
        this(Enchantment.ALL_ENCHANTMENTS[var1], var2);
    }
}

