package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class BrewingStandMenu extends InventoryMenu {
    private BrewingStandBlockEntity brewingStand;
    private final InventorySlot ingredientSlot;
    private int timer = 0;

    public BrewingStandMenu(PlayerInventory var1, BrewingStandBlockEntity var2) {
        this.brewingStand = var2;
        this.addSlot(new BrewingStandMenu__PotionSlot(var1.player, var2, 0, 56, 46));
        this.addSlot(new BrewingStandMenu__PotionSlot(var1.player, var2, 1, 79, 53));
        this.addSlot(new BrewingStandMenu__PotionSlot(var1.player, var2, 2, 102, 46));
        this.ingredientSlot = this.addSlot(new BrewingStandMenu__IngredientSlot(this, var2, 3, 79, 17));

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.addSlot(new InventorySlot(var1, var4 + var3 * 9 + 9, 8 + var4 * 18, 84 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.addSlot(new InventorySlot(var1, var5, 8 + var5 * 18, 142));
        }
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.onDataChanged(this, 0, this.brewingStand.getTimer());
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            InventoryMenuListener var2 = (InventoryMenuListener)this.listeners.get(var1);
            if (this.timer != this.brewingStand.getTimer()) {
                var2.onDataChanged(this, 0, this.brewingStand.getTimer());
            }
        }

        this.timer = this.brewingStand.getTimer();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        if (var1 == 0) {
            this.brewingStand.setTimer(var2);
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.brewingStand.isValid(var1);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if ((var2 < 0 || var2 > 2) && var2 != 3) {
                if (!this.ingredientSlot.hasItem() && this.ingredientSlot.isItemAllowed(var5)) {
                    if (!this.moveItem(var5, 3, 4, false)) {
                        return null;
                    }
                } else if (BrewingStandMenu__PotionSlot.matches(var3)) {
                    if (!this.moveItem(var5, 0, 3, false)) {
                        return null;
                    }
                } else if (var2 >= 4 && var2 < 31) {
                    if (!this.moveItem(var5, 31, 40, false)) {
                        return null;
                    }
                } else if (var2 >= 31 && var2 < 40) {
                    if (!this.moveItem(var5, 4, 31, false)) {
                        return null;
                    }
                } else if (!this.moveItem(var5, 4, 40, false)) {
                    return null;
                }
            } else {
                if (!this.moveItem(var5, 4, 40, true)) {
                    return null;
                }

                var4.onQuickMoved(var5, var3);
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
}

