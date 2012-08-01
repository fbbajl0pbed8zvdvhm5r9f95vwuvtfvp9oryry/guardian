package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;

public class ClayBlock extends Block {
    public ClayBlock(int var1, int var2) {
        super(var1, var2, Material.CLAY);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.CLAY.id;
    }

    @Override
    public int getDropCount(Random var1) {
        return 4;
    }
}

