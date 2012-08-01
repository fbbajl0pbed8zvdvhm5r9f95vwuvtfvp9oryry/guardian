package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class CreativeModeTab__3440186 extends CreativeModeTab {
    CreativeModeTab__3440186(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconItem() {
        return Item.APPLE.id;
    }
}

