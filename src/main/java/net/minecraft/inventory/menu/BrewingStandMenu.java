package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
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

        for (InventoryMenuListener var2 : this.listeners) {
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
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if ((var1 < 0 || var1 > 2) && var1 != 3) {
                if (!this.ingredientSlot.hasItem() && this.ingredientSlot.isItemAllowed(var4)) {
                    if (!this.moveItem(var4, 3, 4, false)) {
                        return null;
                    }
                } else if (BrewingStandMenu__PotionSlot.matches(var2)) {
                    if (!this.moveItem(var4, 0, 3, false)) {
                        return null;
                    }
                } else if (var1 >= 4 && var1 < 31) {
                    if (!this.moveItem(var4, 31, 40, false)) {
                        return null;
                    }
                } else if (var1 >= 31 && var1 < 40) {
                    if (!this.moveItem(var4, 4, 31, false)) {
                        return null;
                    }
                } else if (!this.moveItem(var4, 4, 40, false)) {
                    return null;
                }
            } else {
                if (!this.moveItem(var4, 4, 40, true)) {
                    return null;
                }

                var3.onQuickMoved(var4, var2);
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

