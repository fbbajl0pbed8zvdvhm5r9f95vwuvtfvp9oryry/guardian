package net.minecraft.client.gui.screen.inventory.menu;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class CreativeInventoryListener implements InventoryMenuListener {
    private final Minecraft minecraft;

    public CreativeInventoryListener(Minecraft var1) {
        this.minecraft = var1;
    }

    @Override
    public void onMenuChanged(InventoryMenu var1, List var2) {
    }

    @Override
    public void onSlotChanged(InventoryMenu var1, int var2, ItemStack var3) {
        this.minecraft.interactionManager.addItemToCreativeMenu(var3, var2);
    }

    @Override
    public void onDataChanged(InventoryMenu var1, int var2, int var3) {
    }

    @Override
    public void updateData(InventoryMenu var1, Inventory var2) {
    }
}

