package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StoneBlock extends Block {
    public StoneBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Item.byBlock(Blocks.COBBLESTONE);
    }
}

