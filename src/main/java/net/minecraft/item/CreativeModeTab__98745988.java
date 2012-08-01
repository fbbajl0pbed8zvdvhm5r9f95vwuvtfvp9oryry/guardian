package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

final class CreativeModeTab__98745988 extends CreativeModeTab {
    CreativeModeTab__98745988(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconItem() {
        return Block.POWERED_RAIL.id;
    }
}

