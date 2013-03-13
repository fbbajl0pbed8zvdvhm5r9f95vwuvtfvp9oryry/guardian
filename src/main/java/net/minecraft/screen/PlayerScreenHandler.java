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
    private final PlayerEntity owner;

    public PlayerScreenHandler(PlayerInventory var1, boolean var2, PlayerEntity var3) {
        this.onServer = var2;
        this.owner = var3;
        this.addSlot(new CraftingResultSlot(var1.player, this.craftingInventory, this.craftingResultInventory, 0, 144, 36));

        for (int var4 = 0; var4 < 2; var4++) {
            for (int var5 = 0; var5 < 2; var5++) {
                this.addSlot(new Slot(this.craftingInventory, var5 + var4 * 2, 88 + var5 * 18, 26 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 4; var6++) {
            int var9 = var6;
            this.addSlot(new class_1019(this, var1, var1.getInvSize() - 1 - var6, 8, 8 + var6 * 18, var9));
        }

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var10 = 0; var10 < 9; var10++) {
                this.addSlot(new Slot(var1, var10 + (var7 + 1) * 9, 8 + var10 * 18, 84 + var7 * 18));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new Slot(var1, var8, 8 + var8 * 18, 142));
        }

        this.onContentChanged(this.craftingInventory);
    }

    @Override
    public void onContentChanged(Inventory var1) {
        this.craftingResultInventory.setInvStack(0, RecipeDispatcher.getInstance().matches(this.craftingInventory, this.owner.world));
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
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.insertItem(var5, 9, 45, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
            } else if (var2 >= 1 && var2 < 5) {
                if (!this.insertItem(var5, 9, 45, false)) {
                    return null;
                }
            } else if (var2 >= 5 && var2 < 9) {
                if (!this.insertItem(var5, 9, 45, false)) {
                    return null;
                }
            } else if (var3.getItem() instanceof ArmorItem && !((Slot)this.slots.get(5 + ((ArmorItem)var3.getItem()).slot)).hasStack()) {
                int var6 = 5 + ((ArmorItem)var3.getItem()).slot;
                if (!this.insertItem(var5, var6, var6 + 1, false)) {
                    return null;
                }
            } else if (var2 >= 9 && var2 < 36) {
                if (!this.insertItem(var5, 36, 45, false)) {
                    return null;
                }
            } else if (var2 >= 36 && var2 < 45) {
                if (!this.insertItem(var5, 9, 36, false)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 9, 45, false)) {
                return null;
            }

            if (var5.count == 0) {
                var4.setStack(null);
            } else {
                var4.markDirty();
            }

            if (var5.count == var3.count) {
                return null;
            }

            var4.onTakeItem(var1, var5);
        }

        return var3;
    }

    @Override
    public boolean canInsertIntoSlot(ItemStack var1, Slot var2) {
        return var2.inventory != this.craftingResultInventory && super.canInsertIntoSlot(var1, var2);
    }
}

