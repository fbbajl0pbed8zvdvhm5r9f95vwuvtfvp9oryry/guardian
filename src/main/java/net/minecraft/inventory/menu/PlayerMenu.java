package net.minecraft.inventory.menu;

import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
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
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if (var1 == 0) {
                if (!this.moveItem(var4, 9, 45, true)) {
                    return null;
                }

                var3.onQuickMoved(var4, var2);
            } else if (var1 >= 1 && var1 < 5) {
                if (!this.moveItem(var4, 9, 45, false)) {
                    return null;
                }
            } else if (var1 >= 5 && var1 < 9) {
                if (!this.moveItem(var4, 9, 45, false)) {
                    return null;
                }
            } else if (var2.getItem() instanceof ArmorItem && !((InventorySlot)this.slots.get(5 + ((ArmorItem)var2.getItem()).slot)).hasItem()) {
                int var5 = 5 + ((ArmorItem)var2.getItem()).slot;
                if (!this.moveItem(var4, var5, var5 + 1, false)) {
                    return null;
                }
            } else if (var1 >= 9 && var1 < 36) {
                if (!this.moveItem(var4, 36, 45, false)) {
                    return null;
                }
            } else if (var1 >= 36 && var1 < 45) {
                if (!this.moveItem(var4, 9, 36, false)) {
                    return null;
                }
            } else if (!this.moveItem(var4, 9, 45, false)) {
                return null;
            }

            if (var4.size == 0) {
                var3.setItem(null);
            } else {
                var3.markDirty();
            }

            if (var4.size == var2.size) {
                return null;
            }

            var3.onItemRemoved(var4);
        }

        return var2;
    }
}

