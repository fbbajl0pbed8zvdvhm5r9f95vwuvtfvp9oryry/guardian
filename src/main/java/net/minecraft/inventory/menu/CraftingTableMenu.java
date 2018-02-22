package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CraftingTableMenu extends AbstractRecipeMenu {
    public CraftingInventory inventory = new CraftingInventory(this, 3, 3);
    public ResultInventory resultInventory = new ResultInventory();
    private final World world;
    private final BlockPos pos;
    private final PlayerEntity player;

    public CraftingTableMenu(PlayerInventory playerInventory, World world, BlockPos blockPos) {
        this.world = world;
        this.pos = blockPos;
        this.player = playerInventory.player;
        this.addSlot(new CraftingResultSlot(playerInventory.player, this.inventory, this.resultInventory, 0, 124, 35));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.addSlot(new InventorySlot(this.inventory, j + i * 3, 30 + j * 18, 17 + i * 18));
            }
        }

        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 9; l++) {
                this.addSlot(new InventorySlot(playerInventory, l + k * 9 + 9, 8 + l * 18, 84 + k * 18));
            }
        }

        for (int m = 0; m < 9; m++) {
            this.addSlot(new InventorySlot(playerInventory, m, 8 + m * 18, 142));
        }
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        this.updateCraftingMenuSlot(this.world, this.player, this.inventory, this.resultInventory);
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
        this.inventory.fill(stackedContents);
    }

    @Override
    public void clearCraftingSlots() {
        this.inventory.clear();
        this.resultInventory.clear();
    }

    @Override
    public boolean matches(Recipe recipe) {
        return recipe.matches(this.inventory, this.player.world);
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!this.world.isClient) {
            this.dropAll(playerEntity, this.world, this.inventory);
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockState(this.pos).getBlock() != Blocks.CRAFTING_TABLE
            ? false
            : playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                itemStack2.getItem().onResult(itemStack2, this.world, playerEntity);
                if (!this.moveItem(itemStack2, 10, 46, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i >= 10 && i < 37) {
                if (!this.moveItem(itemStack2, 37, 46, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 37 && i < 46) {
                if (!this.moveItem(itemStack2, 10, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 10, 46, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            ItemStack itemStack3 = inventorySlot.onItemRemoved(playerEntity, itemStack2);
            if (i == 0) {
                playerEntity.dropItem(itemStack3, false);
            }
        }

        return itemStack;
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return inventorySlot.inventory != this.resultInventory && super.canRemoveForPickupAll(itemStack, inventorySlot);
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return 0;
    }

    @Override
    public int getCraftingWidth() {
        return this.inventory.getWidth();
    }

    @Override
    public int getCraftingHeight() {
        return this.inventory.getHeight();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getCraftingSlotCount() {
        return 10;
    }
}

