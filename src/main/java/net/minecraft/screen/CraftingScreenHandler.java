package net.minecraft.screen;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.world.World;

public class CraftingScreenHandler extends ScreenHandler {
    public CraftingInventory craftingInv = new CraftingInventory(this, 3, 3);
    public Inventory resultInv = new CraftingResultInventory();
    private World world;
    private int field_4109;
    private int field_4110;
    private int field_4111;

    public CraftingScreenHandler(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        this.world = var2;
        this.field_4109 = var3;
        this.field_4110 = var4;
        this.field_4111 = var5;
        this.addSlot(new CraftingResultSlot(var1.player, this.craftingInv, this.resultInv, 0, 124, 35));

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var7 = 0; var7 < 3; var7++) {
                this.addSlot(new Slot(this.craftingInv, var7 + var6 * 3, 30 + var7 * 18, 17 + var6 * 18));
            }
        }

        for (int var8 = 0; var8 < 3; var8++) {
            for (int var10 = 0; var10 < 9; var10++) {
                this.addSlot(new Slot(var1, var10 + var8 * 9 + 9, 8 + var10 * 18, 84 + var8 * 18));
            }
        }

        for (int var9 = 0; var9 < 9; var9++) {
            this.addSlot(new Slot(var1, var9, 8 + var9 * 18, 142));
        }

        this.onContentChanged(this.craftingInv);
    }

    @Override
    public void onContentChanged(Inventory var1) {
        this.resultInv.setInvStack(0, RecipeDispatcher.getInstance().matches(this.craftingInv, this.world));
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        if (!this.world.isClient) {
            for (int var2 = 0; var2 < 9; var2++) {
                ItemStack var3 = this.craftingInv.removeInvStack(var2);
                if (var3 != null) {
                    var1.dropItem(var3, false);
                }
            }
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.world.getBlock(this.field_4109, this.field_4110, this.field_4111) != Blocks.CRAFTING_TABLE
            ? false
            : !(var1.squaredDistanceTo(this.field_4109 + 0.5, this.field_4110 + 0.5, this.field_4111 + 0.5) > 64.0);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.insertItem(var5, 10, 46, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
            } else if (var2 >= 10 && var2 < 37) {
                if (!this.insertItem(var5, 37, 46, false)) {
                    return null;
                }
            } else if (var2 >= 37 && var2 < 46) {
                if (!this.insertItem(var5, 10, 37, false)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 10, 46, false)) {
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
        return var2.inventory != this.resultInv && super.canInsertIntoSlot(var1, var2);
    }
}

