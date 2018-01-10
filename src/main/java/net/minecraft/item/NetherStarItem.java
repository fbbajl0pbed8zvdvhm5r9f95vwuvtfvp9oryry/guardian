package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class NetherStarItem extends Item {
    public NetherStarItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }
}

