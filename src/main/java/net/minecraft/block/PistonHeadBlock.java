package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.PistonType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends FacingBlock {
    public static final EnumProperty<PistonType> TYPE = net.minecraft.state.property.Properties.PISTON_TYPE;
    public static final BooleanProperty SHORT = net.minecraft.state.property.Properties.SHORT;
    protected static final VoxelShape EAST_SHAPE = Block.block(12.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(0.0, 0.0, 0.0, 4.0, 16.0, 16.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(0.0, 0.0, 12.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape NORTH_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 16.0, 4.0);
    protected static final VoxelShape UP_SHAPE = Block.block(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape DOWN_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);
    protected static final VoxelShape UP_ARM_SHAPE = Block.block(6.0, -4.0, 6.0, 10.0, 12.0, 10.0);
    protected static final VoxelShape DOWN_ARM_SHAPE = Block.block(6.0, 4.0, 6.0, 10.0, 20.0, 10.0);
    protected static final VoxelShape SOUTH_ARM_SHAPE = Block.block(6.0, 6.0, -4.0, 10.0, 10.0, 12.0);
    protected static final VoxelShape NORTH_ARM_SHAPE = Block.block(6.0, 6.0, 4.0, 10.0, 10.0, 20.0);
    protected static final VoxelShape EAST_ARM_SHAPE = Block.block(-4.0, 6.0, 6.0, 12.0, 10.0, 10.0);
    protected static final VoxelShape WEST_ARM_SHAPE = Block.block(4.0, 6.0, 6.0, 20.0, 10.0, 10.0);
    protected static final VoxelShape SHORT_UP_ARM_SHAPE = Block.block(6.0, 0.0, 6.0, 10.0, 12.0, 10.0);
    protected static final VoxelShape SHORT_DOWN_ARM_SHAPE = Block.block(6.0, 4.0, 6.0, 10.0, 16.0, 10.0);
    protected static final VoxelShape SHORT_SOUTH_ARM_SHAPE = Block.block(6.0, 6.0, 0.0, 10.0, 10.0, 12.0);
    protected static final VoxelShape SHORT_NORTH_ARM_SHAPE = Block.block(6.0, 6.0, 4.0, 10.0, 10.0, 16.0);
    protected static final VoxelShape SHORT_EAST_ARM_SHAPE = Block.block(0.0, 6.0, 6.0, 12.0, 10.0, 10.0);
    protected static final VoxelShape SHORT_WEST_ARM_SHAPE = Block.block(4.0, 6.0, 6.0, 16.0, 10.0, 10.0);

    public PistonHeadBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonType.NORMAL).set(SHORT, false));
    }

    private VoxelShape getHeadShape(BlockState blockState) {
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
            default:
                return DOWN_SHAPE;
            case UP:
                return UP_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.or(this.getHeadShape(blockState), this.getArmShape(blockState));
    }

    private VoxelShape getArmShape(BlockState blockState) {
        boolean bl = blockState.get(SHORT);
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
            default:
                return bl ? SHORT_DOWN_ARM_SHAPE : DOWN_ARM_SHAPE;
            case UP:
                return bl ? SHORT_UP_ARM_SHAPE : UP_ARM_SHAPE;
            case NORTH:
                return bl ? SHORT_NORTH_ARM_SHAPE : NORTH_ARM_SHAPE;
            case SOUTH:
                return bl ? SHORT_SOUTH_ARM_SHAPE : SOUTH_ARM_SHAPE;
            case WEST:
                return bl ? SHORT_WEST_ARM_SHAPE : WEST_ARM_SHAPE;
            case EAST:
                return bl ? SHORT_EAST_ARM_SHAPE : EAST_ARM_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(FACING) == Direction.UP;
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (!world.isClient && playerEntity.abilities.creativeMode) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
                world.removeBlock(blockPos2);
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2, bl);
            Direction direction = blockState.get(FACING).getOpposite();
            blockPos = blockPos.offset(direction);
            BlockState blockState3 = world.getBlockState(blockPos);
            if ((blockState3.getBlock() == Blocks.PISTON || blockState3.getBlock() == Blocks.STICKY_PISTON) && blockState3.get(PistonBaseBlock.EXTENDED)) {
                dropItems(blockState3, world, blockPos);
                world.removeBlock(blockPos);
            }
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction.getOpposite() == blockState.get(FACING) && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.offset(blockState.get(FACING).getOpposite())).getBlock();
        return block == Blocks.PISTON || block == Blocks.STICKY_PISTON || block == Blocks.MOVING_BLOCK;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (blockState.canSurvive(world, blockPos)) {
            BlockPos blockPos3 = blockPos.offset(blockState.get(FACING).getOpposite());
            world.getBlockState(blockPos3).neighborChanged(world, blockPos3, block, blockPos2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(blockState.get(TYPE) == PistonType.STICKY ? Blocks.STICKY_PISTON : Blocks.PISTON);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TYPE, SHORT);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == blockState.get(FACING) ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

