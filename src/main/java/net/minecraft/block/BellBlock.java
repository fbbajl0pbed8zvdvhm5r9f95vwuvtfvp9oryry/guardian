package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BellAttachment;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BellBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private static final EnumProperty<BellAttachment> ATTACHMENT = net.minecraft.state.property.Properties.BELL_ATTACHMENT;
    private static final VoxelShape f_77444571 = Block.block(0.0, 0.0, 4.0, 16.0, 16.0, 12.0);
    private static final VoxelShape f_75337599 = Block.block(4.0, 0.0, 0.0, 12.0, 16.0, 16.0);
    private static final VoxelShape f_33469522 = Block.block(5.0, 6.0, 5.0, 11.0, 13.0, 11.0);
    private static final VoxelShape f_55059327 = Block.block(4.0, 4.0, 4.0, 12.0, 6.0, 12.0);
    private static final VoxelShape f_34277526 = VoxelShapes.or(f_55059327, f_33469522);
    private static final VoxelShape f_14269262 = VoxelShapes.or(f_34277526, Block.block(7.0, 13.0, 0.0, 9.0, 15.0, 16.0));
    private static final VoxelShape f_18670143 = VoxelShapes.or(f_34277526, Block.block(0.0, 13.0, 7.0, 16.0, 15.0, 9.0));
    private static final VoxelShape f_72349762 = VoxelShapes.or(f_34277526, Block.block(0.0, 13.0, 7.0, 13.0, 15.0, 9.0));
    private static final VoxelShape f_08836790 = VoxelShapes.or(f_34277526, Block.block(3.0, 13.0, 7.0, 16.0, 15.0, 9.0));
    private static final VoxelShape f_96353898 = VoxelShapes.or(f_34277526, Block.block(7.0, 13.0, 0.0, 9.0, 15.0, 13.0));
    private static final VoxelShape f_30494755 = VoxelShapes.or(f_34277526, Block.block(7.0, 13.0, 3.0, 9.0, 15.0, 16.0));
    private static final VoxelShape f_50586150 = VoxelShapes.or(f_34277526, Block.block(7.0, 13.0, 7.0, 9.0, 16.0, 9.0));

    public BellBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(ATTACHMENT, BellAttachment.FLOOR));
    }

    @Override
    public void m_58009607(World world, BlockState blockState, BlockHitResult blockHitResult, Entity entity) {
        if (entity instanceof AbstractArrowEntity) {
            Entity entity2 = ((AbstractArrowEntity)entity).getEntity();
            PlayerEntity playerEntity = entity2 instanceof PlayerEntity ? (PlayerEntity)entity2 : null;
            this.m_91978877(world, blockState, world.getBlockEntity(blockHitResult.getPos()), blockHitResult, playerEntity, true);
        }
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        return this.m_91978877(world, blockState, world.getBlockEntity(blockPos), blockHitResult, playerEntity, true);
    }

    public boolean m_91978877(
        World world, BlockState blockState, @Nullable BlockEntity blockEntity, BlockHitResult blockHitResult, @Nullable PlayerEntity playerEntity, boolean bl
    ) {
        Direction direction = blockHitResult.getFace();
        BlockPos blockPos = blockHitResult.getPos();
        boolean bl2 = !bl || this.m_28958940(blockState, direction, blockHitResult.getFacePos().y - blockPos.getY());
        if (!world.isClient && blockEntity instanceof BellBlockEntity && bl2) {
            ((BellBlockEntity)blockEntity).onRing(direction);
            this.m_16011734(world, blockPos);
            if (playerEntity != null) {
                playerEntity.incrementStat(Stats.BELL_RING);
            }

            return true;
        } else {
            return true;
        }
    }

    private boolean m_28958940(BlockState blockState, Direction direction, double d) {
        if (direction.getAxis() != Direction.Axis.Y && !(d > 0.8124F)) {
            Direction direction2 = blockState.get(FACING);
            BellAttachment bellAttachment = blockState.get(ATTACHMENT);
            switch (bellAttachment) {
                case FLOOR:
                    return direction2.getAxis() == direction.getAxis();
                case SINGLE_WALL:
                case DOUBLE_WALL:
                    return direction2.getAxis() != direction.getAxis();
                case CEILING:
                    return true;
                default:
                    return false;
            }
        } else {
            return false;
        }
    }

    private void m_16011734(World world, BlockPos blockPos) {
        world.playSound(null, blockPos, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 2.0F, 1.0F);
    }

    private VoxelShape m_54009721(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BellAttachment bellAttachment = blockState.get(ATTACHMENT);
        if (bellAttachment == BellAttachment.FLOOR) {
            return direction != Direction.NORTH && direction != Direction.SOUTH ? f_75337599 : f_77444571;
        } else if (bellAttachment == BellAttachment.CEILING) {
            return f_50586150;
        } else if (bellAttachment == BellAttachment.DOUBLE_WALL) {
            return direction != Direction.NORTH && direction != Direction.SOUTH ? f_18670143 : f_14269262;
        } else if (direction == Direction.NORTH) {
            return f_96353898;
        } else if (direction == Direction.SOUTH) {
            return f_30494755;
        } else {
            return direction == Direction.EAST ? f_08836790 : f_72349762;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.m_54009721(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.m_54009721(blockState);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Direction direction = blockPlaceContext.getFace();
        BlockPos blockPos = blockPlaceContext.getPos();
        World world = blockPlaceContext.getWorld();
        Direction.Axis axis = direction.getAxis();
        if (axis == Direction.Axis.Y) {
            BlockState blockState = this.defaultState()
                .set(ATTACHMENT, direction == Direction.DOWN ? BellAttachment.CEILING : BellAttachment.FLOOR)
                .set(FACING, blockPlaceContext.getFacing());
            if (blockState.canSurvive(blockPlaceContext.getWorld(), blockPos)) {
                return blockState;
            }
        } else {
            boolean bl = axis == Direction.Axis.X
                    && m_32626984(world.getBlockState(blockPos.west()), world, blockPos.west(), Direction.EAST)
                    && m_32626984(world.getBlockState(blockPos.east()), world, blockPos.east(), Direction.WEST)
                || axis == Direction.Axis.Z
                    && m_32626984(world.getBlockState(blockPos.north()), world, blockPos.north(), Direction.SOUTH)
                    && m_32626984(world.getBlockState(blockPos.south()), world, blockPos.south(), Direction.NORTH);
            BlockState blockState2 = this.defaultState()
                .set(FACING, direction.getOpposite())
                .set(ATTACHMENT, bl ? BellAttachment.DOUBLE_WALL : BellAttachment.SINGLE_WALL);
            if (blockState2.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                return blockState2;
            }

            boolean bl2 = m_32626984(world.getBlockState(blockPos.down()), world, blockPos.down(), Direction.UP);
            blockState2 = blockState2.set(ATTACHMENT, bl2 ? BellAttachment.FLOOR : BellAttachment.CEILING);
            if (blockState2.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                return blockState2;
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        BellAttachment bellAttachment = blockState.get(ATTACHMENT);
        Direction direction2 = m_55958768(blockState).getOpposite();
        if (direction2 == direction && !blockState.canSurvive(worldAccess, blockPos) && bellAttachment != BellAttachment.DOUBLE_WALL) {
            return Blocks.AIR.defaultState();
        }

        if (direction.getAxis() == blockState.get(FACING).getAxis()) {
            if (bellAttachment == BellAttachment.DOUBLE_WALL && !m_32626984(blockState2, worldAccess, blockPos2, direction)) {
                return blockState.set(ATTACHMENT, BellAttachment.SINGLE_WALL).set(FACING, direction.getOpposite());
            }

            if (bellAttachment == BellAttachment.SINGLE_WALL
                && direction2.getOpposite() == direction
                && m_32626984(blockState2, worldAccess, blockPos2, blockState.get(FACING))) {
                return blockState.set(ATTACHMENT, BellAttachment.DOUBLE_WALL);
            }
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FaceAttachedHorizontalFacingBlock.m_36574914(worldView, blockPos, m_55958768(blockState).getOpposite());
    }

    private static Direction m_55958768(BlockState blockState) {
        switch ((BellAttachment)blockState.get(ATTACHMENT)) {
            case FLOOR:
                return Direction.UP;
            case CEILING:
                return Direction.DOWN;
            default:
                return blockState.get(FACING).getOpposite();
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

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new BellBlockEntity();
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

