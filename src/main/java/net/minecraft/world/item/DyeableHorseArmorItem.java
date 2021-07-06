package net.minecraft.world.item;

/**
 * Constructor for the DyeableHorseArmor
 */
public class DyeableHorseArmorItem extends HorseArmorItem implements DyeableLeatherItem {
    /**
     * @param protection the given protection level of the {@code HorseArmorItem}
     * @param identifier the texture path identifier for the {@code DyeableHorseArmorItem}, {@link net.minecraft.world.item.HorseArmorItem}
     * @param properties the item properties
     */
    public DyeableHorseArmorItem(int protection, String identifier, Item.Properties properties) {
        super(protection, identifier, properties);
    }
}

