package net.minecraft.inventory.menu;

import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CraftingTableMenu extends InventoryMenu {
    public CraftingInventory inventory = new CraftingInventory(this, 3, 3);
    public Inventory resultInventory = new ResultInventory();
    private World world;
    private int x;
    private int y;
    private int z;

    public CraftingTableMenu(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        this.world = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.addSlot(new CraftingResultSlot(var1.player, this.inventory, this.resultInventory, 0, 124, 35));

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var7 = 0; var7 < 3; var7++) {
                this.addSlot(new InventorySlot(this.inventory, var7 + var6 * 3, 30 + var7 * 18, 17 + var6 * 18));
            }
        }

        for (int var8 = 0; var8 < 3; var8++) {
            for (int var10 = 0; var10 < 9; var10++) {
                this.addSlot(new InventorySlot(var1, var10 + var8 * 9 + 9, 8 + var10 * 18, 84 + var8 * 18));
            }
        }

        for (int var9 = 0; var9 < 9; var9++) {
            this.addSlot(new InventorySlot(var1, var9, 8 + var9 * 18, 142));
        }

        this.onContentsChanged(this.inventory);
    }

    @Override
    public void onContentsChanged(Inventory var1) {
        this.resultInventory.setItem(0, CraftingManager.getInstance().getResult(this.inventory, this.world));
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        if (!this.world.isMultiplayer) {
            for (int var2 = 0; var2 < 9; var2++) {
                ItemStack var3 = this.inventory.removeItemQuietly(var2);
                if (var3 != null) {
                    var1.dropItem(var3, false);
                }
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlock(this.x, this.y, this.z) != Blocks.CRAFTING_TABLE
            ? false
            : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.moveItem(var5, 10, 46, true)) {
                    return null;
                }

                var4.onQuickMoved(var5, var3);
            } else if (var2 >= 10 && var2 < 37) {
                if (!this.moveItem(var5, 37, 46, false)) {
                    return null;
                }
            } else if (var2 >= 37 && var2 < 46) {
                if (!this.moveItem(var5, 10, 37, false)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 10, 46, false)) {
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

