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

    public CreativeInventoryListener(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void onMenuChanged(InventoryMenu inventoryMenu, List<ItemStack> list) {
    }

    @Override
    public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
        this.minecraft.interactionManager.addItemToCreativeMenu(itemStack, i);
    }

    @Override
    public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
    }

    @Override
    public void updateData(InventoryMenu inventoryMenu, Inventory inventory) {
    }
}

