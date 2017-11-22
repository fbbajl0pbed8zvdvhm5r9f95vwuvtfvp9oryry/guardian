package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrassBlock extends SpreadingSnowyDirtBlock implements Fertilizable {
    public GrassBlock() {
        super(Material.GRASS, Material.GRASS.getColor());
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = Blocks.GRASS.defaultState();

        label37:
        for (int i = 0; i < 128; i++) {
            BlockPos blockPos3 = blockPos2;

            for (int j = 0; j < i / 16; j++) {
                blockPos3 = blockPos3.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                if (world.getBlockState(blockPos3.down()).getBlock() != Blocks.GRASS_BLOCK || world.getBlockState(blockPos3).isSolid()) {
                    continue label37;
                }
            }

            if (world.getBlockState(blockPos3).isAir()) {
                BlockState blockState3 = random.nextInt(8) == 0 ? world.getBiome(blockPos3).getRandomFlower(random, blockPos3) : blockState2;
                if (blockState3.getOutlineShape(world, blockPos3)) {
                    world.setBlockState(blockPos3, blockState3, 3);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return VoxelShapes.block();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }
}

