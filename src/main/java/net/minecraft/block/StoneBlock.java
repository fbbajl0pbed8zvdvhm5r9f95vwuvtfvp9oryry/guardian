package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class StoneBlock extends Block {
    public StoneBlock(int var1, int var2) {
        super(var1, var2, Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.STONE_BRICKS.id;
    }
}

