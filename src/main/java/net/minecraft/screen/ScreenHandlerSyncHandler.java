package net.minecraft.screen;

import java.util.List;
import net.minecraft.class_10927;
import net.minecraft.item.ItemStack;

public interface ScreenHandlerSyncHandler {
    void updateState(ScreenHandler handler, List<ItemStack> list, ItemStack cursorStack, int[] properties);

    void updateSlot(ScreenHandler handler, int slot, ItemStack stack);

    void updateCursorStack(ScreenHandler handler, ItemStack stack);

    void updateProperty(ScreenHandler handler, int property, int value);

    class_10927 method_68735();
}

