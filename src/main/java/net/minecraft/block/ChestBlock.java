package net.minecraft.block;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.ChestType;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ChestBlock extends BlockWithBlockEntity implements Bucketable, LiquidBlockContainer {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<ChestType> TYPE = net.minecraft.state.property.Properties.CHEST_TYPE;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    protected static final VoxelShape NORTH_SHAPE = Block.block(1.0, 0.0, 0.0, 15.0, 14.0, 15.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 14.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(0.0, 0.0, 1.0, 15.0, 14.0, 15.0);
    protected static final VoxelShape EAST_SHAPE = Block.block(1.0, 0.0, 1.0, 16.0, 14.0, 15.0);
    protected static final VoxelShape SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);

    protected ChestBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, ChestType.SINGLE).set(WATERLOGGED, false));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        if (blockState2.getBlock() == this && direction.getAxis().isHorizontal()) {
            ChestType chestType = blockState2.get(TYPE);
            if (blockState.get(TYPE) == ChestType.SINGLE
                && chestType != ChestType.SINGLE
                && blockState.get(FACING) == blockState2.get(FACING)
                && getConnectedDirection(blockState2) == direction.getOpposite()) {
                return blockState.set(TYPE, chestType.getOpposite());
            }
        } else if (getConnectedDirection(blockState) == direction) {
            return blockState.set(TYPE, ChestType.SINGLE);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.get(TYPE) == ChestType.SINGLE) {
            return SHAPE;
        }

        switch (getConnectedDirection(blockState)) {
            case NORTH:
            default:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
        }
    }

    public static Direction getConnectedDirection(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        return blockState.get(TYPE) == ChestType.LEFT ? direction.clockwiseY() : direction.counterClockwiseY();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        ChestType chestType = ChestType.SINGLE;
        Direction direction = blockPlaceContext.getFacing().getOpposite();
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        boolean bl = blockPlaceContext.isSneaking();
        Direction direction2 = blockPlaceContext.getFace();
        if (direction2.getAxis().isHorizontal() && bl) {
            Direction direction3 = this.getFacingForConnectedChestPlacement(blockPlaceContext, direction2.getOpposite());
            if (direction3 != null && direction3.getAxis() != direction2.getAxis()) {
                direction = direction3;
                chestType = direction.counterClockwiseY() == direction2.getOpposite() ? ChestType.RIGHT : ChestType.LEFT;
            }
        }

        if (chestType == ChestType.SINGLE && !bl) {
            if (direction == this.getFacingForConnectedChestPlacement(blockPlaceContext, direction.clockwiseY())) {
                chestType = ChestType.LEFT;
            } else if (direction == this.getFacingForConnectedChestPlacement(blockPlaceContext, direction.counterClockwiseY())) {
                chestType = ChestType.RIGHT;
            }
        }

        return this.defaultState().set(FACING, direction).set(TYPE, chestType).set(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.WATER;
        } else {
            return Fluids.EMPTY;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.WATER;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.WATER) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Nullable
    private Direction getFacingForConnectedChestPlacement(BlockPlaceContext blockPlaceContext, Direction direction) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().offset(direction));
        return blockState.getBlock() == this && blockState.get(TYPE) == ChestType.SINGLE ? blockState.get(FACING) : null;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                ((ChestBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof Inventory) {
                InventoryUtils.dropItems(world, blockPos, (Inventory)blockEntity);
                world.updateNeighborComparators(blockPos, this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2, bl);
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

        LockableMenuProvider lockableMenuProvider = this.getCombinedMenuProvider(blockState, world, blockPos, false);
        if (lockableMenuProvider != null) {
            playerEntity.openChestMenu(lockableMenuProvider);
            playerEntity.incrementStat(this.getChestsOpenedStat());
        }

        return true;
    }

    protected Stat<Identifier> getChestsOpenedStat() {
        return Stats.CUSTOM.get(Stats.CHESTS_OPENED);
    }

    @Nullable
    public LockableMenuProvider getCombinedMenuProvider(BlockState blockState, World world, BlockPos blockPos, boolean bl) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (!(blockEntity instanceof ChestBlockEntity)) {
            return null;
        }

        if (!bl && this.isLocked(world, blockPos)) {
            return null;
        }

        LockableMenuProvider lockableMenuProvider = (ChestBlockEntity)blockEntity;
        ChestType chestType = blockState.get(TYPE);
        if (chestType == ChestType.SINGLE) {
            return lockableMenuProvider;
        }

        BlockPos blockPos2 = blockPos.offset(getConnectedDirection(blockState));
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this) {
            ChestType chestType2 = blockState2.get(TYPE);
            if (chestType2 != ChestType.SINGLE && chestType != chestType2 && blockState2.get(FACING) == blockState.get(FACING)) {
                if (!bl && this.isLocked(world, blockPos2)) {
                    return null;
                }

                BlockEntity blockEntity2 = world.getBlockEntity(blockPos2);
                if (blockEntity2 instanceof ChestBlockEntity) {
                    LockableMenuProvider lockableMenuProvider2 = chestType == ChestType.RIGHT ? lockableMenuProvider : (LockableMenuProvider)blockEntity2;
                    LockableMenuProvider lockableMenuProvider3 = chestType == ChestType.RIGHT ? (LockableMenuProvider)blockEntity2 : lockableMenuProvider;
                    lockableMenuProvider = new DoubleInventory(new TranslatableText("container.chestDouble"), lockableMenuProvider2, lockableMenuProvider3);
                }
            }
        }

        return lockableMenuProvider;
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new ChestBlockEntity();
    }

    private boolean isLocked(World world, BlockPos blockPos) {
        return this.isLockedByBlock(world, blockPos) || this.isLockedByOcelot(world, blockPos);
    }

    private boolean isLockedByBlock(BlockView blockView, BlockPos blockPos) {
        return blockView.getBlockState(blockPos.up()).isSolid();
    }

    private boolean isLockedByOcelot(World world, BlockPos blockPos) {
        List<OcelotEntity> list = world.getEntitiesOfType(
            OcelotEntity.class, new Box(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 2, blockPos.getZ() + 1)
        );
        if (!list.isEmpty()) {
            for (OcelotEntity ocelotEntity : list) {
                if (ocelotEntity.isSitting()) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(this.getCombinedMenuProvider(blockState, world, blockPos, false));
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
        builder.add(FACING, TYPE, WATERLOGGED);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

