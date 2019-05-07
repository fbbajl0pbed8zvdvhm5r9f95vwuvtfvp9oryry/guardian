package net.minecraft.block;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_95330409;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class PaneBlock extends Block implements C_95330409 {
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    protected static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = PipeBlock.PROPERTIES_BY_DIRECTION
        .entrySet()
        .stream()
        .filter(entry -> entry.getKey().getAxis().isHorizontal())
        .collect(Utils.mapCollector());
    protected final VoxelShape[] shapes;
    protected final VoxelShape[] collisionShapes;
    private final Object2IntMap<BlockState> f_31407812 = new Object2IntOpenHashMap<>();

    protected PaneBlock(float f, float g, float h, float i, float j, Block.Properties properties) {
        super(properties);
        this.shapes = this.makeShapes(f, g, j, 0.0F, j);
        this.collisionShapes = this.makeShapes(f, g, h, 0.0F, i);
    }

    protected VoxelShape[] makeShapes(float f, float g, float h, float i, float j) {
        float k = 8.0F - f;
        float l = 8.0F + f;
        float m = 8.0F - g;
        float n = 8.0F + g;
        VoxelShape voxelShape = Block.block(k, 0.0, k, l, h, l);
        VoxelShape voxelShape2 = Block.block(m, i, 0.0, n, j, n);
        VoxelShape voxelShape3 = Block.block(m, i, m, n, j, 16.0);
        VoxelShape voxelShape4 = Block.block(0.0, i, m, n, j, n);
        VoxelShape voxelShape5 = Block.block(m, i, m, 16.0, j, n);
        VoxelShape voxelShape6 = VoxelShapes.or(voxelShape2, voxelShape5);
        VoxelShape voxelShape7 = VoxelShapes.or(voxelShape3, voxelShape4);
        VoxelShape[] voxelShapes = new VoxelShape[]{
            VoxelShapes.empty(),
            voxelShape3,
            voxelShape4,
            voxelShape7,
            voxelShape2,
            VoxelShapes.or(voxelShape3, voxelShape2),
            VoxelShapes.or(voxelShape4, voxelShape2),
            VoxelShapes.or(voxelShape7, voxelShape2),
            voxelShape5,
            VoxelShapes.or(voxelShape3, voxelShape5),
            VoxelShapes.or(voxelShape4, voxelShape5),
            VoxelShapes.or(voxelShape7, voxelShape5),
            voxelShape6,
            VoxelShapes.or(voxelShape3, voxelShape6),
            VoxelShapes.or(voxelShape4, voxelShape6),
            VoxelShapes.or(voxelShape7, voxelShape6)
        };

        for (int o = 0; o < 16; o++) {
            voxelShapes[o] = VoxelShapes.or(voxelShape, voxelShapes[o]);
        }

        return voxelShapes;
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !blockState.get(WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.collisionShapes[this.getShapeIndex(blockState)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.shapes[this.getShapeIndex(blockState)];
    }

    private static int getShapeIndex(Direction direction) {
        return 1 << direction.getIdHorizontal();
    }

    protected int getShapeIndex(BlockState blockState) {
        return this.f_31407812.computeIntIfAbsent(blockState, blockStatex -> {
            int i = 0;
            if (blockStatex.get(NORTH)) {
                i |= getShapeIndex(Direction.NORTH);
            }

            if (blockStatex.get(EAST)) {
                i |= getShapeIndex(Direction.EAST);
            }

            if (blockStatex.get(SOUTH)) {
                i |= getShapeIndex(Direction.SOUTH);
            }

            if (blockStatex.get(WEST)) {
                i |= getShapeIndex(Direction.WEST);
            }

            return i;
        });
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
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
}

