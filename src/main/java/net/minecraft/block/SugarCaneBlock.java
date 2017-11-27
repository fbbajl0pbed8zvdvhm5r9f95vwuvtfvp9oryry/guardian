package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SugarCaneBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.125, 0.0, 0.125, 0.875, 1.0, 0.875);

    protected SugarCaneBlock() {
        super(Material.PLANT, false);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.getOutlineShape(world, blockPos) && world.isAir(blockPos.up())) {
            int i = 1;

            while (world.getBlockState(blockPos.down(i)).getBlock() == this) {
                i++;
            }

            if (i < 3) {
                int j = blockState.get(AGE);
                if (j == 15) {
                    world.setBlockState(blockPos.up(), this.defaultState());
                    world.setBlockState(blockPos, blockState.set(AGE, 0), 4);
                } else {
                    world.setBlockState(blockPos, blockState.set(AGE, j + 1), 4);
                }
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos.down()).getBlock();
        if (block == this) {
            return true;
        }

        if (block == Blocks.GRASS_BLOCK || Block.isDirt(block) || block == Blocks.SAND || block == Blocks.RED_SAND) {
            BlockPos blockPos2 = blockPos.down();

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState blockState2 = world.getBlockState(blockPos2.offset(direction));
                if (blockState2.getMaterial() == Material.WATER || blockState2.getBlock() == Blocks.FROSTED_ICE) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

