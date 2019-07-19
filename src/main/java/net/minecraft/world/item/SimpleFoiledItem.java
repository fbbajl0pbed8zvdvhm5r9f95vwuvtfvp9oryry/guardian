package net.minecraft.world.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class SimpleFoiledItem extends Item {
    public SimpleFoiledItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }
}

