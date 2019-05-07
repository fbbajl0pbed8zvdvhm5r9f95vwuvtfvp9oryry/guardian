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
import net.minecraft.unmapped.C_2273071;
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
    private static final VoxelShape f_1644439 = Block.block(0.0, 0.0, 4.0, 16.0, 16.0, 12.0);
    private static final VoxelShape f_0826959 = Block.block(4.0, 0.0, 0.0, 12.0, 16.0, 16.0);
    private static final VoxelShape f_1527855 = Block.block(5.0, 6.0, 5.0, 11.0, 13.0, 11.0);
    private static final VoxelShape f_5901561 = Block.block(4.0, 4.0, 4.0, 12.0, 6.0, 12.0);
    private static final VoxelShape f_1132847 = VoxelShapes.or(f_5901561, f_1527855);
    private static final VoxelShape f_2190357 = VoxelShapes.or(f_1132847, Block.block(7.0, 13.0, 0.0, 9.0, 15.0, 16.0));
    private static final VoxelShape f_9132467 = VoxelShapes.or(f_1132847, Block.block(0.0, 13.0, 7.0, 16.0, 15.0, 9.0));
    private static final VoxelShape f_0012451 = VoxelShapes.or(f_1132847, Block.block(0.0, 13.0, 7.0, 13.0, 15.0, 9.0));
    private static final VoxelShape f_0569900 = VoxelShapes.or(f_1132847, Block.block(3.0, 13.0, 7.0, 16.0, 15.0, 9.0));
    private static final VoxelShape f_3486123 = VoxelShapes.or(f_1132847, Block.block(7.0, 13.0, 0.0, 9.0, 15.0, 13.0));
    private static final VoxelShape f_8637291 = VoxelShapes.or(f_1132847, Block.block(7.0, 13.0, 3.0, 9.0, 15.0, 16.0));
    private static final VoxelShape f_3532034 = VoxelShapes.or(f_1132847, Block.block(7.0, 13.0, 7.0, 9.0, 16.0, 9.0));

    public BellBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(ATTACHMENT, BellAttachment.f_6935532));
    }

    @Override
    public void m_0997328(World world, BlockState blockState, BlockHitResult blockHitResult, Entity entity) {
        if (entity instanceof AbstractArrowEntity) {
            Entity entity2 = ((AbstractArrowEntity)entity).getEntity();
            PlayerEntity playerEntity = entity2 instanceof PlayerEntity ? (PlayerEntity)entity2 : null;
            this.m_1510718(world, blockState, world.getBlockEntity(blockHitResult.getPos()), blockHitResult, playerEntity, true);
        }
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        return this.m_1510718(world, blockState, world.getBlockEntity(blockPos), blockHitResult, playerEntity, true);
    }

    public boolean m_1510718(
        World world, BlockState blockState, @Nullable BlockEntity blockEntity, BlockHitResult blockHitResult, @Nullable PlayerEntity playerEntity, boolean bl
    ) {
        Direction direction = blockHitResult.getFace();
        BlockPos blockPos = blockHitResult.getPos();
        boolean bl2 = !bl || this.m_3565588(blockState, direction, blockHitResult.getFacePos().y - blockPos.getY());
        if (!world.isClient && blockEntity instanceof BellBlockEntity && bl2) {
            ((BellBlockEntity)blockEntity).onRing(direction);
            this.m_7270402(world, blockPos);
            if (playerEntity != null) {
                playerEntity.incrementStat(Stats.f_5954976);
            }

            return true;
        } else {
            return true;
        }
    }

    private boolean m_3565588(BlockState blockState, Direction direction, double d) {
        if (direction.getAxis() != Direction.Axis.Y && !(d > 0.8124F)) {
            Direction direction2 = blockState.get(FACING);
            BellAttachment bellAttachment = blockState.get(ATTACHMENT);
            switch (bellAttachment) {
                case f_6935532:
                    return direction2.getAxis() == direction.getAxis();
                case f_7572337:
                case f_4367352:
                    return direction2.getAxis() != direction.getAxis();
                case f_3063648:
                    return true;
                default:
                    return false;
            }
        } else {
            return false;
        }
    }

    private void m_7270402(World world, BlockPos blockPos) {
        world.playSound(null, blockPos, SoundEvents.f_1829754, SoundCategory.BLOCKS, 2.0F, 1.0F);
    }

    private VoxelShape m_9562518(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BellAttachment bellAttachment = blockState.get(ATTACHMENT);
        if (bellAttachment == BellAttachment.f_6935532) {
            return direction != Direction.NORTH && direction != Direction.SOUTH ? f_0826959 : f_1644439;
        } else if (bellAttachment == BellAttachment.f_3063648) {
            return f_3532034;
        } else if (bellAttachment == BellAttachment.f_4367352) {
            return direction != Direction.NORTH && direction != Direction.SOUTH ? f_9132467 : f_2190357;
        } else if (direction == Direction.NORTH) {
            return f_3486123;
        } else if (direction == Direction.SOUTH) {
            return f_8637291;
        } else {
            return direction == Direction.EAST ? f_0569900 : f_0012451;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return this.m_9562518(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return this.m_9562518(blockState);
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
                .set(ATTACHMENT, direction == Direction.DOWN ? BellAttachment.f_3063648 : BellAttachment.f_6935532)
                .set(FACING, blockPlaceContext.getFacing());
            if (blockState.canSurvive(blockPlaceContext.getWorld(), blockPos)) {
                return blockState;
            }
        } else {
            boolean bl = axis == Direction.Axis.X
                    && m_2291999(world.getBlockState(blockPos.west()), world, blockPos.west(), Direction.EAST)
                    && m_2291999(world.getBlockState(blockPos.east()), world, blockPos.east(), Direction.WEST)
                || axis == Direction.Axis.Z
                    && m_2291999(world.getBlockState(blockPos.north()), world, blockPos.north(), Direction.SOUTH)
                    && m_2291999(world.getBlockState(blockPos.south()), world, blockPos.south(), Direction.NORTH);
            BlockState blockState2 = this.defaultState()
                .set(FACING, direction.getOpposite())
                .set(ATTACHMENT, bl ? BellAttachment.f_4367352 : BellAttachment.f_7572337);
            if (blockState2.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                return blockState2;
            }

            boolean bl2 = m_2291999(world.getBlockState(blockPos.down()), world, blockPos.down(), Direction.UP);
            blockState2 = blockState2.set(ATTACHMENT, bl2 ? BellAttachment.f_6935532 : BellAttachment.f_3063648);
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
        Direction direction2 = m_4288658(blockState).getOpposite();
        if (direction2 == direction && !blockState.canSurvive(worldAccess, blockPos) && bellAttachment != BellAttachment.f_4367352) {
            return Blocks.AIR.defaultState();
        }

        if (direction.getAxis() == blockState.get(FACING).getAxis()) {
            if (bellAttachment == BellAttachment.f_4367352 && !m_2291999(blockState2, worldAccess, blockPos2, direction)) {
                return blockState.set(ATTACHMENT, BellAttachment.f_7572337).set(FACING, direction.getOpposite());
            }

            if (bellAttachment == BellAttachment.f_7572337
                && direction2.getOpposite() == direction
                && m_2291999(blockState2, worldAccess, blockPos2, blockState.get(FACING))) {
                return blockState.set(ATTACHMENT, BellAttachment.f_4367352);
            }
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FaceAttachedHorizontalFacingBlock.m_6250367(worldView, blockPos, m_4288658(blockState).getOpposite());
    }

    private static Direction m_4288658(BlockState blockState) {
        switch ((BellAttachment)blockState.get(ATTACHMENT)) {
            case f_6935532:
                return Direction.UP;
            case f_3063648:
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

