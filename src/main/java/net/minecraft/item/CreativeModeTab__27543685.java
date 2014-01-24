package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;

final class CreativeModeTab__27543685 extends CreativeModeTab {
    CreativeModeTab__27543685(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getIconItem() {
        return Item.byBlock(Blocks.BRICKS);
    }
}

