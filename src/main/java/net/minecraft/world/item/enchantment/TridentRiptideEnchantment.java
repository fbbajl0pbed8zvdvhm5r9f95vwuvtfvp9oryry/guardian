package net.minecraft.world.item.enchantment;

public class TridentRiptideEnchantment extends Enchantment {
    public TridentRiptideEnchantment(Enchantment.EnchantmentDefinition definition) {
        super(definition);
    }

    /**
     * Determines if the enchantment passed can be applied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        return super.checkCompatibility(ench) && ench != Enchantments.LOYALTY && ench != Enchantments.CHANNELING;
    }
}

