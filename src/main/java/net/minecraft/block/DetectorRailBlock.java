package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DetectorRailBlock extends AbstractRailBlock {
    public static final EnumProperty<AbstractRailBlock.Shape> SHAPE = EnumProperty.of(
        "shape",
        AbstractRailBlock.Shape.class,
        new Predicate<AbstractRailBlock.Shape>() {
            public boolean apply(@Nullable AbstractRailBlock.Shape shape) {
                return shape != AbstractRailBlock.Shape.NORTH_EAST
                    && shape != AbstractRailBlock.Shape.NORTH_WEST
                    && shape != AbstractRailBlock.Shape.SOUTH_EAST
                    && shape != AbstractRailBlock.Shape.SOUTH_WEST;
            }
        }
    );
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public DetectorRailBlock() {
        super(true);
        this.setDefaultState(this.stateDefinition.any().set(POWERED, false).set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH));
        this.setTicksRandomly(true);
    }

    @Override
    public int getTickRate(World world) {
        return 20;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!world.isClient) {
            if (!blockState.get(POWERED)) {
                this.updateOutputState(world, blockPos, blockState);
            }
        }
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient && blockState.get(POWERED)) {
            this.updateOutputState(world, blockPos, blockState);
        }
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return direction == Direction.UP ? 15 : 0;
        }
    }

    private void updateOutputState(World world, BlockPos blockPos, BlockState blockState) {
        boolean bl = blockState.get(POWERED);
        boolean bl2 = false;
        List<MinecartEntity> list = this.getMinecarts(world, blockPos, MinecartEntity.class);
        if (!list.isEmpty()) {
            bl2 = true;
        }

        if (bl2 && !bl) {
            world.setBlockState(blockPos, blockState.set(POWERED, true), 3);
            this.updateConnectedRails(world, blockPos, blockState, true);
            world.updateNeighbors(blockPos, this, false);
            world.updateNeighbors(blockPos.down(), this, false);
            world.notifyRegionChanged(blockPos, blockPos);
        }

        if (!bl2 && bl) {
            world.setBlockState(blockPos, blockState.set(POWERED, false), 3);
            this.updateConnectedRails(world, blockPos, blockState, false);
            world.updateNeighbors(blockPos, this, false);
            world.updateNeighbors(blockPos.down(), this, false);
            world.notifyRegionChanged(blockPos, blockPos);
        }

        if (bl2) {
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }

        world.updateNeighborComparators(blockPos, this);
    }

    protected void updateConnectedRails(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        AbstractRailBlock.RailNode railNode = new AbstractRailBlock.RailNode(world, blockPos, blockState);

        for (BlockPos blockPos2 : railNode.getConnections()) {
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (blockState2 != null) {
                blockState2.neighborChanged(world, blockPos2, blockState2.getBlock(), blockPos);
            }
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        this.updateOutputState(world, blockPos, blockState);
    }

    @Override
    public Property<AbstractRailBlock.Shape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        if (blockState.get(POWERED)) {
            List<CommandBlockMinecartEntity> list = this.getMinecarts(world, blockPos, CommandBlockMinecartEntity.class);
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

    protected <T extends MinecartEntity> List<T> getMinecarts(World world, BlockPos blockPos, Class<T> class_, Predicate<Entity>... predicates) {
        Box box = this.getBoundsForMinecarts(blockPos);
        return predicates.length != 1 ? world.getEntitiesOfType(class_, box) : world.getEntitiesOfType(class_, box, predicates[0]);
    }

    private Box getBoundsForMinecarts(BlockPos blockPos) {
        float f = 0.2F;
        return new Box(
            blockPos.getX() + 0.2F, blockPos.getY(), blockPos.getZ() + 0.2F, blockPos.getX() + 1 - 0.2F, blockPos.getY() + 1 - 0.2F, blockPos.getZ() + 1 - 0.2F
        );
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(SHAPE, AbstractRailBlock.Shape.byId(i & 7)).set(POWERED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(SHAPE).getId();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                }
            case COUNTERCLOCKWISE_90:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);
                }
            case CLOCKWISE_90:
                switch ((AbstractRailBlock.Shape)blockState.get(SHAPE)) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.EAST_WEST);
                    case EAST_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_SOUTH);
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        AbstractRailBlock.Shape shape = blockState.get(SHAPE);
        switch (blockMirror) {
            case LEFT_RIGHT:
                switch (shape) {
                    case ASCENDING_NORTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_NORTH);
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    default:
                        return super.mirror(blockState, blockMirror);
                }
            case FRONT_BACK:
                switch (shape) {
                    case ASCENDING_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_WEST);
                    case ASCENDING_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.ASCENDING_EAST);
                    case ASCENDING_NORTH:
                    case ASCENDING_SOUTH:
                    default:
                        break;
                    case SOUTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_WEST);
                    case SOUTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.SOUTH_EAST);
                    case NORTH_WEST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_EAST);
                    case NORTH_EAST:
                        return blockState.set(SHAPE, AbstractRailBlock.Shape.NORTH_WEST);
                }
        }

        return super.mirror(blockState, blockMirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE, POWERED);
    }
}

