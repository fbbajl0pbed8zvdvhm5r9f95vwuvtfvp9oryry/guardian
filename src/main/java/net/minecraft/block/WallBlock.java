package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class WallBlock extends PaneBlock {
    public static final BooleanProperty UP = net.minecraft.state.property.Properties.UP;
    private final VoxelShape[] SHAPES;
    private final VoxelShape[] COLLISION_SHAPES;

    public WallBlock(Block.Properties properties) {
        super(0.0F, 3.0F, 0.0F, 14.0F, 24.0F, properties);
        this.setDefaultState(
            this.stateDefinition.any().set(UP, true).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(WATERLOGGED, false)
        );
        this.SHAPES = this.makeShapes(4.0F, 3.0F, 16.0F, 0.0F, 14.0F);
        this.COLLISION_SHAPES = this.makeShapes(4.0F, 3.0F, 24.0F, 0.0F, 24.0F);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return blockState.get(UP) ? this.SHAPES[this.getShapeIndex(blockState)] : super.getShape(blockState, blockView, blockPos, c_76113457);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return blockState.get(UP)
            ? this.COLLISION_SHAPES[this.getShapeIndex(blockState)]
            : super.getCollisionShape(blockState, blockView, blockPos, c_76113457);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    private boolean m_71853799(BlockState blockState, boolean bl, Direction direction) {
        Block block = blockState.getBlock();
        boolean bl2 = block.is(BlockTags.WALLS) || block instanceof FenceGateBlock && FenceGateBlock.m_26120570(blockState, direction);
        return !isExceptionForConnection(block) && bl || bl2;
    }

    public static boolean isExceptionForConnection(Block block) {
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
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        WorldView worldView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        BlockPos blockPos2 = blockPos.north();
        BlockPos blockPos3 = blockPos.east();
        BlockPos blockPos4 = blockPos.south();
        BlockPos blockPos5 = blockPos.west();
        BlockState blockState = worldView.getBlockState(blockPos2);
        BlockState blockState2 = worldView.getBlockState(blockPos3);
        BlockState blockState3 = worldView.getBlockState(blockPos4);
        BlockState blockState4 = worldView.getBlockState(blockPos5);
        boolean bl = this.m_71853799(blockState, Block.isFaceFull(blockState.getCollisionShape(worldView, blockPos2), Direction.SOUTH), Direction.SOUTH);
        boolean bl2 = this.m_71853799(blockState2, Block.isFaceFull(blockState2.getCollisionShape(worldView, blockPos3), Direction.WEST), Direction.WEST);
        boolean bl3 = this.m_71853799(blockState3, Block.isFaceFull(blockState3.getCollisionShape(worldView, blockPos4), Direction.NORTH), Direction.NORTH);
        boolean bl4 = this.m_71853799(blockState4, Block.isFaceFull(blockState4.getCollisionShape(worldView, blockPos5), Direction.EAST), Direction.EAST);
        boolean bl5 = (!bl || bl2 || !bl3 || bl4) && (bl || !bl2 || bl3 || !bl4);
        return this.defaultState()
            .set(UP, bl5 || !worldView.isAir(blockPos.up()))
            .set(NORTH, bl)
            .set(EAST, bl2)
            .set(SOUTH, bl3)
            .set(WEST, bl4)
            .set(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        if (direction == Direction.DOWN) {
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        }

        Direction direction2 = direction.getOpposite();
        boolean bl = direction == Direction.NORTH
            ? this.m_71853799(blockState2, Block.isFaceFull(blockState2.getCollisionShape(worldAccess, blockPos2), direction2), direction2)
            : blockState.get(NORTH);
        boolean bl2 = direction == Direction.EAST
            ? this.m_71853799(blockState2, Block.isFaceFull(blockState2.getCollisionShape(worldAccess, blockPos2), direction2), direction2)
            : blockState.get(EAST);
        boolean bl3 = direction == Direction.SOUTH
            ? this.m_71853799(blockState2, Block.isFaceFull(blockState2.getCollisionShape(worldAccess, blockPos2), direction2), direction2)
            : blockState.get(SOUTH);
        boolean bl4 = direction == Direction.WEST
            ? this.m_71853799(blockState2, Block.isFaceFull(blockState2.getCollisionShape(worldAccess, blockPos2), direction2), direction2)
            : blockState.get(WEST);
        boolean bl5 = (!bl || bl2 || !bl3 || bl4) && (bl || !bl2 || bl3 || !bl4);
        return blockState.set(UP, bl5 || !worldAccess.isAir(blockPos.up())).set(NORTH, bl).set(EAST, bl2).set(SOUTH, bl3).set(WEST, bl4);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, WEST, SOUTH, WATERLOGGED);
    }
}

