package net.minecraft.world.item.enchantment;

public class ArrowInfiniteEnchantment extends Enchantment {
    public ArrowInfiniteEnchantment(Enchantment.EnchantmentDefinition definition) {
        super(definition);
    }

    /**
     * Determines if the enchantment passed can be applied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        return ench instanceof MendingEnchantment ? false : super.checkCompatibility(ench);
    }
}

