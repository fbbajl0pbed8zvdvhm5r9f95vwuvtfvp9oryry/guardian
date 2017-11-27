package net.minecraft.client;

import com.google.common.collect.ForwardingList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.DefaultedList;

@Environment(EnvType.CLIENT)
public class Hotbar extends ForwardingList<ItemStack> {
    private final DefaultedList<ItemStack> items = DefaultedList.of(PlayerInventory.getHotbarSize(), ItemStack.EMPTY);

    @Override
    protected List<ItemStack> delegate() {
        return this.items;
    }

    public NbtList toNbt() {
        NbtList nbtList = new NbtList();

        for (ItemStack itemStack : this.delegate()) {
            nbtList.addElement(itemStack.writeNbt(new NbtCompound()));
        }

        return nbtList;
    }

    public void readNbt(NbtList nbtList) {
        List<ItemStack> list = this.delegate();

        for (int i = 0; i < list.size(); i++) {
            list.set(i, ItemStack.fromNbt(nbtList.getCompound(i)));
        }
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.delegate()) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }
}

