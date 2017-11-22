package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ObsidianBlock extends Block {
    public ObsidianBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Item.byBlock(Blocks.OBSIDIAN);
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.BLACK;
    }
}

