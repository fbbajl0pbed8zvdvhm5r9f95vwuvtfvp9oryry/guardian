package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.RenderType;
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
import net.minecraft.text.TranslatableText;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class ChestBlock extends BlockWithBlockEntity implements Bucketable, LiquidBlockContainer {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<ChestBlock.C_25610809> TYPE = EnumProperty.of("type", ChestBlock.C_25610809.class);
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0, 0.9375, 0.875, 0.9375);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0625, 0.9375, 0.875, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0625, 0.9375, 0.875, 0.9375);
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0625, 1.0, 0.875, 0.9375);
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375);

    protected ChestBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, ChestBlock.C_25610809.SINGLE).set(WATERLOGGED, false));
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
            worldAccess.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(worldAccess));
        }

        if (blockState2.getBlock() == this && direction.getAxis().isHorizontal()) {
            ChestBlock.C_25610809 c_25610809 = blockState2.get(TYPE);
            if (blockState.get(TYPE) == ChestBlock.C_25610809.SINGLE
                && c_25610809 != ChestBlock.C_25610809.SINGLE
                && blockState.get(FACING) == blockState2.get(FACING)
                && getConnectedDirection(blockState2) == direction.getOpposite()) {
                return blockState.set(TYPE, c_25610809.m_39167757());
            }
        } else if (getConnectedDirection(blockState) == direction) {
            return blockState.set(TYPE, ChestBlock.C_25610809.SINGLE);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.get(TYPE) == ChestBlock.C_25610809.SINGLE) {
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
        return blockState.get(TYPE) == ChestBlock.C_25610809.LEFT ? direction.clockwiseY() : direction.counterClockwiseY();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        ChestBlock.C_25610809 c_25610809 = ChestBlock.C_25610809.SINGLE;
        Direction direction = blockPlaceContext.getFacing().getOpposite();
        FluidState fluidState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos()).getFluidState();
        boolean bl = blockPlaceContext.isSneaking();
        Direction direction2 = blockPlaceContext.getFace();
        if (direction2.getAxis().isHorizontal() && bl) {
            Direction direction3 = this.getFacingForConnectedChestPlacement(blockPlaceContext, direction2.getOpposite());
            if (direction3 != null && direction3.getAxis() != direction2.getAxis()) {
                direction = direction3;
                c_25610809 = direction.counterClockwiseY() == direction2.getOpposite() ? ChestBlock.C_25610809.RIGHT : ChestBlock.C_25610809.LEFT;
            }
        }

        if (c_25610809 == ChestBlock.C_25610809.SINGLE && !bl) {
            if (direction == this.getFacingForConnectedChestPlacement(blockPlaceContext, direction.clockwiseY())) {
                c_25610809 = ChestBlock.C_25610809.LEFT;
            } else if (direction == this.getFacingForConnectedChestPlacement(blockPlaceContext, direction.counterClockwiseY())) {
                c_25610809 = ChestBlock.C_25610809.RIGHT;
            }
        }

        return this.defaultState()
            .set(FACING, direction)
            .set(TYPE, c_25610809)
            .set(WATERLOGGED, fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling());
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.EMPTY;
        } else {
            return Fluids.LAVA;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.EMPTY.createState(8, false, true) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(WorldView worldView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.EMPTY;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.EMPTY) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.scheduleTick(blockPos, this, fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WATERLOGGED)) {
            this.getFluidState(blockState).m_75674090(world, blockPos);
        }
    }

    @Nullable
    private Direction getFacingForConnectedChestPlacement(BlockPlaceContext blockPlaceContext, Direction direction) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().offset(direction));
        return blockState.getBlock() == this && blockState.get(TYPE) == ChestBlock.C_25610809.SINGLE ? blockState.get(FACING) : null;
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
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof Inventory) {
                InventoryUtils.dropItems(world, blockPos, (Inventory)blockEntity);
                world.updateNeighborComparators(blockPos, this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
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
        ChestBlock.C_25610809 c_25610809 = blockState.get(TYPE);
        if (c_25610809 == ChestBlock.C_25610809.SINGLE) {
            return lockableMenuProvider;
        }

        BlockPos blockPos2 = blockPos.offset(getConnectedDirection(blockState));
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this) {
            ChestBlock.C_25610809 c_256108092 = blockState2.get(TYPE);
            if (c_256108092 != ChestBlock.C_25610809.SINGLE && c_25610809 != c_256108092 && blockState2.get(FACING) == blockState.get(FACING)) {
                if (!bl && this.isLocked(world, blockPos2)) {
                    return null;
                }

                BlockEntity blockEntity2 = world.getBlockEntity(blockPos2);
                if (blockEntity2 instanceof ChestBlockEntity) {
                    LockableMenuProvider lockableMenuProvider2 = c_25610809 == ChestBlock.C_25610809.RIGHT
                        ? lockableMenuProvider
                        : (LockableMenuProvider)blockEntity2;
                    LockableMenuProvider lockableMenuProvider3 = c_25610809 == ChestBlock.C_25610809.RIGHT
                        ? (LockableMenuProvider)blockEntity2
                        : lockableMenuProvider;
                    lockableMenuProvider = new DoubleInventory(new TranslatableText("container.chestDouble"), lockableMenuProvider2, lockableMenuProvider3);
                }
            }
        }

        return lockableMenuProvider;
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new ChestBlockEntity();
    }

    private boolean isLocked(World world, BlockPos blockPos) {
        return this.isLockedByBlock(world, blockPos) || this.isLockedByOcelot(world, blockPos);
    }

    private boolean isLockedByBlock(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.up()).isSolid();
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TYPE, WATERLOGGED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    public enum C_25610809 implements StringSerializable {
        SINGLE("single", 0),
        LEFT("left", 2),
        RIGHT("right", 1);

        public static final ChestBlock.C_25610809[] f_97245951 = values();
        private final String f_30705715;
        private final int f_04380454;

        C_25610809(String string, int i) {
            this.f_30705715 = string;
            this.f_04380454 = i;
        }

        @Override
        public String serializeToString() {
            return this.f_30705715;
        }

        public ChestBlock.C_25610809 m_39167757() {
            return f_97245951[this.f_04380454];
        }
    }
}

