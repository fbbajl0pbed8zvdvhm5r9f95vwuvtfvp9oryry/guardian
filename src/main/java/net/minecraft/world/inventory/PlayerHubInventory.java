package net.minecraft.world.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public class PlayerHubInventory extends SimpleContainer {
    public PlayerHubInventory(int i) {
        super(i);
    }

    @Override
    public void fromTag(ListTag listTag, HolderLookup.Provider provider) {
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.setItem(i, ItemStack.EMPTY);
        }

        for (int j = 0; j < listTag.size(); j++) {
            CompoundTag compoundTag = listTag.getCompoundOrEmpty(j);
            int k = compoundTag.getByteOr("Slot", (byte)0) & 255;
            if (k >= 0 && k < this.getContainerSize()) {
                this.setItem(k, ItemStack.parse(provider, compoundTag).orElse(ItemStack.EMPTY));
            }
        }
    }

    @Override
    public ListTag createTag(HolderLookup.Provider provider) {
        ListTag listTag = new ListTag();

        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack itemStack = this.getItem(i);
            if (!itemStack.isEmpty()) {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putByte("Slot", (byte)i);
                listTag.add(itemStack.save(provider, compoundTag));
            }
        }

        return listTag;
    }
}

