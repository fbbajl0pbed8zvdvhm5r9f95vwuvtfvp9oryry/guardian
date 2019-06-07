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
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_95330409;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ChestBlock extends BlockWithBlockEntity implements C_95330409 {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<ChestType> TYPE = net.minecraft.state.property.Properties.CHEST_TYPE;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    protected static final VoxelShape NORTH_SHAPE = Block.block(1.0, 0.0, 0.0, 15.0, 14.0, 15.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 14.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(0.0, 0.0, 1.0, 15.0, 14.0, 15.0);
    protected static final VoxelShape EAST_SHAPE = Block.block(1.0, 0.0, 1.0, 16.0, 14.0, 15.0);
    protected static final VoxelShape SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);
    private static final ChestBlock.C_12874710<Inventory> f_60499640 = new ChestBlock.C_12874710<Inventory>() {
        public Inventory m_82496061(ChestBlockEntity chestBlockEntity, ChestBlockEntity chestBlockEntity2) {
            return new DoubleInventory(chestBlockEntity, chestBlockEntity2);
        }

        public Inventory m_66790637(ChestBlockEntity chestBlockEntity) {
            return chestBlockEntity;
        }
    };
    private static final ChestBlock.C_12874710<NamedMenuProvider> f_78459436 = new ChestBlock.C_12874710<NamedMenuProvider>() {
        public NamedMenuProvider m_19976872(final ChestBlockEntity chestBlockEntity, final ChestBlockEntity chestBlockEntity2) {
            final Inventory inventory = new DoubleInventory(chestBlockEntity, chestBlockEntity2);
            return new NamedMenuProvider() {
                @Nullable
                @Override
                public InventoryMenu m_74002254(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
                    if (chestBlockEntity.m_60130750(playerEntity) && chestBlockEntity2.m_60130750(playerEntity)) {
                        chestBlockEntity.unpackLoot(playerInventory.player);
                        chestBlockEntity2.unpackLoot(playerInventory.player);
                        return ChestMenu.m_64488664(i, playerInventory, inventory);
                    } else {
                        return null;
                    }
                }

                @Override
                public Text getDisplayName() {
                    if (chestBlockEntity.m_60429993()) {
                        return chestBlockEntity.getDisplayName();
                    } else {
                        return chestBlockEntity2.m_60429993() ? chestBlockEntity2.getDisplayName() : new TranslatableText("container.chestDouble");
                    }
                }
            };
        }

        public NamedMenuProvider m_45887845(ChestBlockEntity chestBlockEntity) {
            return chestBlockEntity;
        }
    };

    protected ChestBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, ChestType.SINGLE).set(WATERLOGGED, false));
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
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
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
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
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
                ((ChestBlockEntity)blockEntity).m_62100563(itemStack.getHoverName());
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
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        if (world.isClient) {
            return true;
        }

        NamedMenuProvider namedMenuProvider = this.m_68246705(blockState, world, blockPos);
        if (namedMenuProvider != null) {
            playerEntity.m_82890790(namedMenuProvider);
            playerEntity.incrementStat(this.getChestsOpenedStat());
        }

        return true;
    }

    protected Stat<Identifier> getChestsOpenedStat() {
        return Stats.CUSTOM.get(Stats.CHESTS_OPENED);
    }

    @Nullable
    public static <T> T m_44099384(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, boolean bl, ChestBlock.C_12874710<T> c_12874710) {
        BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
        if (!(blockEntity instanceof ChestBlockEntity)) {
            return null;
        }

        if (!bl && isLocked(worldAccess, blockPos)) {
            return null;
        }

        ChestBlockEntity chestBlockEntity = (ChestBlockEntity)blockEntity;
        ChestType chestType = blockState.get(TYPE);
        if (chestType == ChestType.SINGLE) {
            return c_12874710.m_40470995(chestBlockEntity);
        }

        BlockPos blockPos2 = blockPos.offset(getConnectedDirection(blockState));
        BlockState blockState2 = worldAccess.getBlockState(blockPos2);
        if (blockState2.getBlock() == blockState.getBlock()) {
            ChestType chestType2 = blockState2.get(TYPE);
            if (chestType2 != ChestType.SINGLE && chestType != chestType2 && blockState2.get(FACING) == blockState.get(FACING)) {
                if (!bl && isLocked(worldAccess, blockPos2)) {
                    return null;
                }

                BlockEntity blockEntity2 = worldAccess.getBlockEntity(blockPos2);
                if (blockEntity2 instanceof ChestBlockEntity) {
                    ChestBlockEntity chestBlockEntity2 = chestType == ChestType.RIGHT ? chestBlockEntity : (ChestBlockEntity)blockEntity2;
                    ChestBlockEntity chestBlockEntity3 = chestType == ChestType.RIGHT ? (ChestBlockEntity)blockEntity2 : chestBlockEntity;
                    return c_12874710.m_44669455(chestBlockEntity2, chestBlockEntity3);
                }
            }
        }

        return c_12874710.m_40470995(chestBlockEntity);
    }

    @Nullable
    public static Inventory m_59853095(BlockState blockState, World world, BlockPos blockPos, boolean bl) {
        return m_44099384(blockState, world, blockPos, bl, f_60499640);
    }

    @Nullable
    @Override
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        return m_44099384(blockState, world, blockPos, false, f_78459436);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new ChestBlockEntity();
    }

    private static boolean isLocked(WorldAccess worldAccess, BlockPos blockPos) {
        return isLockedByBlock(worldAccess, blockPos) || isLockedByOcelot(worldAccess, blockPos);
    }

    private static boolean isLockedByBlock(BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return blockView.getBlockState(blockPos2).isSolid(blockView, blockPos2);
    }

    private static boolean isLockedByOcelot(WorldAccess worldAccess, BlockPos blockPos) {
        List<OcelotEntity> list = worldAccess.m_64906942(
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
        return InventoryMenu.getAnalogSignal(m_59853095(blockState, world, blockPos, false));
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
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    interface C_12874710<T> {
        T m_44669455(ChestBlockEntity chestBlockEntity, ChestBlockEntity chestBlockEntity2);

        T m_40470995(ChestBlockEntity chestBlockEntity);
    }
}

