package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock__Variant;

final class CreativeModeTab__3500928 extends CreativeModeTab {
    CreativeModeTab__3500928(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getIconItem() {
        return Item.byBlock(Blocks.DOUBLE_PLANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconMetadata() {
        return DoublePlantBlock__Variant.PAEONIA.getId();
    }
}

