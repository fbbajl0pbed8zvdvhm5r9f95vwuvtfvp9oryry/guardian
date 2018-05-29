package net.minecraft.block;

import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class TripwireBlock extends Block {
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    public static final BooleanProperty ATTACHED = net.minecraft.state.property.Properties.ATTACHED;
    public static final BooleanProperty DISARMED = net.minecraft.state.property.Properties.DISARMED;
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    private static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = PaneBlock.PROPERTIES_BY_DIRECTION;
    protected static final VoxelShape ATTACHED_SHAPE = VoxelShapes.block(0.0, 0.0625, 0.0, 1.0, 0.15625, 1.0);
    protected static final VoxelShape FREE_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    private final TripwireHookBlock hook;

    public TripwireBlock(TripwireHookBlock tripwireHookBlock, Block.Properties properties) {
        super(properties);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(POWERED, false)
                .set(ATTACHED, false)
                .set(DISARMED, false)
                .set(NORTH, false)
                .set(EAST, false)
                .set(SOUTH, false)
                .set(WEST, false)
        );
        this.hook = tripwireHookBlock;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(ATTACHED) ? ATTACHED_SHAPE : FREE_SHAPE;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return this.defaultState()
            .set(NORTH, this.shouldConnectTo(blockView.getBlockState(blockPos.north()), Direction.NORTH))
            .set(EAST, this.shouldConnectTo(blockView.getBlockState(blockPos.east()), Direction.EAST))
            .set(SOUTH, this.shouldConnectTo(blockView.getBlockState(blockPos.south()), Direction.SOUTH))
            .set(WEST, this.shouldConnectTo(blockView.getBlockState(blockPos.west()), Direction.WEST));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction.getAxis().isHorizontal()
            ? blockState.set(PROPERTIES_BY_DIRECTION.get(direction), this.shouldConnectTo(blockState2, direction))
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            this.updateTripwireHooks(world, blockPos, blockState);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            this.updateTripwireHooks(world, blockPos, blockState.set(POWERED, true));
        }
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (!world.isClient && !playerEntity.getItemInMainHand().isEmpty() && playerEntity.getItemInMainHand().getItem() == Items.SHEARS) {
            world.setBlockState(blockPos, blockState.set(DISARMED, true), 4);
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    private void updateTripwireHooks(World world, BlockPos blockPos, BlockState blockState) {
        for (Direction direction : new Direction[]{Direction.SOUTH, Direction.WEST}) {
            for (int i = 1; i < 42; i++) {
                BlockPos blockPos2 = blockPos.offset(direction, i);
                BlockState blockState2 = world.getBlockState(blockPos2);
                if (blockState2.getBlock() == this.hook) {
                    if (blockState2.get(TripwireHookBlock.FACING) == direction.getOpposite()) {
                        this.hook.updateState(world, blockPos2, blockState2, false, true, i, blockState);
                    }
                    break;
                }

                if (blockState2.getBlock() != this) {
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient) {
            if (!blockState.get(POWERED)) {
                this.updateOutputState(world, blockPos);
            }
        }
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            if (world.getBlockState(blockPos).get(POWERED)) {
                this.updateOutputState(world, blockPos);
            }
        }
    }

    private void updateOutputState(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        boolean bl = blockState.get(POWERED);
        boolean bl2 = false;
        List<? extends Entity> list = world.getEntities(null, blockState.getShape(world, blockPos).bounds().move(blockPos));
        if (!list.isEmpty()) {
            for (Entity entity : list) {
                if (!entity.canAvoidTraps()) {
                    bl2 = true;
                    break;
                }
            }
        }

        if (bl2 != bl) {
            blockState = blockState.set(POWERED, bl2);
            world.setBlockState(blockPos, blockState, 3);
            this.updateTripwireHooks(world, blockPos, blockState);
        }

        if (bl2) {
            world.getBlockTicks().scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    public boolean shouldConnectTo(BlockState blockState, Direction direction) {
        Block block = blockState.getBlock();
        return block == this.hook ? blockState.get(TripwireHookBlock.FACING) == direction.getOpposite() : block == this;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                return blockState.set(NORTH, blockState.get(SOUTH))
                    .set(EAST, blockState.get(WEST))
                    .set(SOUTH, blockState.get(NORTH))
                    .set(WEST, blockState.get(EAST));
            case COUNTERCLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(EAST))
                    .set(EAST, blockState.get(SOUTH))
                    .set(SOUTH, blockState.get(WEST))
                    .set(WEST, blockState.get(NORTH));
            case CLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(WEST))
                    .set(EAST, blockState.get(NORTH))
                    .set(SOUTH, blockState.get(EAST))
                    .set(WEST, blockState.get(SOUTH));
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        switch (blockMirror) {
            case LEFT_RIGHT:
                return blockState.set(NORTH, blockState.get(SOUTH)).set(SOUTH, blockState.get(NORTH));
            case FRONT_BACK:
                return blockState.set(EAST, blockState.get(WEST)).set(WEST, blockState.get(EAST));
            default:
                return super.mirror(blockState, blockMirror);
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

