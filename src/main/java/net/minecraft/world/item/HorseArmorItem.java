package net.minecraft.world.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

public class HorseArmorItem extends Item {
    private final int protection;
    private final String texture;

    /**
     * @param protection the given protection level of the {@code HorseArmorItem}
     * @param identifier the texture path identifier for the {@code DyeableHorseArmorItem}, {@link net.minecraft.world.item.HorseArmorItem}
     * @param properties the item properties
     */
    public HorseArmorItem(int protection, String identifier, Item.Properties properties) {
        super(properties);
        this.protection = protection;
        this.texture = "textures/entity/horse/armor/horse_armor_" + identifier + ".png";
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getTexture() {
        return new ResourceLocation(this.texture);
    }

    public int getProtection() {
        return this.protection;
    }
}

