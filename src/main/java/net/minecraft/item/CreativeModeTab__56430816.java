package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class CreativeModeTab__56430816 extends CreativeModeTab {
    CreativeModeTab__56430816(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconItem() {
        return Item.POTION.id;
    }
}

