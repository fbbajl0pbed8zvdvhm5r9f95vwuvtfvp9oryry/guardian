package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeInputProvider;
import net.minecraft.crafting.recipe.RecipeUnlocker;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.FurnaceFuelSlot;
import net.minecraft.inventory.slot.FurnaceResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.World;

public class FurnaceMenu extends AbstractRecipeMenu {
    private final Inventory inventory;
    private final World world;
    private final PlayerEntity player;
    private int cookTime;
    private int totalCookTime;
    private int fuelTime;
    private int totalFuelTime;

    public FurnaceMenu(PlayerInventory playerInventory, Inventory inventory) {
        this.inventory = inventory;
        this.world = playerInventory.player.world;
        this.player = playerInventory.player;
        this.addSlot(new InventorySlot(inventory, 0, 56, 17));
        this.addSlot(new FurnaceFuelSlot(inventory, 1, 56, 53));
        this.addSlot(new FurnaceResultSlot(playerInventory.player, inventory, 2, 116, 35));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new InventorySlot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; k++) {
            this.addSlot(new InventorySlot(playerInventory, k, 8 + k * 18, 142));
        }
    }

    @Override
    public void addListener(InventoryMenuListener inventoryMenuListener) {
        super.addListener(inventoryMenuListener);
        inventoryMenuListener.updateData(this, this.inventory);
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
        if (this.inventory instanceof RecipeInputProvider) {
            ((RecipeInputProvider)this.inventory).fill(stackedContents);
        }
    }

    @Override
    public void clearCraftingSlots() {
        this.inventory.clear();
    }

    @Override
    public boolean matches(Recipe recipe) {
        return recipe.matches(this.inventory, this.world);
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return 2;
    }

    @Override
    public int getCraftingWidth() {
        return 1;
    }

    @Override
    public int getCraftingHeight() {
        return 1;
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (InventoryMenuListener inventoryMenuListener : this.listeners) {
            if (this.cookTime != this.inventory.getData(2)) {
                inventoryMenuListener.onDataChanged(this, 2, this.inventory.getData(2));
            }

            if (this.fuelTime != this.inventory.getData(0)) {
                inventoryMenuListener.onDataChanged(this, 0, this.inventory.getData(0));
            }

            if (this.totalFuelTime != this.inventory.getData(1)) {
                inventoryMenuListener.onDataChanged(this, 1, this.inventory.getData(1));
            }

            if (this.totalCookTime != this.inventory.getData(3)) {
                inventoryMenuListener.onDataChanged(this, 3, this.inventory.getData(3));
            }
        }

        this.cookTime = this.inventory.getData(2);
        this.fuelTime = this.inventory.getData(0);
        this.totalFuelTime = this.inventory.getData(1);
        this.totalCookTime = this.inventory.getData(3);
        if (!this.world.isClient) {
            SmeltingRecipe smeltingRecipe = (SmeltingRecipe)this.world.getCraftingManager().findRecipe(this.inventory, this.world);
            ((RecipeUnlocker)this.inventory).shouldCraftRecipe(this.world, (ServerPlayerEntity)this.player, smeltingRecipe);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int i, int j) {
        this.inventory.setData(i, j);
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory.isValid(playerEntity);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 1 && i != 0) {
                if (!this.world.getCraftingManager().getResult(this.inventory, this.world).isEmpty()) {
                    if (!this.moveItem(itemStack2, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (FurnaceBlockEntity.isFuel(itemStack2)) {
                    if (!this.moveItem(itemStack2, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 3 && i < 30) {
                    if (!this.moveItem(itemStack2, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 30 && i < 39 && !this.moveItem(itemStack2, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 3, 39, false)) {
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

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }
}

