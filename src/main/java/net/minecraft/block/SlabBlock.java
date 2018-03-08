package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SlabBlock extends Block implements Bucketable, LiquidBlockContainer {
    public static final EnumProperty<SlabBlock.Half> HALF = EnumProperty.of("type", SlabBlock.Half.class);
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final VoxelShape BOTTOM_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected static final VoxelShape TOP_SHAPE = VoxelShapes.block(0.0, 0.5, 0.0, 1.0, 1.0, 1.0);

    public SlabBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.defaultState().set(HALF, SlabBlock.Half.BOTTOM).set(WATERLOGGED, false));
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockView.getMaxLight();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, WATERLOGGED);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        SlabBlock.Half half = blockState.get(HALF);
        switch (half) {
            case f_2858758:
                return VoxelShapes.block();
            case TOP:
                return TOP_SHAPE;
            default:
                return BOTTOM_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758 || blockState.get(HALF) == SlabBlock.Half.TOP;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        SlabBlock.Half half = blockState.get(HALF);
        if (half == SlabBlock.Half.f_2858758) {
            return FaceShape.SOLID;
        } else if (direction == Direction.UP && half == SlabBlock.Half.TOP) {
            return FaceShape.SOLID;
        } else {
            return direction == Direction.DOWN && half == SlabBlock.Half.BOTTOM ? FaceShape.SOLID : FaceShape.UNDEFINED;
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        if (blockState.getBlock() == this) {
            return blockState.set(HALF, SlabBlock.Half.f_2858758).set(WATERLOGGED, false);
        }

        FluidState fluidState = blockState.getFluidState();
        BlockState blockState2 = this.defaultState()
            .set(HALF, SlabBlock.Half.BOTTOM)
            .set(WATERLOGGED, fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling());
        Direction direction = blockPlaceContext.getFace();
        return direction != Direction.DOWN && (direction == Direction.UP || !(blockPlaceContext.getFaceY() > 0.5))
            ? blockState2
            : blockState2.set(HALF, SlabBlock.Half.TOP);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758 ? 2 : 1;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        ItemStack itemStack = blockPlaceContext.getItem();
        SlabBlock.Half half = blockState.get(HALF);
        if (half == SlabBlock.Half.f_2858758 || itemStack.getItem() != this.asItem()) {
            return false;
        } else if (blockPlaceContext.canReplace()) {
            boolean bl = blockPlaceContext.getFaceY() > 0.5;
            Direction direction = blockPlaceContext.getFace();
            return half == SlabBlock.Half.BOTTOM
                ? direction == Direction.UP || bl && direction.getAxis().isHorizontal()
                : direction == Direction.DOWN || !bl && direction.getAxis().isHorizontal();
        } else {
            return true;
        }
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
        return blockState.get(HALF) != SlabBlock.Half.f_2858758 && !blockState.get(WATERLOGGED) && fluid == Fluids.EMPTY;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (blockState.get(HALF) != SlabBlock.Half.f_2858758 && !blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.EMPTY) {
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
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WATERLOGGED)) {
            this.getFluidState(blockState).m_3182835(world, blockPos);
        }
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom"),
        f_2858758("double");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

