package net.minecraft.block;

import java.util.Map;
import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block implements Bucketable, LiquidBlockContainer {
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = PipeBlock.PROPERTIES_BY_DIRECTION
        .entrySet()
        .stream()
        .filter(entry -> entry.getKey().getAxis().isHorizontal())
        .collect(Utils.mapCollector());
    protected final VoxelShape[] shapes;
    protected final VoxelShape[] collisionShapes;

    protected PaneBlock(float f, float g, float h, float i, float j, Block.Properties properties) {
        super(properties);
        this.shapes = this.makeShapes(f, g, j, j);
        this.collisionShapes = this.makeShapes(f, g, h, i);
    }

    protected VoxelShape[] makeShapes(float f, float g, float h, float i) {
        float j = 0.5F - f;
        float k = 0.5F + f;
        float l = 0.5F - g;
        float m = 0.5F + g;
        VoxelShape voxelShape = VoxelShapes.block(j, 0.0, j, k, h, k);
        VoxelShape voxelShape2 = VoxelShapes.block(l, 0.0, 0.0, m, i, m);
        VoxelShape voxelShape3 = VoxelShapes.block(l, 0.0, l, m, i, 1.0);
        VoxelShape voxelShape4 = VoxelShapes.block(0.0, 0.0, l, m, i, m);
        VoxelShape voxelShape5 = VoxelShapes.block(l, 0.0, l, 1.0, i, m);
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

        for (int n = 0; n < 16; n++) {
            voxelShapes[n] = VoxelShapes.or(voxelShape, voxelShapes[n]);
        }

        return voxelShapes;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.collisionShapes[this.getShapeIndex(blockState)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.shapes[this.getShapeIndex(blockState)];
    }

    private static int getShapeIndex(Direction direction) {
        return 1 << direction.getIdHorizontal();
    }

    protected int getShapeIndex(BlockState blockState) {
        int i = 0;
        if (blockState.get(NORTH)) {
            i |= getShapeIndex(Direction.NORTH);
        }

        if (blockState.get(EAST)) {
            i |= getShapeIndex(Direction.EAST);
        }

        if (blockState.get(SOUTH)) {
            i |= getShapeIndex(Direction.SOUTH);
        }

        if (blockState.get(WEST)) {
            i |= getShapeIndex(Direction.WEST);
        }

        return i;
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.EMPTY;
        } else {
            return Fluids.LAVA;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.EMPTY.createState(8, false, true) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(WorldView worldView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.EMPTY;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.EMPTY) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.scheduleTick(blockPos, this, fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WATERLOGGED)) {
            this.getFluidState(blockState).m_75674090(world, blockPos);
        }
    }
}

