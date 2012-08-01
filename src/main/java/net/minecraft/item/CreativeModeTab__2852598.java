package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class CreativeModeTab__2852598 extends CreativeModeTab {
    CreativeModeTab__2852598(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconItem() {
        return Item.STICK.id;
    }
}

