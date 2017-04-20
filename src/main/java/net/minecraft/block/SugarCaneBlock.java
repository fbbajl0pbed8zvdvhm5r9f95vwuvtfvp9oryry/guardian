package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SugarCaneBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);
    protected static final Box SHAPE = new Box(0.125, 0.0, 0.125, 0.875, 1.0, 0.875);

    protected SugarCaneBlock() {
        super(Material.PLANT);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (world.getBlockState(blockPos.down()).getBlock() == Blocks.REEDS || this.canSurviveOrBreak(world, blockPos, blockState)) {
            if (world.isAir(blockPos.up())) {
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
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos.down()).getBlock();
        if (block == this) {
            return true;
        }

        if (block != Blocks.GRASS && block != Blocks.DIRT && block != Blocks.SAND) {
            return false;
        }

        BlockPos blockPos2 = blockPos.down();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState blockState = world.getBlockState(blockPos2.offset(direction));
            if (blockState.getMaterial() == Material.WATER || blockState.getBlock() == Blocks.FROSTED_ICE) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.canSurviveOrBreak(world, blockPos, blockState);
    }

    protected final boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (this.canSurvive(world, blockPos)) {
            return true;
        }

        this.dropItems(world, blockPos, blockState, 0);
        world.removeBlock(blockPos);
        return false;
    }

    public boolean canSurvive(World world, BlockPos blockPos) {
        return this.canBePlaced(world, blockPos);
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.REEDS;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.REEDS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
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

