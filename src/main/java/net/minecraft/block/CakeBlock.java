package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class CakeBlock extends Block {
    public static final IntegerProperty BITES = net.minecraft.state.property.Properties.BITES;
    protected static final VoxelShape[] SHAPES = new VoxelShape[]{
        Block.block(1.0, 0.0, 1.0, 15.0, 8.0, 15.0),
        Block.block(3.0, 0.0, 1.0, 15.0, 8.0, 15.0),
        Block.block(5.0, 0.0, 1.0, 15.0, 8.0, 15.0),
        Block.block(7.0, 0.0, 1.0, 15.0, 8.0, 15.0),
        Block.block(9.0, 0.0, 1.0, 15.0, 8.0, 15.0),
        Block.block(11.0, 0.0, 1.0, 15.0, 8.0, 15.0),
        Block.block(13.0, 0.0, 1.0, 15.0, 8.0, 15.0)
    };

    protected CakeBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(BITES, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES[blockState.get(BITES)];
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!world.isClient) {
            return this.eat(world, blockPos, blockState, playerEntity);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        return this.eat(world, blockPos, blockState, playerEntity) || itemStack.isEmpty();
    }

    private boolean eat(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (!playerEntity.canEat(false)) {
            return false;
        }

        playerEntity.incrementStat(Stats.CAKE_SLICES_EATEN);
        playerEntity.getHungerManager().add(2, 0.1F);
        int i = blockState.get(BITES);
        if (i < 6) {
            worldAccess.setBlockState(blockPos, blockState.set(BITES, i + 1), 3);
        } else {
            worldAccess.removeBlock(blockPos);
        }

        return true;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos.down()).getMaterial().isSolid();
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return (7 - blockState.get(BITES)) * 2;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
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

