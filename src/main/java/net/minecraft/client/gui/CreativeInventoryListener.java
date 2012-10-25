package net.minecraft.client.gui;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;

@Environment(EnvType.CLIENT)
public class CreativeInventoryListener implements ScreenHandlerListener {
    private final Minecraft field_5120;

    public CreativeInventoryListener(Minecraft var1) {
        this.field_5120 = var1;
    }

    @Override
    public void updateScreenHandler(ScreenHandler var1, List var2) {
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandler var1, int var2, ItemStack var3) {
        this.field_5120.interactionManager.clickCreativeStack(var3, var2);
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandler var1, int var2, int var3) {
    }
}

