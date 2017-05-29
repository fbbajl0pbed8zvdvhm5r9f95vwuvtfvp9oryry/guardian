package net.minecraft.block;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TooltipFlag;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ShulkerBoxBlock extends BlockWithBlockEntity {
    public static final EnumProperty<Direction> FACING = DirectionProperty.of("facing");
    private final DyeColor color;

    public ShulkerBoxBlock(DyeColor dyeColor) {
        super(Material.STONE, MapColor.AIR);
        this.color = dyeColor;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.UP));
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new ShulkerBoxBlockEntity(this.color);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isViewBlocking(BlockState blockState) {
        return true;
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
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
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

        if (playerEntity.isSpectator()) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof ShulkerBoxBlockEntity) {
            Direction direction2 = blockState.get(FACING);
            boolean bl;
            if (((ShulkerBoxBlockEntity)blockEntity).getAnimationStage() == ShulkerBoxBlockEntity.AnimationStage.CLOSED) {
                Box box = FULL_BLOCK_SHAPE.expanded(0.5F * direction2.getOffsetX(), 0.5F * direction2.getOffsetY(), 0.5F * direction2.getOffsetZ())
                    .shrink(direction2.getOffsetX(), direction2.getOffsetY(), direction2.getOffsetZ());
                bl = !world.getCollisions(box.move(blockPos.offset(direction2)));
            } else {
                bl = true;
            }

            if (bl) {
                playerEntity.incrementStat(Stats.SHULKER_BOXES_OPENED);
                playerEntity.openChestMenu((Inventory)blockEntity);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, direction);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction = Direction.byId(i);
        return this.defaultState().set(FACING, direction);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (world.getBlockEntity(blockPos) instanceof ShulkerBoxBlockEntity) {
            ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity)world.getBlockEntity(blockPos);
            shulkerBoxBlockEntity.setBrokenInCreativeMode(playerEntity.abilities.creativeMode);
            shulkerBoxBlockEntity.unpackLoot(playerEntity);
        }
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof ShulkerBoxBlockEntity) {
                ((ShulkerBoxBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof ShulkerBoxBlockEntity) {
            ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity)blockEntity;
            if (!shulkerBoxBlockEntity.isCleared() && shulkerBoxBlockEntity.shouldSave()) {
                ItemStack itemStack = new ItemStack(Item.byBlock(this));
                NbtCompound nbtCompound = new NbtCompound();
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound.put("BlockEntityTag", ((ShulkerBoxBlockEntity)blockEntity).saveNbt(nbtCompound2));
                itemStack.setNbt(nbtCompound);
                if (shulkerBoxBlockEntity.hasCustomName()) {
                    itemStack.setHoverName(shulkerBoxBlockEntity.getName());
                    shulkerBoxBlockEntity.setCustomName("");
                }

                dropItem(world, blockPos, itemStack);
            }

            world.updateNeighborComparators(blockPos, blockState.getBlock());
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        super.addHoverText(itemStack, world, list, tooltipFlag);
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("BlockEntityTag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("BlockEntityTag");
            if (nbtCompound2.contains("LootTable", 8)) {
                list.add("???????");
            }

            if (nbtCompound2.contains("Items", 9)) {
                DefaultedList<ItemStack> defaultedList = DefaultedList.of(27, ItemStack.EMPTY);
                InventoryHelper.fromNbt(nbtCompound2, defaultedList);
                int i = 0;
                int j = 0;

                for (ItemStack itemStack2 : defaultedList) {
                    if (!itemStack2.isEmpty()) {
                        j++;
                        if (i <= 4) {
                            i++;
                            list.add(String.format("%s x%d", itemStack2.getHoverName(), itemStack2.getSize()));
                        }
                    }
                }

                if (j - i > 0) {
                    list.add(String.format(Formatting.ITALIC + I18n.translate("container.shulkerBox.more"), j - i));
                }
            }
        }
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
        return blockEntity instanceof ShulkerBoxBlockEntity ? ((ShulkerBoxBlockEntity)blockEntity).getShape(blockState) : FULL_BLOCK_SHAPE;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal((Inventory)world.getBlockEntity(blockPos));
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        ItemStack itemStack = super.getPickItem(world, blockPos, blockState);
        ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity)world.getBlockEntity(blockPos);
        NbtCompound nbtCompound = shulkerBoxBlockEntity.saveNbt(new NbtCompound());
        if (!nbtCompound.isEmpty()) {
            itemStack.addToNbt("BlockEntityTag", nbtCompound);
        }

        return itemStack;
    }

    public static Block byColor(DyeColor dyeColor) {
        switch (dyeColor) {
            case WHITE:
                return Blocks.WHITE_SHULKER_BOX;
            case ORANGE:
                return Blocks.ORANGE_SHULKER_BOX;
            case MAGENTA:
                return Blocks.MAGENTA_SHULKER_BOX;
            case LIGHT_BLUE:
                return Blocks.LIGHT_BLUE_SHULKER_BOX;
            case YELLOW:
                return Blocks.YELLOW_SHULKER_BOX;
            case LIME:
                return Blocks.LIME_SHULKER_BOX;
            case PINK:
                return Blocks.PINK_SHULKER_BOX;
            case GRAY:
                return Blocks.GRAY_SHULKER_BOX;
            case SILVER:
                return Blocks.SILVER_SHULKER_BOX;
            case CYAN:
                return Blocks.CYAN_SHULKER_BOX;
            case PURPLE:
            default:
                return Blocks.PURPLE_SHULKER_BOX;
            case BLUE:
                return Blocks.BLUE_SHULKER_BOX;
            case BROWN:
                return Blocks.BROWN_SHULKER_BOX;
            case GREEN:
                return Blocks.GREEN_SHULKER_BOX;
            case RED:
                return Blocks.RED_SHULKER_BOX;
            case BLACK:
                return Blocks.BLACK_SHULKER_BOX;
        }
    }

    @Environment(EnvType.CLIENT)
    public static DyeColor getColor(Item item) {
        return getColor(Block.byItem(item));
    }

    @Environment(EnvType.CLIENT)
    public static DyeColor getColor(Block block) {
        return block instanceof ShulkerBoxBlock ? ((ShulkerBoxBlock)block).getColor() : DyeColor.PURPLE;
    }

    @Environment(EnvType.CLIENT)
    public DyeColor getColor() {
        return this.color;
    }

    public static ItemStack getItemForColor(DyeColor dyeColor) {
        return new ItemStack(byColor(dyeColor));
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
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        Direction direction2 = blockState.get(FACING);
        ShulkerBoxBlockEntity.AnimationStage animationStage = ((ShulkerBoxBlockEntity)worldView.getBlockEntity(blockPos)).getAnimationStage();
        return animationStage != ShulkerBoxBlockEntity.AnimationStage.CLOSED
                && (animationStage != ShulkerBoxBlockEntity.AnimationStage.OPENED || direction2 != direction.getOpposite() && direction2 != direction)
            ? FaceShape.UNDEFINED
            : FaceShape.SOLID;
    }
}

