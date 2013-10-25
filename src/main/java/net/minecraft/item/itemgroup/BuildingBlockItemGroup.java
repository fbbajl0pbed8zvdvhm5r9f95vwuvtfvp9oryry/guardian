package net.minecraft.item.itemgroup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;

final class BuildingBlockItemGroup extends ItemGroup {
    BuildingBlockItemGroup(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getIconItem() {
        return Item.fromBlock(Blocks.BRICKS);
    }
}

