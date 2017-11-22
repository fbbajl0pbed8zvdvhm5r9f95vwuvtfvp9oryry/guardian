package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireBlock extends Block {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    public static final BooleanProperty DISARMED = BooleanProperty.of("disarmed");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    private static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = Maps.newEnumMap(Direction.class);
    protected static final VoxelShape ATTACHED_SHAPE = VoxelShapes.block(0.0, 0.0625, 0.0, 1.0, 0.15625, 1.0);
    protected static final VoxelShape FREE_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    private final TripwireHookBlock hook;

    public TripwireBlock(TripwireHookBlock tripwireHookBlock) {
        super(Material.DECORATION, false);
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
        this.setTicksRandomly(true);
        this.hook = tripwireHookBlock;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(ATTACHED) ? ATTACHED_SHAPE : FREE_SHAPE;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return this.defaultState()
            .set(NORTH, this.shouldConnectTo(world.getBlockState(blockPos.north()), Direction.NORTH))
            .set(EAST, this.shouldConnectTo(world.getBlockState(blockPos.east()), Direction.EAST))
            .set(SOUTH, this.shouldConnectTo(world.getBlockState(blockPos.south()), Direction.SOUTH))
            .set(WEST, this.shouldConnectTo(world.getBlockState(blockPos.west()), Direction.WEST));
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction.getAxis().isHorizontal()
            ? blockState.set(PROPERTIES_BY_DIRECTION.get(direction), this.shouldConnectTo(blockState2, direction))
            : blockState;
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
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWERED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    static {
        PROPERTIES_BY_DIRECTION.put(Direction.NORTH, NORTH);
        PROPERTIES_BY_DIRECTION.put(Direction.EAST, EAST);
        PROPERTIES_BY_DIRECTION.put(Direction.SOUTH, SOUTH);
        PROPERTIES_BY_DIRECTION.put(Direction.WEST, WEST);
    }
}

