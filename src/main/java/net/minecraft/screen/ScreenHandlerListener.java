package net.minecraft.screen;

import java.util.List;
import net.minecraft.item.ItemStack;

public interface ScreenHandlerListener {
    void updateScreenHandler(ScreenHandler handler, List list);

    void onScreenHandlerSlotUpdate(ScreenHandler handler, int slotId, ItemStack stack);

    void onScreenHandlerPropertyUpdate(ScreenHandler handler, int propertyId, int value);
}

