package net.minecraft.inventory.menu;

import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class PlayerMenu extends InventoryMenu {
    public CraftingInventory craftingInventory = new CraftingInventory(this, 2, 2);
    public Inventory resultInventory = new ResultInventory();
    public boolean active = false;
    private final PlayerEntity player;

    public PlayerMenu(PlayerInventory var1, boolean var2, PlayerEntity var3) {
        this.active = var2;
        this.player = var3;
        this.addSlot(new CraftingResultSlot(var1.player, this.craftingInventory, this.resultInventory, 0, 144, 36));

        for (int var4 = 0; var4 < 2; var4++) {
            for (int var5 = 0; var5 < 2; var5++) {
                this.addSlot(new InventorySlot(this.craftingInventory, var5 + var4 * 2, 88 + var5 * 18, 26 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 4; var6++) {
            int var9 = var6;
            this.addSlot(new PlayerMenu__82076943(this, var1, var1.getSize() - 1 - var6, 8, 8 + var6 * 18, var9));
        }

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var10 = 0; var10 < 9; var10++) {
                this.addSlot(new InventorySlot(var1, var10 + (var7 + 1) * 9, 8 + var10 * 18, 84 + var7 * 18));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new InventorySlot(var1, var8, 8 + var8 * 18, 142));
        }

        this.onContentsChanged(this.craftingInventory);
    }

    @Override
    public void onContentsChanged(Inventory var1) {
        this.resultInventory.setItem(0, CraftingManager.getInstance().getResult(this.craftingInventory, this.player.world));
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            ItemStack var3 = this.craftingInventory.removeItemQuietly(var2);
            if (var3 != null) {
                var1.dropItem(var3);
            }
        }

        this.resultInventory.setItem(0, null);
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return true;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.moveItem(var5, 9, 45, true)) {
                    return null;
                }

                var4.onQuickMoved(var5, var3);
            } else if (var2 >= 1 && var2 < 5) {
                if (!this.moveItem(var5, 9, 45, false)) {
                    return null;
                }
            } else if (var2 >= 5 && var2 < 9) {
                if (!this.moveItem(var5, 9, 45, false)) {
                    return null;
                }
            } else if (var3.getItem() instanceof ArmorItem && !((InventorySlot)this.slots.get(5 + ((ArmorItem)var3.getItem()).slot)).hasItem()) {
                int var6 = 5 + ((ArmorItem)var3.getItem()).slot;
                if (!this.moveItem(var5, var6, var6 + 1, false)) {
                    return null;
                }
            } else if (var2 >= 9 && var2 < 36) {
                if (!this.moveItem(var5, 36, 45, false)) {
                    return null;
                }
            } else if (var2 >= 36 && var2 < 45) {
                if (!this.moveItem(var5, 9, 36, false)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 9, 45, false)) {
                return null;
            }

            if (var5.size == 0) {
                var4.setItem(null);
            } else {
                var4.markDirty();
            }

            if (var5.size == var3.size) {
                return null;
            }

            var4.onItemRemoved(var1, var5);
        }

        return var3;
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack var1, InventorySlot var2) {
        return var2.inventory != this.resultInventory && super.canRemoveForPickupAll(var1, var2);
    }
}

