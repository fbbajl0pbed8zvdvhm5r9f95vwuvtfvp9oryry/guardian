package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class LecternBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    public static final BooleanProperty HAS_BOOK = net.minecraft.state.property.Properties.HAS_BOOK;
    public static final VoxelShape f_12321677 = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    public static final VoxelShape f_46784913 = Block.block(4.0, 2.0, 4.0, 12.0, 14.0, 12.0);
    public static final VoxelShape f_33276426 = VoxelShapes.or(f_12321677, f_46784913);
    public static final VoxelShape f_96000233 = Block.block(0.0, 15.0, 0.0, 16.0, 15.0, 16.0);
    public static final VoxelShape f_19320003 = VoxelShapes.or(f_33276426, f_96000233);
    public static final VoxelShape f_78657676 = VoxelShapes.m_19519917(
        Block.block(1.0, 10.0, 0.0, 5.333333, 14.0, 16.0),
        Block.block(5.333333, 12.0, 0.0, 9.666667, 16.0, 16.0),
        Block.block(9.666667, 14.0, 0.0, 14.0, 18.0, 16.0),
        f_33276426
    );
    public static final VoxelShape f_53789300 = VoxelShapes.m_19519917(
        Block.block(0.0, 10.0, 1.0, 16.0, 14.0, 5.333333),
        Block.block(0.0, 12.0, 5.333333, 16.0, 16.0, 9.666667),
        Block.block(0.0, 14.0, 9.666667, 16.0, 18.0, 14.0),
        f_33276426
    );
    public static final VoxelShape f_31181094 = VoxelShapes.m_19519917(
        Block.block(15.0, 10.0, 0.0, 10.666667, 14.0, 16.0),
        Block.block(10.666667, 12.0, 0.0, 6.333333, 16.0, 16.0),
        Block.block(6.333333, 14.0, 0.0, 2.0, 18.0, 16.0),
        f_33276426
    );
    public static final VoxelShape f_60801041 = VoxelShapes.m_19519917(
        Block.block(0.0, 10.0, 15.0, 16.0, 14.0, 10.666667),
        Block.block(0.0, 12.0, 10.666667, 16.0, 16.0, 6.333333),
        Block.block(0.0, 14.0, 6.333333, 16.0, 18.0, 2.0),
        f_33276426
    );

    protected LecternBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(HAS_BOOK, false));
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return f_33276426;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return true;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return f_19320003;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
                return f_53789300;
            case SOUTH:
                return f_60801041;
            case EAST:
                return f_31181094;
            case WEST:
                return f_78657676;
            default:
                return f_33276426;
        }
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, HAS_BOOK);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new LecternBlockEntity();
    }

    public static boolean m_25650105(World world, BlockPos blockPos, BlockState blockState, ItemStack itemStack) {
        if (!blockState.get(HAS_BOOK)) {
            if (!world.isClient) {
                m_48705634(world, blockPos, blockState, itemStack);
            }

            return true;
        } else {
            return false;
        }
    }

    private static void m_48705634(World world, BlockPos blockPos, BlockState blockState, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof LecternBlockEntity) {
            LecternBlockEntity lecternBlockEntity = (LecternBlockEntity)blockEntity;
            lecternBlockEntity.m_99835174(itemStack.split(1));
            m_95799975(world, blockPos, blockState, true);
            world.playSound(null, blockPos, SoundEvents.ITEM_BOOK_PUT, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    public static void m_95799975(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        world.setBlockState(blockPos, blockState.set(POWERED, false).set(HAS_BOOK, bl), 3);
        m_76464694(world, blockPos, blockState);
    }

    public static void m_28313120(World world, BlockPos blockPos, BlockState blockState) {
        m_60000226(world, blockPos, blockState, true);
        world.getBlockTicks().scheduleTick(blockPos, blockState.getBlock(), 2);
        world.m_19194712(1043, blockPos, 0);
    }

    private static void m_60000226(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        world.setBlockState(blockPos, blockState.set(POWERED, bl), 3);
        m_76464694(world, blockPos, blockState);
    }

    private static void m_76464694(World world, BlockPos blockPos, BlockState blockState) {
        world.updateNeighbors(blockPos.down(), blockState.getBlock());
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            m_60000226(world, blockPos, blockState, false);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (blockState.get(HAS_BOOK)) {
                this.m_55211440(blockState, world, blockPos);
            }

            if (blockState.get(POWERED)) {
                world.updateNeighbors(blockPos.down(), this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2, bl);
        }
    }

    private void m_55211440(BlockState blockState, World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof LecternBlockEntity) {
            LecternBlockEntity lecternBlockEntity = (LecternBlockEntity)blockEntity;
            Direction direction = blockState.get(FACING);
            ItemStack itemStack = lecternBlockEntity.m_42744832().copy();
            float f = 0.25F * direction.getOffsetX();
            float g = 0.25F * direction.getOffsetZ();
            ItemEntity itemEntity = new ItemEntity(world, blockPos.getX() + 0.5 + f, blockPos.getY() + 1, blockPos.getZ() + 0.5 + g, itemStack);
            itemEntity.setDefaultPickUpDelay();
            world.addEntity(itemEntity);
            lecternBlockEntity.clear();
        }
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP && blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        if (blockState.get(HAS_BOOK)) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof LecternBlockEntity) {
                return ((LecternBlockEntity)blockEntity).m_05226840();
            }
        }

        return 0;
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        if (blockState.get(HAS_BOOK)) {
            if (!world.isClient) {
                this.m_01456253(world, blockPos, playerEntity);
            }

            return true;
        } else {
            return false;
        }
    }

    @Nullable
    @Override
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        return !blockState.get(HAS_BOOK) ? null : super.m_68246705(blockState, world, blockPos);
    }

    private void m_01456253(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof LecternBlockEntity) {
            playerEntity.m_82890790((LecternBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.INTERACT_WITH_LECTERN);
        }
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

