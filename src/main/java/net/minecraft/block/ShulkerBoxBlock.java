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
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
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

    protected ShulkerBoxBlock() {
        super(Material.STONE, MapColor.AIR);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.UP));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (DyeColor dyeColor : DyeColor.values()) {
            defaultedList.add(getItemForColor(dyeColor));
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new ShulkerBoxBlockEntity();
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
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
        if (blockEntity instanceof Inventory) {
            Direction direction2 = blockState.get(FACING);
            Box box = FULL_BLOCK_SHAPE.expanded(0.5F * direction2.getOffsetX(), 0.5F * direction2.getOffsetY(), 0.5F * direction2.getOffsetZ())
                .shrink(direction2.getOffsetX(), direction2.getOffsetY(), direction2.getOffsetZ());
            if (!world.getCollisions(box.move(blockPos.offset(direction2)))) {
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
        ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity)world.getBlockEntity(blockPos);
        shulkerBoxBlockEntity.setBrokenInCreativeMode(playerEntity.abilities.creativeMode);
        shulkerBoxBlockEntity.unpackLoot(playerEntity);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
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
                dropItem(world, blockPos, itemStack);
            }
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        super.addHoverText(itemStack, playerEntity, list, bl);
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

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity)worldView.getBlockEntity(blockPos);
        return shulkerBoxBlockEntity == null ? EMPTY_BLOCK_SHAPE : shulkerBoxBlockEntity.getShape(blockState);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity)worldView.getBlockEntity(blockPos);
        return shulkerBoxBlockEntity == null ? FULL_BLOCK_SHAPE : shulkerBoxBlockEntity.getShape(blockState);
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
        shulkerBoxBlockEntity.saveNbt(itemStack.getOrCreateNbt("BlockEntityTag"));
        return itemStack;
    }

    public static ItemStack getItemForColor(DyeColor dyeColor) {
        ItemStack itemStack = new ItemStack(Blocks.SHULKER_BOX);
        itemStack.getOrCreateNbt("BlockEntityTag").putByte("Color", (byte)dyeColor.getId());
        return itemStack;
    }
}

