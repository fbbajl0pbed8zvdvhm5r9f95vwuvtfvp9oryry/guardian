package net.minecraft.item;

import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BlockStateComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

/**
 * Represents an item corresponding to a block. Using this item places a
 * block in the world.
 */
public class BlockItem extends Item {
    private static final Text OP_BLOCK_WARNING_LINE_1 = Text.translatable("item.op_block_warning.line1").formatted(Formatting.RED, Formatting.BOLD);
    private static final Text OP_BLOCK_WARNING_LINE_2 = Text.translatable("item.op_block_warning.line2").formatted(Formatting.RED);
    private static final Text OP_BLOCK_WARNING_LINE_3 = Text.translatable("item.op_block_warning.line3").formatted(Formatting.RED);
    @Deprecated
    private final Block block;

    public BlockItem(Block block, Item.Settings settings) {
        super(settings);
        this.block = block;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        ActionResult actionResult = this.place(new ItemPlacementContext(context));
        return !actionResult.isAccepted() && context.getStack().contains(DataComponentTypes.CONSUMABLE)
            ? super.use(context.getWorld(), context.getPlayer(), context.getHand())
            : actionResult;
    }

    public ActionResult place(ItemPlacementContext context) {
        if (!this.getBlock().isEnabled(context.getWorld().getEnabledFeatures())) {
            return ActionResult.FAIL;
        }

        if (!context.canPlace()) {
            return ActionResult.FAIL;
        }

        ItemPlacementContext itemPlacementContext = this.getPlacementContext(context);
        if (itemPlacementContext == null) {
            return ActionResult.FAIL;
        }

        BlockState blockState = this.getPlacementState(itemPlacementContext);
        if (blockState == null) {
            return ActionResult.FAIL;
        }

        if (!this.place(itemPlacementContext, blockState)) {
            return ActionResult.FAIL;
        }

        BlockPos blockPos = itemPlacementContext.getBlockPos();
        World world = itemPlacementContext.getWorld();
        PlayerEntity playerEntity = itemPlacementContext.getPlayer();
        ItemStack itemStack = itemPlacementContext.getStack();
        BlockState blockState2 = world.getBlockState(blockPos);
        if (blockState2.isOf(blockState.getBlock())) {
            blockState2 = this.placeFromNbt(blockPos, world, itemStack, blockState2);
            this.postPlacement(blockPos, world, playerEntity, itemStack, blockState2);
            copyComponentsToBlockEntity(world, blockPos, itemStack);
            blockState2.getBlock().onPlaced(world, blockPos, blockState2, playerEntity, itemStack);
            if (playerEntity instanceof ServerPlayerEntity) {
                Criteria.PLACED_BLOCK.trigger((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }
        }

        BlockSoundGroup blockSoundGroup = blockState2.getSoundGroup();
        world.playSound(
            playerEntity,
            blockPos,
            this.getPlaceSound(blockState2),
            SoundCategory.BLOCKS,
            (blockSoundGroup.getVolume() + 1.0F) / 2.0F,
            blockSoundGroup.getPitch() * 0.8F
        );
        world.emitGameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Emitter.of(playerEntity, blockState2));
        itemStack.decrementUnlessCreative(1, playerEntity);
        return ActionResult.SUCCESS;
    }

    protected SoundEvent getPlaceSound(BlockState state) {
        return state.getSoundGroup().getPlaceSound();
    }

    @Nullable
    public ItemPlacementContext getPlacementContext(ItemPlacementContext context) {
        return context;
    }

    private static void copyComponentsToBlockEntity(World world, BlockPos pos, ItemStack stack) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity != null) {
            blockEntity.readComponents(stack);
            blockEntity.markDirty();
        }
    }

    protected boolean postPlacement(BlockPos pos, World world, @Nullable PlayerEntity player, ItemStack stack, BlockState state) {
        return writeNbtToBlockEntity(world, player, pos, stack);
    }

    @Nullable
    protected BlockState getPlacementState(ItemPlacementContext context) {
        BlockState blockState = this.getBlock().getPlacementState(context);
        return blockState != null && this.canPlace(context, blockState) ? blockState : null;
    }

    private BlockState placeFromNbt(BlockPos pos, World world, ItemStack stack, BlockState state) {
        BlockStateComponent blockStateComponent = stack.getOrDefault(DataComponentTypes.BLOCK_STATE, BlockStateComponent.DEFAULT);
        if (blockStateComponent.isEmpty()) {
            return state;
        }

        BlockState blockState = blockStateComponent.applyToState(state);
        if (blockState != state) {
            world.setBlockState(pos, blockState, Block.NOTIFY_LISTENERS);
        }

        return blockState;
    }

    protected boolean canPlace(ItemPlacementContext context, BlockState state) {
        PlayerEntity playerEntity = context.getPlayer();
        ShapeContext shapeContext = playerEntity == null ? ShapeContext.absent() : ShapeContext.of(playerEntity);
        return (!this.checkStatePlacement() || state.canPlaceAt(context.getWorld(), context.getBlockPos()))
            && context.getWorld().canPlace(state, context.getBlockPos(), shapeContext);
    }

    protected boolean checkStatePlacement() {
        return true;
    }

    protected boolean place(ItemPlacementContext context, BlockState state) {
        return context.getWorld().setBlockState(context.getBlockPos(), state, Block.NOTIFY_ALL_AND_REDRAW);
    }

    public static boolean writeNbtToBlockEntity(World world, @Nullable PlayerEntity player, BlockPos pos, ItemStack stack) {
        if (world.isClient) {
            return false;
        }

        NbtComponent nbtComponent = stack.getOrDefault(DataComponentTypes.BLOCK_ENTITY_DATA, NbtComponent.DEFAULT);
        if (!nbtComponent.isEmpty()) {
            BlockEntityType<?> blockEntityType = getBlockEntityId(world.getRegistryManager(), nbtComponent);
            if (blockEntityType == null) {
                return false;
            }

            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity != null) {
                BlockEntityType<?> blockEntityType2 = blockEntity.getType();
                if (blockEntityType2 != blockEntityType) {
                    return false;
                }

                if (!blockEntityType2.canPotentiallyExecuteCommands() || player != null && player.isCreativeLevelTwoOp()) {
                    return nbtComponent.applyToBlockEntity(blockEntity, world.getRegistryManager());
                }

                return false;
            }
        }

        return false;
    }

    @Nullable
    private static BlockEntityType<?> getBlockEntityId(RegistryWrapper.WrapperLookup registries, NbtComponent nbt) {
        Identifier identifier = nbt.getId();
        return identifier == null
            ? null
            : registries.getOptional(RegistryKeys.BLOCK_ENTITY_TYPE)
                .flatMap(registry -> registry.getOptional(RegistryKey.of(RegistryKeys.BLOCK_ENTITY_TYPE, identifier)))
                .map(RegistryEntry::value)
                .orElse(null);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        this.getBlock().appendTooltip(stack, context, tooltip, type);
        NbtComponent nbtComponent = stack.get(DataComponentTypes.BLOCK_ENTITY_DATA);
        if (nbtComponent != null && context.getPlayerPermissionLevel() >= 2) {
            BlockEntityType<?> blockEntityType = getBlockEntityId(context.getRegistryLookup(), nbtComponent);
            if (blockEntityType != null && blockEntityType.canPotentiallyExecuteCommands()) {
                tooltip.add(OP_BLOCK_WARNING_LINE_1);
                tooltip.add(OP_BLOCK_WARNING_LINE_2);
                tooltip.add(OP_BLOCK_WARNING_LINE_3);
            }
        }
    }

    public Block getBlock() {
        return this.block;
    }

    public void appendBlocks(Map<Block, Item> map, Item item) {
        map.put(this.getBlock(), item);
    }

    @Override
    public boolean canBeNested() {
        return !(this.getBlock() instanceof ShulkerBoxBlock);
    }

    @Override
    public void onItemEntityDestroyed(ItemEntity entity) {
        ContainerComponent containerComponent = entity.getStack().set(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
        if (containerComponent != null) {
            ItemUsage.spawnItemContents(entity, containerComponent.iterateNonEmptyCopy());
        }
    }

    public static void setBlockEntityData(ItemStack stack, BlockEntityType<?> type, NbtCompound nbt) {
        nbt.remove("id");
        if (nbt.isEmpty()) {
            stack.remove(DataComponentTypes.BLOCK_ENTITY_DATA);
        } else {
            BlockEntity.writeIdToNbt(nbt, type);
            stack.set(DataComponentTypes.BLOCK_ENTITY_DATA, NbtComponent.of(nbt));
        }
    }

    @Override
    public FeatureSet getRequiredFeatures() {
        return this.getBlock().getRequiredFeatures();
    }
}

