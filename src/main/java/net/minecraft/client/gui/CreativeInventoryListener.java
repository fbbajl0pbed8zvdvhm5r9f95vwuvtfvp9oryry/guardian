package net.minecraft.client.gui;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;

@Environment(EnvType.CLIENT)
public class CreativeInventoryListener implements ScreenHandlerListener {
    private final MinecraftClient client;

    public CreativeInventoryListener(MinecraftClient var1) {
        this.client = var1;
    }

    @Override
    public void updateScreenHandler(ScreenHandler var1, List var2) {
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandler var1, int var2, ItemStack var3) {
        this.client.interactionManager.clickCreativeStack(var3, var2);
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandler var1, int var2, int var3) {
    }

    @Override
    public void onScreenHandlerInventoryUpdate(ScreenHandler var1, Inventory var2) {
    }
}

