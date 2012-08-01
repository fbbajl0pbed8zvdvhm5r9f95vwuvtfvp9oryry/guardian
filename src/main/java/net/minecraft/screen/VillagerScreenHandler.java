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
    public ItemStack method_3265(int var1) {
        ItemStack var2 = null;
        Slot var3 = (Slot)this.slots.get(var1);
        if (var3 != null && var3.hasStack()) {
            ItemStack var4 = var3.getStack();
            var2 = var4.copy();
            if (var1 == 2) {
                if (!this.insertItem(var4, 3, 39, true)) {
                    return null;
                }

                var3.onStackChanged(var4, var2);
            } else if (var1 != 0 && var1 != 1) {
                if (var1 >= 3 && var1 < 30) {
                    if (!this.insertItem(var4, 30, 39, false)) {
                        return null;
                    }
                } else if (var1 >= 30 && var1 < 39 && !this.insertItem(var4, 3, 30, false)) {
                    return null;
                }
            } else if (!this.insertItem(var4, 3, 39, false)) {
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

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.trader.setCurrentCustomer(null);
        super.close(var1);
        if (!this.world.isClient) {
            ItemStack var2 = this.traderInventory.removeInvStack(0);
            if (var2 != null) {
                var1.dropStack(var2);
            }

            var2 = this.traderInventory.removeInvStack(1);
            if (var2 != null) {
                var1.dropStack(var2);
            }
        }
    }
}

