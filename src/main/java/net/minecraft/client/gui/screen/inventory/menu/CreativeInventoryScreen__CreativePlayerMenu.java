package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class CreativeInventoryScreen__CreativePlayerMenu extends InventoryMenu {
    public List items = Lists.newArrayList();

    public CreativeInventoryScreen__CreativePlayerMenu(PlayerEntity var1) {
        PlayerInventory var2 = var1.inventory;

        for (int var3 = 0; var3 < 5; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.addSlot(new InventorySlot(CreativeInventoryScreen.getInventory(), var3 * 9 + var4, 9 + var4 * 18, 18 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.addSlot(new InventorySlot(var2, var5, 9 + var5 * 18, 112));
        }

        this.scrollItems(0.0F);
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return true;
    }

    public void scrollItems(float var1) {
        int var2 = (this.items.size() + 9 - 1) / 9 - 5;
        int var3 = (int)(var1 * var2 + 0.5);
        if (var3 < 0) {
            var3 = 0;
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                int var6 = var5 + (var4 + var3) * 9;
                if (var6 >= 0 && var6 < this.items.size()) {
                    CreativeInventoryScreen.getInventory().setItem(var5 + var4 * 9, (ItemStack)this.items.get(var6));
                } else {
                    CreativeInventoryScreen.getInventory().setItem(var5 + var4 * 9, null);
                }
            }
        }
    }

    public boolean isMaxTabsReached() {
        return this.items.size() > 45;
    }

    @Override
    protected void clickSlot(int var1, int var2, boolean var3, PlayerEntity var4) {
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        if (var2 >= this.slots.size() - 9 && var2 < this.slots.size()) {
            InventorySlot var3 = (InventorySlot)this.slots.get(var2);
            if (var3 != null && var3.hasItem()) {
                var3.setItem(null);
            }
        }

        return null;
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack var1, InventorySlot var2) {
        return var2.y > 90;
    }

    @Override
    public boolean canClickDragInto(InventorySlot var1) {
        return var1.inventory instanceof PlayerInventory || var1.y > 90 && var1.x <= 162;
    }
}

