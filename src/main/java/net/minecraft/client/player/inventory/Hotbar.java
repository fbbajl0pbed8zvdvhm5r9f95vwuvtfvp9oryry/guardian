package net.minecraft.client.player.inventory;

import com.google.common.collect.ForwardingList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class Hotbar extends ForwardingList<ItemStack> {
    private final NonNullList<ItemStack> items;

    public Hotbar() {
        this.items = NonNullList.withSize(Inventory.getSelectionSize(), ItemStack.EMPTY);
    }

    protected List<ItemStack> delegate() {
        return this.items;
    }

    public ListTag createTag() {
        ListTag listTag = new ListTag();
        Iterator var2 = this.delegate().iterator();

        while(var2.hasNext()) {
            ItemStack itemStack = (ItemStack)var2.next();
            listTag.add(itemStack.save(new CompoundTag()));
        }

        return listTag;
    }

    public void fromTag(ListTag listTag) {
        List<ItemStack> list = this.delegate();

        for(int i = 0; i < list.size(); ++i) {
            list.set(i, ItemStack.of(listTag.getCompound(i)));
        }

    }

    public boolean isEmpty() {
        Iterator var1 = this.delegate().iterator();

        ItemStack itemStack;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            itemStack = (ItemStack)var1.next();
        } while(itemStack.isEmpty());

        return false;
    }
}

