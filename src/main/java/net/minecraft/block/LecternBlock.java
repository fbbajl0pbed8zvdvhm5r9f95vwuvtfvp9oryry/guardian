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
import net.minecraft.unmapped.C_2273071;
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
    public static final VoxelShape f_1432649 = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    public static final VoxelShape f_3448513 = Block.block(4.0, 2.0, 4.0, 12.0, 14.0, 12.0);
    public static final VoxelShape f_4354320 = VoxelShapes.or(f_1432649, f_3448513);
    public static final VoxelShape f_0795721 = Block.block(0.0, 15.0, 0.0, 16.0, 15.0, 16.0);
    public static final VoxelShape f_7316637 = VoxelShapes.or(f_4354320, f_0795721);
    public static final VoxelShape f_9006831 = VoxelShapes.m_9082431(
        Block.block(1.0, 10.0, 0.0, 5.333333, 14.0, 16.0),
        Block.block(5.333333, 12.0, 0.0, 9.666667, 16.0, 16.0),
        Block.block(9.666667, 14.0, 0.0, 14.0, 18.0, 16.0),
        f_4354320
    );
    public static final VoxelShape f_1718394 = VoxelShapes.m_9082431(
        Block.block(0.0, 10.0, 1.0, 16.0, 14.0, 5.333333),
        Block.block(0.0, 12.0, 5.333333, 16.0, 16.0, 9.666667),
        Block.block(0.0, 14.0, 9.666667, 16.0, 18.0, 14.0),
        f_4354320
    );
    public static final VoxelShape f_7783328 = VoxelShapes.m_9082431(
        Block.block(15.0, 10.0, 0.0, 10.666667, 14.0, 16.0),
        Block.block(10.666667, 12.0, 0.0, 6.333333, 16.0, 16.0),
        Block.block(6.333333, 14.0, 0.0, 2.0, 18.0, 16.0),
        f_4354320
    );
    public static final VoxelShape f_2732318 = VoxelShapes.m_9082431(
        Block.block(0.0, 10.0, 15.0, 16.0, 14.0, 10.666667),
        Block.block(0.0, 12.0, 10.666667, 16.0, 16.0, 6.333333),
        Block.block(0.0, 14.0, 6.333333, 16.0, 18.0, 2.0),
        f_4354320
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
        return f_4354320;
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
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return f_7316637;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
                return f_1718394;
            case SOUTH:
                return f_2732318;
            case EAST:
                return f_7783328;
            case WEST:
                return f_9006831;
            default:
                return f_4354320;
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

    public static boolean m_5667190(World world, BlockPos blockPos, BlockState blockState, ItemStack itemStack) {
        if (!blockState.get(HAS_BOOK)) {
            if (!world.isClient) {
                m_2345330(world, blockPos, blockState, itemStack);
            }

            return true;
        } else {
            return false;
        }
    }

    private static void m_2345330(World world, BlockPos blockPos, BlockState blockState, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof LecternBlockEntity) {
            LecternBlockEntity lecternBlockEntity = (LecternBlockEntity)blockEntity;
            lecternBlockEntity.m_5049016(itemStack.split(1));
            m_4121884(world, blockPos, blockState, true);
            world.playSound(null, blockPos, SoundEvents.f_8664451, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    public static void m_4121884(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        world.setBlockState(blockPos, blockState.set(POWERED, false).set(HAS_BOOK, bl), 3);
        m_2457875(world, blockPos, blockState);
    }

    public static void m_3919819(World world, BlockPos blockPos, BlockState blockState) {
        m_9022993(world, blockPos, blockState, true);
        world.getBlockTicks().scheduleTick(blockPos, blockState.getBlock(), 2);
        world.m_5097261(1043, blockPos, 0);
    }

    private static void m_9022993(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        world.setBlockState(blockPos, blockState.set(POWERED, bl), 3);
        m_2457875(world, blockPos, blockState);
    }

    private static void m_2457875(World world, BlockPos blockPos, BlockState blockState) {
        world.updateNeighbors(blockPos.down(), blockState.getBlock());
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            m_9022993(world, blockPos, blockState, false);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (blockState.get(HAS_BOOK)) {
                this.m_1295678(blockState, world, blockPos);
            }

            if (blockState.get(POWERED)) {
                world.updateNeighbors(blockPos.down(), this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2, bl);
        }
    }

    private void m_1295678(BlockState blockState, World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof LecternBlockEntity) {
            LecternBlockEntity lecternBlockEntity = (LecternBlockEntity)blockEntity;
            Direction direction = blockState.get(FACING);
            ItemStack itemStack = lecternBlockEntity.m_3300964().copy();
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
                return ((LecternBlockEntity)blockEntity).m_0556687();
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
                this.m_1125599(world, blockPos, playerEntity);
            }

            return true;
        } else {
            return false;
        }
    }

    @Nullable
    @Override
    public NamedMenuProvider m_3798062(BlockState blockState, World world, BlockPos blockPos) {
        return !blockState.get(HAS_BOOK) ? null : super.m_3798062(blockState, world, blockPos);
    }

    private void m_1125599(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof LecternBlockEntity) {
            playerEntity.m_4386806((LecternBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.f_3991429);
        }
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

