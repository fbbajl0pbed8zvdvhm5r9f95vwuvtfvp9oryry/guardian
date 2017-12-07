package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class SpreadingSnowyDirtBlock extends PodzolBlock {
    protected SpreadingSnowyDirtBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    private static boolean canBeGrass(World world, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return world.getRawBrightness(blockPos2) >= 4 || world.getBlockState(blockPos2).getOpacity(world, blockPos2) <= 2;
    }

    private static boolean canSpread(World world, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return world.getRawBrightness(blockPos2) >= 4 && world.getBlockState(blockPos2).getOpacity(world, blockPos2) <= 2;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            if (!canBeGrass(world, blockPos)) {
                world.setBlockState(blockPos, Blocks.DIRT.defaultState());
            } else {
                if (world.getRawBrightness(blockPos.up()) >= 9) {
                    for (int i = 0; i < 4; i++) {
                        BlockPos blockPos2 = blockPos.add(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                        if (!world.isLoaded(blockPos2)) {
                            return;
                        }

                        if (world.getBlockState(blockPos2).getBlock() == Blocks.DIRT && canSpread(world, blockPos2)) {
                            world.setBlockState(blockPos2, this.defaultState());
                        }
                    }
                }
            }
        }
    }
}

