package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BookshelfBlock extends Block {
    public BookshelfBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 3;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.BOOK;
    }
}

