package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneWireBlock extends Block {
    public static final EnumProperty<RedstoneWireBlock.ConnectionSide> NORTH = EnumProperty.of("north", RedstoneWireBlock.ConnectionSide.class);
    public static final EnumProperty<RedstoneWireBlock.ConnectionSide> EAST = EnumProperty.of("east", RedstoneWireBlock.ConnectionSide.class);
    public static final EnumProperty<RedstoneWireBlock.ConnectionSide> SOUTH = EnumProperty.of("south", RedstoneWireBlock.ConnectionSide.class);
    public static final EnumProperty<RedstoneWireBlock.ConnectionSide> WEST = EnumProperty.of("west", RedstoneWireBlock.ConnectionSide.class);
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    public static final Map<Direction, EnumProperty<RedstoneWireBlock.ConnectionSide>> CONNECTION_PROPERTIES = Maps.newEnumMap(Direction.class);
    protected static final VoxelShape[] SHAPES = new VoxelShape[]{
        VoxelShapes.block(0.1875, 0.0, 0.1875, 0.8125, 0.0625, 0.8125),
        VoxelShapes.block(0.1875, 0.0, 0.1875, 0.8125, 0.0625, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.1875, 0.8125, 0.0625, 0.8125),
        VoxelShapes.block(0.0, 0.0, 0.1875, 0.8125, 0.0625, 1.0),
        VoxelShapes.block(0.1875, 0.0, 0.0, 0.8125, 0.0625, 0.8125),
        VoxelShapes.block(0.1875, 0.0, 0.0, 0.8125, 0.0625, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 0.8125, 0.0625, 0.8125),
        VoxelShapes.block(0.0, 0.0, 0.0, 0.8125, 0.0625, 1.0),
        VoxelShapes.block(0.1875, 0.0, 0.1875, 1.0, 0.0625, 0.8125),
        VoxelShapes.block(0.1875, 0.0, 0.1875, 1.0, 0.0625, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.1875, 1.0, 0.0625, 0.8125),
        VoxelShapes.block(0.0, 0.0, 0.1875, 1.0, 0.0625, 1.0),
        VoxelShapes.block(0.1875, 0.0, 0.0, 1.0, 0.0625, 0.8125),
        VoxelShapes.block(0.1875, 0.0, 0.0, 1.0, 0.0625, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.0625, 0.8125),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.0625, 1.0)
    };
    private boolean shouldSignal = true;
    private final Set<BlockPos> neighborsToUpdate = Sets.newHashSet();

    public RedstoneWireBlock() {
        super(Material.DECORATION, false);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(NORTH, RedstoneWireBlock.ConnectionSide.NONE)
                .set(EAST, RedstoneWireBlock.ConnectionSide.NONE)
                .set(SOUTH, RedstoneWireBlock.ConnectionSide.NONE)
                .set(WEST, RedstoneWireBlock.ConnectionSide.NONE)
                .set(POWER, 0)
        );
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[getShapeIndex(blockState)];
    }

    private static int getShapeIndex(BlockState blockState) {
        int i = 0;
        boolean bl = blockState.get(NORTH) != RedstoneWireBlock.ConnectionSide.NONE;
        boolean bl2 = blockState.get(EAST) != RedstoneWireBlock.ConnectionSide.NONE;
        boolean bl3 = blockState.get(SOUTH) != RedstoneWireBlock.ConnectionSide.NONE;
        boolean bl4 = blockState.get(WEST) != RedstoneWireBlock.ConnectionSide.NONE;
        if (bl || bl3 && !bl && !bl2 && !bl4) {
            i |= 1 << Direction.NORTH.getIdHorizontal();
        }

        if (bl2 || bl4 && !bl && !bl2 && !bl3) {
            i |= 1 << Direction.EAST.getIdHorizontal();
        }

        if (bl3 || bl && !bl2 && !bl3 && !bl4) {
            i |= 1 << Direction.SOUTH.getIdHorizontal();
        }

        if (bl4 || bl2 && !bl && !bl3 && !bl4) {
            i |= 1 << Direction.WEST.getIdHorizontal();
        }

        return i;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return this.defaultState()
            .set(WEST, this.getConnection(world, blockPos, Direction.WEST))
            .set(EAST, this.getConnection(world, blockPos, Direction.EAST))
            .set(NORTH, this.getConnection(world, blockPos, Direction.NORTH))
            .set(SOUTH, this.getConnection(world, blockPos, Direction.SOUTH));
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        if (direction == Direction.DOWN) {
            return blockState;
        } else {
            return direction == Direction.UP
                ? blockState.set(WEST, this.getConnection(world, blockPos, Direction.WEST))
                    .set(EAST, this.getConnection(world, blockPos, Direction.EAST))
                    .set(NORTH, this.getConnection(world, blockPos, Direction.NORTH))
                    .set(SOUTH, this.getConnection(world, blockPos, Direction.SOUTH))
                : blockState.set(CONNECTION_PROPERTIES.get(direction), this.getConnection(world, blockPos, direction));
        }
    }

    @Override
    public void updateIndirectNeighborShapes(BlockState blockState, World world, BlockPos blockPos, int i) {
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                RedstoneWireBlock.ConnectionSide connectionSide = blockState.get(CONNECTION_PROPERTIES.get(direction));
                if (connectionSide != RedstoneWireBlock.ConnectionSide.NONE) {
                    pooledMutable.set(blockPos).move(direction).move(Direction.DOWN);
                    BlockState blockState2 = world.getBlockState(pooledMutable);
                    BlockState blockState3 = blockState2.updateShape(direction.getOpposite(), blockState, world, pooledMutable, blockPos);
                    updateOrBreak(blockState2, blockState3, world, pooledMutable, i);
                }

                if (connectionSide == RedstoneWireBlock.ConnectionSide.UP) {
                    pooledMutable.set(blockPos).move(direction).move(Direction.UP);
                    BlockState blockState4 = world.getBlockState(pooledMutable);
                    BlockState blockState5 = blockState4.updateShape(direction.getOpposite(), blockState, world, pooledMutable, blockPos);
                    updateOrBreak(blockState4, blockState5, world, pooledMutable, i);
                }
            }
        } finally {
            pooledMutable.release();
        }
    }

    private RedstoneWireBlock.ConnectionSide getConnection(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = worldView.getBlockState(blockPos.offset(direction));
        if (!shouldConnectTo(worldView.getBlockState(blockPos2), direction)
            && (blockState.isSolid() || !shouldConnectTo(worldView.getBlockState(blockPos2.down())))) {
            BlockState blockState2 = worldView.getBlockState(blockPos.up());
            if (!blockState2.isSolid()) {
                boolean bl = worldView.getBlockState(blockPos2).isFullBlock() || worldView.getBlockState(blockPos2).getBlock() == Blocks.GLOWSTONE;
                if (bl && shouldConnectTo(worldView.getBlockState(blockPos2.up()))) {
                    if (blockState.blocksAmbientLight()) {
                        return RedstoneWireBlock.ConnectionSide.UP;
                    }

                    return RedstoneWireBlock.ConnectionSide.SIDE;
                }
            }

            return RedstoneWireBlock.ConnectionSide.NONE;
        } else {
            return RedstoneWireBlock.ConnectionSide.SIDE;
        }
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
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        return blockState2.isFullBlock() || blockState2.getBlock() == Blocks.GLOWSTONE;
    }

    private BlockState updatePower(World world, BlockPos blockPos, BlockState blockState) {
        blockState = this.doUpdatePower(world, blockPos, blockPos, blockState);
        List<BlockPos> list = Lists.newArrayList(this.neighborsToUpdate);
        this.neighborsToUpdate.clear();

        for (BlockPos blockPos2 : list) {
            world.updateNeighbors(blockPos2, this);
        }

        return blockState;
    }

    private BlockState doUpdatePower(World world, BlockPos blockPos, BlockPos blockPos2, BlockState blockState) {
        BlockState blockState2 = blockState;
        int i = blockState2.get(POWER);
        int j = 0;
        j = this.getHighestWirePower(world, blockPos2, j);
        this.shouldSignal = false;
        int k = world.getNeighborSignal(blockPos);
        this.shouldSignal = true;
        if (k > 0 && k > j - 1) {
            j = k;
        }

        int l = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos3 = blockPos.offset(direction);
            boolean bl = blockPos3.getX() != blockPos2.getX() || blockPos3.getZ() != blockPos2.getZ();
            if (bl) {
                l = this.getHighestWirePower(world, blockPos3, l);
            }

            if (world.getBlockState(blockPos3).isSolid() && !world.getBlockState(blockPos.up()).isSolid()) {
                if (bl && blockPos.getY() >= blockPos2.getY()) {
                    l = this.getHighestWirePower(world, blockPos3.up(), l);
                }
            } else if (!world.getBlockState(blockPos3).isSolid() && bl && blockPos.getY() <= blockPos2.getY()) {
                l = this.getHighestWirePower(world, blockPos3.down(), l);
            }
        }

        if (l > j) {
            j = l - 1;
        } else if (j > 0) {
            j--;
        } else {
            j = 0;
        }

        if (k > j - 1) {
            j = k;
        }

        if (i != j) {
            blockState = blockState.set(POWER, j);
            if (world.getBlockState(blockPos) == blockState2) {
                world.setBlockState(blockPos, blockState, 2);
            }

            this.neighborsToUpdate.add(blockPos);

            for (Direction direction2 : Direction.values()) {
                this.neighborsToUpdate.add(blockPos.offset(direction2));
            }
        }

        return blockState;
    }

    private void updateNeighborsOfWire(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock() == this) {
            world.updateNeighbors(blockPos, this);

            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this);
            }
        }
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock() && !world.isClient) {
            this.updatePower(world, blockPos, blockState);

            for (Direction direction : Direction.Plane.VERTICAL) {
                world.updateNeighbors(blockPos.offset(direction), this);
            }

            for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                this.updateNeighborsOfWire(world, blockPos.offset(direction2));
            }

            for (Direction direction3 : Direction.Plane.HORIZONTAL) {
                BlockPos blockPos2 = blockPos.offset(direction3);
                if (world.getBlockState(blockPos2).isSolid()) {
                    this.updateNeighborsOfWire(world, blockPos2.up());
                } else {
                    this.updateNeighborsOfWire(world, blockPos2.down());
                }
            }
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2);
            if (!world.isClient) {
                for (Direction direction : Direction.values()) {
                    world.updateNeighbors(blockPos.offset(direction), this);
                }

                this.updatePower(world, blockPos, blockState);

                for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                    this.updateNeighborsOfWire(world, blockPos.offset(direction2));
                }

                for (Direction direction3 : Direction.Plane.HORIZONTAL) {
                    BlockPos blockPos2 = blockPos.offset(direction3);
                    if (world.getBlockState(blockPos2).isSolid()) {
                        this.updateNeighborsOfWire(world, blockPos2.up());
                    } else {
                        this.updateNeighborsOfWire(world, blockPos2.down());
                    }
                }
            }
        }
    }

    private int getHighestWirePower(World world, BlockPos blockPos, int i) {
        if (world.getBlockState(blockPos).getBlock() != this) {
            return i;
        }

        int j = world.getBlockState(blockPos).get(POWER);
        return j > i ? j : i;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            if (blockState.getOutlineShape(world, blockPos)) {
                this.updatePower(world, blockPos, blockState);
            } else {
                blockState.dropItems(world, blockPos, 0);
                world.removeBlock(blockPos);
            }
        }
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return !this.shouldSignal ? 0 : blockState.getSignal(worldView, blockPos, direction);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!this.shouldSignal) {
            return 0;
        }

        int i = blockState.get(POWER);
        if (i == 0) {
            return 0;
        }

        if (direction == Direction.UP) {
            return i;
        }

        EnumSet<Direction> enumSet = EnumSet.noneOf(Direction.class);

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (this.connectsTo(worldView, blockPos, direction2)) {
                enumSet.add(direction2);
            }
        }

        if (direction.getAxis().isHorizontal() && enumSet.isEmpty()) {
            return i;
        } else {
            return enumSet.contains(direction) && !enumSet.contains(direction.counterClockwiseY()) && !enumSet.contains(direction.clockwiseY()) ? i : 0;
        }
    }

    private boolean connectsTo(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = worldView.getBlockState(blockPos2);
        boolean bl = blockState.isSolid();
        boolean bl2 = worldView.getBlockState(blockPos.up()).isSolid();
        if (!bl2 && bl && shouldConnectTo(worldView, blockPos2.up())) {
            return true;
        } else if (shouldConnectTo(blockState, direction)) {
            return true;
        } else {
            return blockState.getBlock() == Blocks.REPEATER && blockState.get(DiodeBlock.POWERED) && blockState.get(DiodeBlock.FACING) == direction
                ? true
                : !bl && shouldConnectTo(worldView, blockPos2.down());
        }
    }

    protected static boolean shouldConnectTo(WorldView worldView, BlockPos blockPos) {
        return shouldConnectTo(worldView.getBlockState(blockPos));
    }

    protected static boolean shouldConnectTo(BlockState blockState) {
        return shouldConnectTo(blockState, null);
    }

    protected static boolean shouldConnectTo(BlockState blockState, @Nullable Direction direction) {
        Block block = blockState.getBlock();
        if (block == Blocks.REDSTONE_WIRE) {
            return true;
        } else if (blockState.getBlock() == Blocks.REPEATER) {
            Direction direction2 = blockState.get(RepeaterBlock.FACING);
            return direction2 == direction || direction2.getOpposite() == direction;
        } else {
            return Blocks.OBSERVER == blockState.getBlock()
                ? direction == blockState.get(ObserverBlock.FACING)
                : blockState.isSignalSource() && direction != null;
        }
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return this.shouldSignal;
    }

    @Environment(EnvType.CLIENT)
    public static int getColorForPower(int i) {
        float f = i / 15.0F;
        float g = f * 0.6F + 0.4F;
        if (i == 0) {
            g = 0.3F;
        }

        float h = f * f * 0.7F - 0.5F;
        float j = f * f * 0.6F - 0.7F;
        if (h < 0.0F) {
            h = 0.0F;
        }

        if (j < 0.0F) {
            j = 0.0F;
        }

        int k = MathHelper.clamp((int)(g * 255.0F), 0, 255);
        int l = MathHelper.clamp((int)(h * 255.0F), 0, 255);
        int m = MathHelper.clamp((int)(j * 255.0F), 0, 255);
        return 0xFF000000 | k << 16 | l << 8 | m;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        int i = blockState.get(POWER);
        if (i != 0) {
            double d = blockPos.getX() + 0.5 + (random.nextFloat() - 0.5) * 0.2;
            double e = blockPos.getY() + 0.0625F;
            double f = blockPos.getZ() + 0.5 + (random.nextFloat() - 0.5) * 0.2;
            float g = i / 15.0F;
            float h = g * 0.6F + 0.4F;
            float j = Math.max(0.0F, g * g * 0.7F - 0.5F);
            float k = Math.max(0.0F, g * g * 0.6F - 0.7F);
            world.addParticle(new DustParticleOptions(h, j, k, 1.0F), d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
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
        return new StateDefinition(this, NORTH, EAST, SOUTH, WEST, POWER);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    static {
        CONNECTION_PROPERTIES.put(Direction.NORTH, NORTH);
        CONNECTION_PROPERTIES.put(Direction.EAST, EAST);
        CONNECTION_PROPERTIES.put(Direction.SOUTH, SOUTH);
        CONNECTION_PROPERTIES.put(Direction.WEST, WEST);
    }

    public enum ConnectionSide implements StringSerializable {
        UP("up"),
        SIDE("side"),
        NONE("none");

        private final String name;

        ConnectionSide(String string) {
            this.name = string;
        }

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this.name;
        }
    }
}

