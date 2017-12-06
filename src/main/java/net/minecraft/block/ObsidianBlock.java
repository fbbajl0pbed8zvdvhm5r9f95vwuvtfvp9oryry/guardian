package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemLike;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ObsidianBlock extends Block {
    public ObsidianBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.OBSIDIAN;
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.BLACK;
    }
}

