package net.minecraft.world.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public interface ContainerListener {
    void refreshContainer(AbstractContainerMenu containerToSend, NonNullList<ItemStack> itemsList);

    /**
     * Sends the contents of an inventory slot to the client-side Container. This doesn't have to match the actual contents of that slot.
     */
    void slotChanged(AbstractContainerMenu containerToSend, int slotInd, ItemStack stack);

    void setContainerData(AbstractContainerMenu container, int varToUpdate, int newValue);
}

