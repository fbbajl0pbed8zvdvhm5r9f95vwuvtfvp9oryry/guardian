package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.AttachFace;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BellBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<AttachFace> ATTACHMENT = net.minecraft.state.property.Properties.FACE;
    public static final VoxelShape f_77444571 = Block.block(0.0, 0.0, 4.0, 16.0, 16.0, 12.0);
    public static final VoxelShape f_75337599 = Block.block(4.0, 0.0, 0.0, 12.0, 16.0, 16.0);
    public static final VoxelShape f_18670143 = Block.block(0.0, 4.0, 4.0, 16.0, 16.0, 12.0);
    public static final VoxelShape f_96353898 = Block.block(4.0, 4.0, 0.0, 12.0, 16.0, 16.0);

    public BellBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(ATTACHMENT, AttachFace.FLOOR));
    }

    private VoxelShape m_54009721(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        AttachFace attachFace = blockState.get(ATTACHMENT);
        if (attachFace == AttachFace.FLOOR) {
            return direction != Direction.NORTH && direction != Direction.SOUTH ? f_75337599 : f_77444571;
        } else {
            return direction != Direction.NORTH && direction != Direction.SOUTH ? f_96353898 : f_18670143;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.m_54009721(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.m_54009721(blockState);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction.getAxis() == Direction.Axis.Y) {
                BlockState blockState = this.defaultState()
                    .set(ATTACHMENT, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR)
                    .set(FACING, blockPlaceContext.getFacing());
                if (blockState.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                    return blockState;
                }
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return m_55958768(blockState).getOpposite() == direction && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = m_55958768(blockState).getOpposite();
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        if (isExceptionForPlacement(block)) {
            return false;
        }

        boolean bl = blockState2.getFaceShape(worldView, blockPos2, direction.getOpposite()) == FaceShape.SOLID;
        return direction == Direction.UP ? block == Blocks.HOPPER || bl : !isExceptionForAttachment(block) && bl;
    }

    protected static Direction m_55958768(BlockState blockState) {
        switch ((AttachFace)blockState.get(ATTACHMENT)) {
            case CEILING:
                return Direction.DOWN;
            case FLOOR:
                return Direction.UP;
            default:
                return blockState.get(FACING);
        }
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ATTACHMENT);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new BellBlockEntity();
    }
}

