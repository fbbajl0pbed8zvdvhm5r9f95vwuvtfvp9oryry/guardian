package net.minecraft.inventory.slot;

import com.google.common.collect.Lists;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;

public class CraftingResultSlot extends InventorySlot {
    private final CraftingInventory craftingInventory;
    private final PlayerEntity player;
    private int removeAmount;

    public CraftingResultSlot(PlayerEntity playerEntity, CraftingInventory craftingInventory, Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
        this.player = playerEntity;
        this.craftingInventory = craftingInventory;
    }

    @Override
    public boolean isItemAllowed(ItemStack itemStack) {
        return false;
    }

    @Override
    public ItemStack removeItem(int i) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(i, this.getItem().getSize());
        }

        return super.removeItem(i);
    }

    @Override
    protected void onQuickMoved(ItemStack itemStack, int i) {
        this.removeAmount += i;
        this.checkAchievements(itemStack);
    }

    @Override
    protected void onSwapCraft(int i) {
        this.removeAmount += i;
    }

    @Override
    protected void checkAchievements(ItemStack itemStack) {
        if (this.removeAmount > 0) {
            itemStack.onResult(this.player.world, this.player, this.removeAmount);
        }

        this.removeAmount = 0;
        ResultInventory resultInventory = (ResultInventory)this.inventory;
        Identifier identifier = resultInventory.getRecipe();
        if (identifier != null) {
            this.player.unlockRecipes(Lists.newArrayList(identifier));
            resultInventory.setRecipe(null);
        }
    }

    @Override
    public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.checkAchievements(itemStack);
        DefaultedList<ItemStack> defaultedList = CraftingManager.getInstance().getRemainder(this.craftingInventory, playerEntity.world);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack2 = this.craftingInventory.getItem(i);
            ItemStack itemStack3 = defaultedList.get(i);
            if (!itemStack2.isEmpty()) {
                this.craftingInventory.removeItem(i, 1);
                itemStack2 = this.craftingInventory.getItem(i);
            }

            if (!itemStack3.isEmpty()) {
                if (itemStack2.isEmpty()) {
                    this.craftingInventory.setItem(i, itemStack3);
                } else if (ItemStack.matchesItem(itemStack2, itemStack3) && ItemStack.matchesNbt(itemStack2, itemStack3)) {
                    itemStack3.increase(itemStack2.getSize());
                    this.craftingInventory.setItem(i, itemStack3);
                } else if (!this.player.inventory.addItem(itemStack3)) {
                    this.player.dropItem(itemStack3, false);
                }
            }
        }

        return itemStack;
    }
}

