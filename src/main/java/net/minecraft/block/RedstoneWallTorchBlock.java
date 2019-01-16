package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class RedstoneWallTorchBlock extends RedstoneTorchBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

    protected RedstoneWallTorchBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(LIT, true));
    }

    @Override
    public String getTranslationKey() {
        return this.asItem().getTranslationKey();
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return WallTorchBlock.m_68832158(blockState);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return Blocks.WALL_TORCH.canBePlaced(blockState, worldView, blockPos);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return Blocks.WALL_TORCH.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = Blocks.WALL_TORCH.getPlacementState(blockPlaceContext);
        return blockState == null ? null : this.defaultState().set(FACING, blockState.get(FACING));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(LIT)) {
            Direction direction = blockState.get(FACING).getOpposite();
            double d = 0.27;
            double e = blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2 + 0.27 * direction.getOffsetX();
            double f = blockPos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2 + 0.22;
            double g = blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2 + 0.27 * direction.getOffsetZ();
            world.addParticle(DustParticleOptions.REDSTONE, e, f, g, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected boolean hasNeighborSignal(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING).getOpposite();
        return world.hasSignal(blockPos.offset(direction), direction);
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(LIT) && blockState.get(FACING) != direction ? 15 : 0;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return Blocks.WALL_TORCH.rotate(blockState, blockRotation);
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return Blocks.WALL_TORCH.mirror(blockState, blockMirror);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }
}

