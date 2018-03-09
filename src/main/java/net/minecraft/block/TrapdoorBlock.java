package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class TrapdoorBlock extends HorizontalFacingBlock implements Bucketable, LiquidBlockContainer {
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty<TrapdoorBlock.Half> HALF = EnumProperty.of("half", TrapdoorBlock.Half.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
    protected static final VoxelShape BOTTOM_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.1875, 1.0);
    protected static final VoxelShape TOP_SHAPE = VoxelShapes.block(0.0, 0.8125, 0.0, 1.0, 1.0, 1.0);

    protected TrapdoorBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(FACING, Direction.NORTH)
                .set(OPEN, false)
                .set(HALF, TrapdoorBlock.Half.BOTTOM)
                .set(POWERED, false)
                .set(WATERLOGGED, false)
        );
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (!blockState.get(OPEN)) {
            return blockState.get(HALF) == TrapdoorBlock.Half.TOP ? TOP_SHAPE : BOTTOM_SHAPE;
        }

        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
            default:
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
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        return !blockState.get(OPEN);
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
        if (this.material == Material.IRON) {
            return false;
        }

        blockState = blockState.next(OPEN);
        world.setBlockState(blockPos, blockState, 2);
        if (blockState.get(WATERLOGGED)) {
            world.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(world));
        }

        this.doWorldEvent(playerEntity, world, blockPos, blockState.get(OPEN));
        return true;
    }

    protected void doWorldEvent(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos, boolean bl) {
        if (bl) {
            int i = this.material == Material.IRON ? 1037 : 1007;
            world.doEvent(playerEntity, i, blockPos, 0);
        } else {
            int j = this.material == Material.IRON ? 1036 : 1013;
            world.doEvent(playerEntity, j, blockPos, 0);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            if (bl != blockState.get(POWERED)) {
                if (blockState.get(OPEN) != bl) {
                    blockState = blockState.set(OPEN, bl);
                    this.doWorldEvent(null, world, blockPos, bl);
                }

                world.setBlockState(blockPos, blockState.set(POWERED, bl), 2);
                if (blockState.get(WATERLOGGED)) {
                    world.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(world));
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        Direction direction = blockPlaceContext.getFace();
        if (!blockPlaceContext.canReplace() && direction.getAxis().isHorizontal()) {
            blockState = blockState.set(FACING, direction).set(HALF, blockPlaceContext.getFaceY() > 0.5F ? TrapdoorBlock.Half.TOP : TrapdoorBlock.Half.BOTTOM);
        } else {
            blockState = blockState.set(FACING, blockPlaceContext.getFacing().getOpposite())
                .set(HALF, direction == Direction.UP ? TrapdoorBlock.Half.BOTTOM : TrapdoorBlock.Half.TOP);
        }

        if (blockPlaceContext.getWorld().hasNeighborSignal(blockPlaceContext.getPos())) {
            blockState = blockState.set(OPEN, true).set(POWERED, true);
        }

        return blockState.set(WATERLOGGED, fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling());
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, HALF, POWERED, WATERLOGGED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return (
                    direction == Direction.UP && blockState.get(HALF) == TrapdoorBlock.Half.TOP
                        || direction == Direction.DOWN && blockState.get(HALF) == TrapdoorBlock.Half.BOTTOM
                )
                && !blockState.get(OPEN)
            ? FaceShape.SOLID
            : FaceShape.UNDEFINED;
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

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return blockState;
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom");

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

