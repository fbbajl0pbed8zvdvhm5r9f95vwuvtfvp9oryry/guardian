package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;

final class class_4565 extends ItemGroup {
    class_4565(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getIconItem() {
        return Item.fromBlock(Blocks.DOUBLE_PLANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconMeta() {
        return class_2184.PAEONIA.method_8755();
    }
}

