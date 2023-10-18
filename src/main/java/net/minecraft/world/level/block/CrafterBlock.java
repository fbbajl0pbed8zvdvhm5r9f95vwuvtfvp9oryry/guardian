package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeCache;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class CrafterBlock extends BaseEntityBlock {
    public static final MapCodec<CrafterBlock> CODEC = simpleCodec(CrafterBlock::new);
    public static final BooleanProperty CRAFTING;
    public static final BooleanProperty TRIGGERED;
    private static final EnumProperty<FrontAndTop> ORIENTATION;
    private static final int MAX_CRAFTING_TICKS = 6;
    private static final RecipeCache RECIPE_CACHE;

    public CrafterBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(ORIENTATION, FrontAndTop.NORTH_UP)).setValue(TRIGGERED, false)).setValue(CRAFTING, false));
    }

    protected MapCodec<CrafterBlock> codec() {
        return CODEC;
    }

    public boolean hasAnalogOutputSignal(BlockState blockState) {
        return true;
    }

    public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos blockPos) {
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof CrafterBlockEntity crafterBlockEntity) {
            return crafterBlockEntity.getRedstoneSignal();
        } else {
            return 0;
        }
    }

    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        boolean bl2 = level.hasNeighborSignal(blockPos);
        boolean bl3 = (Boolean)blockState.getValue(TRIGGERED);
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (bl2 && !bl3) {
            level.scheduleTick(blockPos, this, 1);
            level.setBlock(blockPos, (BlockState)blockState.setValue(TRIGGERED, true), 2);
            this.setBlockEntityTriggered(blockEntity, true);
        } else if (!bl2 && bl3) {
            level.setBlock(blockPos, (BlockState)((BlockState)blockState.setValue(TRIGGERED, false)).setValue(CRAFTING, false), 2);
            this.setBlockEntityTriggered(blockEntity, false);
        }

    }

    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        this.dispenseFrom(blockState, serverLevel, blockPos);
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : createTickerHelper(blockEntityType, BlockEntityType.CRAFTER, CrafterBlockEntity::serverTick);
    }

    private void setBlockEntityTriggered(@Nullable BlockEntity blockEntity, boolean bl) {
        if (blockEntity instanceof CrafterBlockEntity crafterBlockEntity) {
            crafterBlockEntity.setTriggered(bl);
        }

    }

    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        CrafterBlockEntity crafterBlockEntity = new CrafterBlockEntity(blockPos, blockState);
        crafterBlockEntity.setTriggered(blockState.hasProperty(TRIGGERED) && (Boolean)blockState.getValue(TRIGGERED));
        return crafterBlockEntity;
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        Direction direction = blockPlaceContext.getNearestLookingDirection().getOpposite();
        Direction var10000;
        switch (direction) {
            case DOWN:
                var10000 = blockPlaceContext.getHorizontalDirection().getOpposite();
                break;
            case UP:
                var10000 = blockPlaceContext.getHorizontalDirection();
                break;
            case NORTH:
            case SOUTH:
            case WEST:
            case EAST:
                var10000 = Direction.UP;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        Direction direction2 = var10000;
        return (BlockState)((BlockState)this.defaultBlockState().setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(direction, direction2))).setValue(TRIGGERED, blockPlaceContext.getLevel().hasNeighborSignal(blockPlaceContext.getClickedPos()));
    }

    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity var7 = level.getBlockEntity(blockPos);
            if (var7 instanceof CrafterBlockEntity) {
                CrafterBlockEntity crafterBlockEntity = (CrafterBlockEntity)var7;
                crafterBlockEntity.setCustomName(itemStack.getHoverName());
            }
        }

        if ((Boolean)blockState.getValue(TRIGGERED)) {
            level.scheduleTick(blockPos, this, 1);
        }

    }

    public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        Containers.dropContentsOnDestroy(blockState, blockState2, level, blockPos);
        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        } else {
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity instanceof CrafterBlockEntity) {
                player.openMenu((CrafterBlockEntity)blockEntity);
            }

            return InteractionResult.CONSUME;
        }
    }

    protected void dispenseFrom(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos) {
        BlockEntity var5 = serverLevel.getBlockEntity(blockPos);
        if (var5 instanceof CrafterBlockEntity crafterBlockEntity2) {
            Optional optional = getPotentialResults(serverLevel, crafterBlockEntity2);
            if (optional.isEmpty()) {
                serverLevel.levelEvent(1050, blockPos, 0);
            } else {
                crafterBlockEntity2.setCraftingTicksRemaining(6);
                serverLevel.setBlock(blockPos, (BlockState)blockState.setValue(CRAFTING, true), 2);
                CraftingRecipe craftingRecipe = (CraftingRecipe)optional.get();
                ItemStack itemStack = craftingRecipe.assemble(crafterBlockEntity2, serverLevel.registryAccess());
                itemStack.onCraftedBySystem(serverLevel);
                this.dispenseItem(serverLevel, blockPos, crafterBlockEntity2, itemStack, blockState);
                craftingRecipe.getRemainingItems(crafterBlockEntity2).forEach((itemStackx) -> {
                    this.dispenseItem(serverLevel, blockPos, crafterBlockEntity2, itemStackx, blockState);
                });
                crafterBlockEntity2.getItems().forEach((itemStackx) -> {
                    if (!itemStackx.isEmpty()) {
                        itemStackx.shrink(1);
                    }
                });
            }
        }
    }

    public static Optional<CraftingRecipe> getPotentialResults(Level level, CraftingContainer craftingContainer) {
        return RECIPE_CACHE.get(level, craftingContainer);
    }

    private void dispenseItem(Level level, BlockPos blockPos, CrafterBlockEntity crafterBlockEntity, ItemStack itemStack, BlockState blockState) {
        Direction direction = ((FrontAndTop)blockState.getValue(ORIENTATION)).front();
        Container container = HopperBlockEntity.getContainerAt(level, blockPos.relative(direction));
        ItemStack itemStack2 = itemStack.copy();
        if (container instanceof CrafterBlockEntity) {
            while(!itemStack2.isEmpty()) {
                ItemStack itemStack3 = itemStack2.copyWithCount(1);
                ItemStack itemStack4 = HopperBlockEntity.addItem(crafterBlockEntity, container, itemStack3, direction.getOpposite());
                if (!itemStack4.isEmpty()) {
                    break;
                }

                itemStack2.shrink(1);
            }
        } else if (container != null) {
            while(!itemStack2.isEmpty()) {
                int i = itemStack2.getCount();
                itemStack2 = HopperBlockEntity.addItem(crafterBlockEntity, container, itemStack2, direction.getOpposite());
                if (i == itemStack2.getCount()) {
                    break;
                }
            }
        }

        if (!itemStack2.isEmpty()) {
            Vec3 vec3 = Vec3.atCenterOf(blockPos).relative(direction, 0.7);
            DefaultDispenseItemBehavior.spawnItem(level, itemStack2, 6, direction, vec3);
            level.levelEvent(1049, blockPos, 0);
            level.levelEvent(2010, blockPos, direction.get3DDataValue());
        }

    }

    public RenderShape getRenderShape(BlockState blockState) {
        return RenderShape.MODEL;
    }

    public BlockState rotate(BlockState blockState, Rotation rotation) {
        return (BlockState)blockState.setValue(ORIENTATION, rotation.rotation().rotate((FrontAndTop)blockState.getValue(ORIENTATION)));
    }

    public BlockState mirror(BlockState blockState, Mirror mirror) {
        return (BlockState)blockState.setValue(ORIENTATION, mirror.rotation().rotate((FrontAndTop)blockState.getValue(ORIENTATION)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ORIENTATION, TRIGGERED, CRAFTING);
    }

    static {
        CRAFTING = BlockStateProperties.CRAFTING;
        TRIGGERED = BlockStateProperties.TRIGGERED;
        ORIENTATION = BlockStateProperties.ORIENTATION;
        RECIPE_CACHE = new RecipeCache(10);
    }
}

