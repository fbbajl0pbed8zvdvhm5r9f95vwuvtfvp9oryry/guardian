package net.minecraft.block;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Hopper;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class HopperBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new Predicate<Direction>() {
        public boolean apply(@Nullable Direction direction) {
            return direction != Direction.UP;
        }
    });
    public static final BooleanProperty ENABLED = BooleanProperty.of("enabled");
    private static final VoxelShape TOP_SHAPE = VoxelShapes.block(0.0, 0.625, 0.0, 1.0, 1.0, 1.0);
    private static final VoxelShape FUNNEL_SHAPE = VoxelShapes.block(0.25, 0.25, 0.25, 0.75, 0.625, 0.75);
    private static final VoxelShape CONVEX_BASE_SHAPE = VoxelShapes.or(FUNNEL_SHAPE, TOP_SHAPE);
    private static final VoxelShape BASE_SHAPE = VoxelShapes.join(CONVEX_BASE_SHAPE, Hopper.INSIDE, BooleanOp.ONLY_FIRST);
    private static final VoxelShape DOWN_SHAPE = VoxelShapes.or(BASE_SHAPE, VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.25, 0.625));
    private static final VoxelShape EAST_SHAPE = VoxelShapes.or(BASE_SHAPE, VoxelShapes.block(0.75, 0.25, 0.375, 1.0, 0.5, 0.625));
    private static final VoxelShape NORTH_SHAPE = VoxelShapes.or(BASE_SHAPE, VoxelShapes.block(0.375, 0.25, 0.0, 0.625, 0.5, 0.25));
    private static final VoxelShape SOUTH_SHAPE = VoxelShapes.or(BASE_SHAPE, VoxelShapes.block(0.375, 0.25, 0.75, 0.625, 0.5, 1.0));
    private static final VoxelShape WEST_SHAPE = VoxelShapes.or(BASE_SHAPE, VoxelShapes.block(0.0, 0.25, 0.375, 0.25, 0.5, 0.625));
    private static final VoxelShape DOWN_INTERACTION_SHAPE = Hopper.INSIDE;
    private static final VoxelShape EAST_INTERACTION_SHAPE = VoxelShapes.or(Hopper.INSIDE, VoxelShapes.block(0.75, 0.5, 0.375, 1.0, 0.625, 0.625));
    private static final VoxelShape NORTH_INTERACTION_SHAPE = VoxelShapes.or(Hopper.INSIDE, VoxelShapes.block(0.375, 0.5, 0.0, 0.625, 0.625, 0.25));
    private static final VoxelShape SOUTH_INTERACTION_SHAPE = VoxelShapes.or(Hopper.INSIDE, VoxelShapes.block(0.375, 0.5, 0.75, 0.625, 0.625, 1.0));
    private static final VoxelShape WEST_INTERACTION_SHAPE = VoxelShapes.or(Hopper.INSIDE, VoxelShapes.block(0.0, 0.5, 0.375, 0.25, 0.625, 0.625));

    public HopperBlock() {
        super(Material.IRON, MapColor.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.DOWN).set(ENABLED, true));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
                return DOWN_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
            default:
                return BASE_SHAPE;
        }
    }

    @Override
    public VoxelShape getInteractionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
                return DOWN_INTERACTION_SHAPE;
            case NORTH:
                return NORTH_INTERACTION_SHAPE;
            case SOUTH:
                return SOUTH_INTERACTION_SHAPE;
            case WEST:
                return WEST_INTERACTION_SHAPE;
            case EAST:
                return EAST_INTERACTION_SHAPE;
            default:
                return Hopper.INSIDE;
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Direction direction = blockPlaceContext.getFace().getOpposite();
        return this.defaultState().set(FACING, direction.getAxis() == Direction.Axis.Y ? Direction.DOWN : direction).set(ENABLED, true);
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new HopperBlockEntity();
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof HopperBlockEntity) {
                ((HopperBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return true;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            this.updateEnabled(world, blockPos, blockState);
        }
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
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof HopperBlockEntity) {
            playerEntity.openChestMenu((HopperBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.HOPPERS_INSPECTED);
        }

        return true;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.updateEnabled(world, blockPos, blockState);
    }

    private void updateEnabled(World world, BlockPos blockPos, BlockState blockState) {
        boolean bl = !world.hasNeighborSignal(blockPos);
        if (bl != blockState.get(ENABLED)) {
            world.setBlockState(blockPos, blockState.set(ENABLED, bl), 4);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof HopperBlockEntity) {
                InventoryUtils.dropItems(world, blockPos, (HopperBlockEntity)blockEntity);
                world.updateNeighborComparators(blockPos, this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
        }
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(world.getBlockEntity(blockPos));
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, ENABLED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP ? FaceShape.BOWL : FaceShape.UNDEFINED;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof HopperBlockEntity) {
            ((HopperBlockEntity)blockEntity).onEntityCollision(entity);
        }
    }
}

