package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.LeadItem;
import net.minecraft.state.StateDefinition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class FenceBlock extends PaneBlock {
    private final VoxelShape[] shapes;

    public FenceBlock(Block.Properties properties) {
        super(2.0F, 2.0F, 16.0F, 16.0F, 24.0F, properties);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(WATERLOGGED, false));
        this.shapes = this.makeShapes(2.0F, 1.0F, 16.0F, 6.0F, 15.0F);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.shapes[this.getShapeIndex(blockState)];
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    public boolean shouldConnectTo(BlockState blockState, FaceShape faceShape) {
        Block block = blockState.getBlock();
        boolean bl = faceShape == FaceShape.MIDDLE_POLE && (blockState.getMaterial() == this.material || block instanceof FenceGateBlock);
        return !shouldConnectTo(block) && faceShape == FaceShape.SOLID || bl;
    }

    public static boolean shouldConnectTo(Block block) {
        return Block.isExceptionForAttachment(block)
            || block == Blocks.BARRIER
            || block == Blocks.MELON_BLOCK
            || block == Blocks.PUMPKIN
            || block == Blocks.CARVED_PUMPKIN
            || block == Blocks.LIT_PUMPKIN
            || block == Blocks.FROSTED_ICE
            || block == Blocks.TNT;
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
        if (!world.isClient) {
            return LeadItem.attachLead(playerEntity, world, blockPos);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        return itemStack.getItem() == Items.LEAD || itemStack.isEmpty();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        BlockPos blockPos2 = blockPos.north();
        BlockPos blockPos3 = blockPos.east();
        BlockPos blockPos4 = blockPos.south();
        BlockPos blockPos5 = blockPos.west();
        BlockState blockState = blockView.getBlockState(blockPos2);
        BlockState blockState2 = blockView.getBlockState(blockPos3);
        BlockState blockState3 = blockView.getBlockState(blockPos4);
        BlockState blockState4 = blockView.getBlockState(blockPos5);
        return super.getPlacementState(blockPlaceContext)
            .set(NORTH, this.shouldConnectTo(blockState, blockState.getFaceShape(blockView, blockPos2, Direction.SOUTH)))
            .set(EAST, this.shouldConnectTo(blockState2, blockState2.getFaceShape(blockView, blockPos3, Direction.WEST)))
            .set(SOUTH, this.shouldConnectTo(blockState3, blockState3.getFaceShape(blockView, blockPos4, Direction.NORTH)))
            .set(WEST, this.shouldConnectTo(blockState4, blockState4.getFaceShape(blockView, blockPos5, Direction.EAST)))
            .set(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        return direction.getAxis().getPlane() == Direction.Plane.HORIZONTAL
            ? blockState.set(
                PROPERTIES_BY_DIRECTION.get(direction),
                this.shouldConnectTo(blockState2, blockState2.getFaceShape(worldAccess, blockPos2, direction.getOpposite()))
            )
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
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
        return direction != Direction.UP && direction != Direction.DOWN ? FaceShape.MIDDLE_POLE : FaceShape.CENTER;
    }
}

