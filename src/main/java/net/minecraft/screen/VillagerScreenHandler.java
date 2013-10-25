package net.minecraft.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.TradeOutputSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.village.TraderInventory;
import net.minecraft.world.World;

public class VillagerScreenHandler extends ScreenHandler {
    private Trader trader;
    private TraderInventory traderInventory;
    private final World world;

    public VillagerScreenHandler(PlayerInventory var1, Trader var2, World var3) {
        this.trader = var2;
        this.world = var3;
        this.traderInventory = new TraderInventory(var1.player, var2);
        this.addSlot(new Slot(this.traderInventory, 0, 36, 53));
        this.addSlot(new Slot(this.traderInventory, 1, 62, 53));
        this.addSlot(new TradeOutputSlot(var1.player, var2, this.traderInventory, 2, 120, 53));

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new Slot(var1, var5 + var4 * 9 + 9, 8 + var5 * 18, 84 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new Slot(var1, var6, 8 + var6 * 18, 142));
        }
    }

    public TraderInventory getTraderInventory() {
        return this.traderInventory;
    }

    @Override
    public void addListener(ScreenHandlerListener var1) {
        super.addListener(var1);
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();
    }

    @Override
    public void onContentChanged(Inventory var1) {
        this.traderInventory.updateRecipes();
        super.onContentChanged(var1);
    }

    public void setRecipeIndex(int var1) {
        this.traderInventory.setRecipeIndex(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.trader.getCurrentCustomer() == var1;
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 2) {
                if (!this.insertItem(var5, 3, 39, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
            } else if (var2 != 0 && var2 != 1) {
                if (var2 >= 3 && var2 < 30) {
                    if (!this.insertItem(var5, 30, 39, false)) {
                        return null;
                    }
                } else if (var2 >= 30 && var2 < 39 && !this.insertItem(var5, 3, 30, false)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 3, 39, false)) {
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
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.trader.setCurrentCustomer(null);
        super.close(var1);
        if (!this.world.isClient) {
            ItemStack var2 = this.traderInventory.removeInvStack(0);
            if (var2 != null) {
                var1.dropItem(var2, false);
            }

            var2 = this.traderInventory.removeInvStack(1);
            if (var2 != null) {
                var1.dropItem(var2, false);
            }
        }
    }
}

