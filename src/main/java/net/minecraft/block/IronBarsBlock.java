package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class IronBarsBlock extends PaneBlock {
    protected IronBarsBlock(Block.Properties properties) {
        super(0.0625F, 0.0625F, 1.0F, 1.0F, 1.0F, properties);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(WATERLOGGED, false));
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        BlockPos blockPos2 = blockPos.north();
        BlockPos blockPos3 = blockPos.south();
        BlockPos blockPos4 = blockPos.west();
        BlockPos blockPos5 = blockPos.east();
        BlockState blockState = blockView.getBlockState(blockPos2);
        BlockState blockState2 = blockView.getBlockState(blockPos3);
        BlockState blockState3 = blockView.getBlockState(blockPos4);
        BlockState blockState4 = blockView.getBlockState(blockPos5);
        return this.defaultState()
            .set(NORTH, this.shouldConnectTo(blockState, blockState.getFaceShape(blockView, blockPos2, Direction.SOUTH)))
            .set(SOUTH, this.shouldConnectTo(blockState2, blockState2.getFaceShape(blockView, blockPos3, Direction.NORTH)))
            .set(WEST, this.shouldConnectTo(blockState3, blockState3.getFaceShape(blockView, blockPos4, Direction.EAST)))
            .set(EAST, this.shouldConnectTo(blockState4, blockState4.getFaceShape(blockView, blockPos5, Direction.WEST)))
            .set(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        return direction.getAxis().isHorizontal()
            ? blockState.set(
                PROPERTIES_BY_DIRECTION.get(direction),
                this.shouldConnectTo(blockState2, blockState2.getFaceShape(worldAccess, blockPos2, direction.getOpposite()))
            )
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldNotRender(BlockState blockState, BlockState blockState2, Direction direction) {
        if (blockState2.getBlock() == this) {
            if (!direction.getAxis().isHorizontal()) {
                return true;
            }

            if (blockState.get(PROPERTIES_BY_DIRECTION.get(direction)) && blockState2.get(PROPERTIES_BY_DIRECTION.get(direction.getOpposite()))) {
                return true;
            }
        }

        return super.shouldNotRender(blockState, blockState2, direction);
    }

    public final boolean shouldConnectTo(BlockState blockState, FaceShape faceShape) {
        Block block = blockState.getBlock();
        return !isExceptionForConnection(block) && faceShape == FaceShape.SOLID || faceShape == FaceShape.MIDDLE_POLE_THIN;
    }

    public static boolean isExceptionForConnection(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof LeavesBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.SEA_LANTERN
            || block == Blocks.PISTON
            || block == Blocks.STICKY_PISTON
            || block == Blocks.PISTON_HEAD
            || block == Blocks.MELON_BLOCK
            || block == Blocks.PUMPKIN
            || block == Blocks.CARVED_PUMPKIN
            || block == Blocks.LIT_PUMPKIN
            || block == Blocks.BARRIER;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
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
        builder.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction != Direction.UP && direction != Direction.DOWN ? FaceShape.MIDDLE_POLE_THIN : FaceShape.CENTER_SMALL;
    }
}

