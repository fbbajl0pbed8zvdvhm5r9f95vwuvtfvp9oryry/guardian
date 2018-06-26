package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class ChorusPlantBlock extends PipeBlock {
    protected ChorusPlantBlock(Block.Properties properties) {
        super(0.3125F, properties);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(UP, false).set(DOWN, false));
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.getPlacementState(blockPlaceContext.getWorld(), blockPlaceContext.getPos());
    }

    public BlockState getPlacementState(BlockView blockView, BlockPos blockPos) {
        Block block = blockView.getBlockState(blockPos.down()).getBlock();
        Block block2 = blockView.getBlockState(blockPos.up()).getBlock();
        Block block3 = blockView.getBlockState(blockPos.north()).getBlock();
        Block block4 = blockView.getBlockState(blockPos.east()).getBlock();
        Block block5 = blockView.getBlockState(blockPos.south()).getBlock();
        Block block6 = blockView.getBlockState(blockPos.west()).getBlock();
        return this.defaultState()
            .set(DOWN, block == this || block == Blocks.CHORUS_FLOWER || block == Blocks.END_STONE)
            .set(UP, block2 == this || block2 == Blocks.CHORUS_FLOWER)
            .set(NORTH, block3 == this || block3 == Blocks.CHORUS_FLOWER)
            .set(EAST, block4 == this || block4 == Blocks.CHORUS_FLOWER)
            .set(SOUTH, block5 == this || block5 == Blocks.CHORUS_FLOWER)
            .set(WEST, block6 == this || block6 == Blocks.CHORUS_FLOWER);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        } else {
            Block block = blockState2.getBlock();
            boolean bl = block == this || block == Blocks.CHORUS_FLOWER || direction == Direction.DOWN && block == Blocks.END_STONE;
            return blockState.set(PROPERTIES_BY_DIRECTION.get(direction), bl);
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.CHORUS_FRUIT;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return random.nextInt(2);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        boolean bl = !worldView.getBlockState(blockPos.up()).isAir() && !blockState2.isAir();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            Block block = worldView.getBlockState(blockPos2).getBlock();
            if (block == this) {
                if (bl) {
                    return false;
                }

                Block block2 = worldView.getBlockState(blockPos2.down()).getBlock();
                if (block2 == this || block2 == Blocks.END_STONE) {
                    return true;
                }
            }
        }

        Block block3 = blockState2.getBlock();
        return block3 == this || block3 == Blocks.END_STONE;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

