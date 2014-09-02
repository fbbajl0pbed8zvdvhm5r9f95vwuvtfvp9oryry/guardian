package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;

public class ClayBlock extends Block {
    public ClayBlock() {
        super(Material.CLAY);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.CLAY_BALL;
    }

    @Override
    public int getDropCount(Random var1) {
        return 4;
    }
}

