package net.minecraft.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.class_1019;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeDispatcher;

public class PlayerScreenHandler extends ScreenHandler {
    public CraftingInventory craftingInventory = new CraftingInventory(this, 2, 2);
    public Inventory craftingResultInventory = new CraftingResultInventory();
    public boolean onServer = false;

    public PlayerScreenHandler(PlayerInventory var1) {
        this(var1, true);
    }

    public PlayerScreenHandler(PlayerInventory var1, boolean var2) {
        this.onServer = var2;
        this.addSlot(new CraftingResultSlot(var1.player, this.craftingInventory, this.craftingResultInventory, 0, 144, 36));

        for (int var3 = 0; var3 < 2; var3++) {
            for (int var4 = 0; var4 < 2; var4++) {
                this.addSlot(new Slot(this.craftingInventory, var4 + var3 * 2, 88 + var4 * 18, 26 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 4; var5++) {
            int var8 = var5;
            this.addSlot(new class_1019(this, var1, var1.getInvSize() - 1 - var5, 8, 8 + var5 * 18, var8));
        }

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.addSlot(new Slot(var1, var9 + (var6 + 1) * 9, 8 + var9 * 18, 84 + var6 * 18));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new Slot(var1, var7, 8 + var7 * 18, 142));
        }

        this.onContentChanged(this.craftingInventory);
    }

    @Override
    public void onContentChanged(Inventory var1) {
        this.craftingResultInventory.setInvStack(0, RecipeDispatcher.getInstance().method_3494(this.craftingInventory));
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            ItemStack var3 = this.craftingInventory.removeInvStack(var2);
            if (var3 != null) {
                var1.dropStack(var3);
            }
        }

        this.craftingResultInventory.setInvStack(0, null);
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return true;
    }

    @Override
    public ItemStack method_3265(int var1) {
        ItemStack var2 = null;
        Slot var3 = (Slot)this.slots.get(var1);
        if (var3 != null && var3.hasStack()) {
            ItemStack var4 = var3.getStack();
            var2 = var4.copy();
            if (var1 == 0) {
                if (!this.insertItem(var4, 9, 45, true)) {
                    return null;
                }

                var3.onStackChanged(var4, var2);
            } else if (var1 >= 1 && var1 < 5) {
                if (!this.insertItem(var4, 9, 45, false)) {
                    return null;
                }
            } else if (var1 >= 5 && var1 < 9) {
                if (!this.insertItem(var4, 9, 45, false)) {
                    return null;
                }
            } else if (var2.getItem() instanceof ArmorItem && !((Slot)this.slots.get(5 + ((ArmorItem)var2.getItem()).slot)).hasStack()) {
                int var5 = 5 + ((ArmorItem)var2.getItem()).slot;
                if (!this.insertItem(var4, var5, var5 + 1, false)) {
                    return null;
                }
            } else if (var1 >= 9 && var1 < 36) {
                if (!this.insertItem(var4, 36, 45, false)) {
                    return null;
                }
            } else if (var1 >= 36 && var1 < 45) {
                if (!this.insertItem(var4, 9, 36, false)) {
                    return null;
                }
            } else if (!this.insertItem(var4, 9, 45, false)) {
                return null;
            }

            if (var4.count == 0) {
                var3.setStack(null);
            } else {
                var3.markDirty();
            }

            if (var4.count == var2.count) {
                return null;
            }

            var3.method_3298(var4);
        }

        return var2;
    }
}

