package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowBlock extends Block {
    protected SnowBlock() {
        super(Material.SNOW);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.SNOWBALL;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 4;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.getLight(LightType.BLOCK, blockPos) > 11) {
            blockState.dropItems(world, blockPos, 0);
            world.removeBlock(blockPos);
        }
    }
}

