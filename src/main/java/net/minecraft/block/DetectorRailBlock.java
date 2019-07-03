package net.minecraft.block;

import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DetectorRailBlock extends AbstractRailBlock {
    public static final EnumProperty<RailShape> SHAPE = net.minecraft.state.property.Properties.RAIL_SHAPE_STRAIGHT;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;

    public DetectorRailBlock(Block.Properties properties) {
        super(true, properties);
        this.setDefaultState(this.stateDefinition.any().set(POWERED, false).set(SHAPE, RailShape.NORTH_SOUTH));
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 20;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient) {
            if (!blockState.get(POWERED)) {
                this.updateOutputState(world, blockPos, blockState);
            }
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient && blockState.get(POWERED)) {
            this.updateOutputState(world, blockPos, blockState);
        }
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return direction == Direction.UP ? 15 : 0;
        }
    }

    private void updateOutputState(World world, BlockPos blockPos, BlockState blockState) {
        boolean bl = blockState.get(POWERED);
        boolean bl2 = false;
        List<MinecartEntity> list = this.getMinecarts(world, blockPos, MinecartEntity.class, null);
        if (!list.isEmpty()) {
            bl2 = true;
        }

        if (bl2 && !bl) {
            BlockState blockState2 = blockState.set(POWERED, true);
            world.setBlockState(blockPos, blockState2, 3);
            this.updateConnectedRails(world, blockPos, blockState2, true);
            world.updateNeighbors(blockPos, this);
            world.updateNeighbors(blockPos.down(), this);
            world.m_22276279(blockPos, blockState, blockState2);
        }

        if (!bl2 && bl) {
            BlockState blockState3 = blockState.set(POWERED, false);
            world.setBlockState(blockPos, blockState3, 3);
            this.updateConnectedRails(world, blockPos, blockState3, false);
            world.updateNeighbors(blockPos, this);
            world.updateNeighbors(blockPos.down(), this);
            world.m_22276279(blockPos, blockState, blockState3);
        }

        if (bl2) {
            world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
        }

        world.updateNeighborComparators(blockPos, this);
    }

    protected void updateConnectedRails(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        RailNode railNode = new RailNode(world, blockPos, blockState);

        for (BlockPos blockPos2 : railNode.getConnections()) {
            BlockState blockState2 = world.getBlockState(blockPos2);
            blockState2.neighborChanged(world, blockPos2, blockState2.getBlock(), blockPos, false);
        }
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            super.onAdded(blockState, world, blockPos, blockState2, bl);
            this.updateOutputState(world, blockPos, blockState);
        }
    }

    @Override
    public Property<RailShape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        if (blockState.get(POWERED)) {
            List<CommandBlockMinecartEntity> list = this.getMinecarts(world, blockPos, CommandBlockMinecartEntity.class, null);
            if (!list.isEmpty()) {
                return list.get(0).getCommandExecutor().getSuccessCount();
            }

            List<MinecartEntity> list2 = this.getMinecarts(world, blockPos, MinecartEntity.class, EntityFilter.INVENTORY);
            if (!list2.isEmpty()) {
                return InventoryMenu.getAnalogSignal((Inventory)list2.get(0));
            }
        }

        return 0;
    }

    protected <T extends MinecartEntity> List<T> getMinecarts(World world, BlockPos blockPos, Class<T> class_, @Nullable Predicate<Entity> predicate) {
        return world.m_07436051(class_, this.getBoundsForMinecarts(blockPos), predicate);
    }

    private Box getBoundsForMinecarts(BlockPos blockPos) {
        float f = 0.2F;
        return new Box(
            blockPos.getX() + 0.2F, blockPos.getY(), blockPos.getZ() + 0.2F, blockPos.getX() + 1 - 0.2F, blockPos.getY() + 1 - 0.2F, blockPos.getZ() + 1 - 0.2F
        );
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                switch ((RailShape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                }
            case COUNTERCLOCKWISE_90:
                switch ((RailShape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_SOUTH);
                }
            case CLOCKWISE_90:
                switch ((RailShape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_SOUTH);
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        RailShape railShape = blockState.get(SHAPE);
        switch (blockMirror) {
            case LEFT_RIGHT:
                switch (railShape) {
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, RailShape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    default:
                        return super.mirror(blockState, blockMirror);
                }
            case FRONT_BACK:
                switch (railShape) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                    case ASCENDING_SOUTH:
                    default:
                        break;
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, RailShape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, RailShape.NORTH_WEST);
                }
        }

        return super.mirror(blockState, blockMirror);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE, POWERED);
    }
}

