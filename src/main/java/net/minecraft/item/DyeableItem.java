package net.minecraft.item;

import java.util.List;
import net.minecraft.nbt.CompoundTag;

public interface DyeableItem {
    default boolean hasColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getSubCompoundTag("display");
        return compoundTag != null && compoundTag.containsKey("color", 99);
    }

    default int getColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getSubCompoundTag("display");
        return compoundTag != null && compoundTag.containsKey("color", 99) ? compoundTag.getInt("color") : 10511680;
    }

    default void removeColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getSubCompoundTag("display");
        if (compoundTag != null && compoundTag.containsKey("color")) {
            compoundTag.remove("color");
        }
    }

    default void setColor(ItemStack itemStack, int i) {
        itemStack.getOrCreateSubCompoundTag("display").putInt("color", i);
    }

    static ItemStack applyDyes(ItemStack itemStack, List<DyeItem> list) {
        ItemStack itemStack2 = ItemStack.EMPTY;
        int[] is = new int[3];
        int i = 0;
        int j = 0;
        DyeableItem dyeableItem = null;
        Item item = itemStack.getItem();
        if (item instanceof DyeableItem) {
            dyeableItem = (DyeableItem)item;
            itemStack2 = itemStack.copy();
            itemStack2.setAmount(1);
            if (dyeableItem.hasColor(itemStack)) {
                int k = dyeableItem.getColor(itemStack2);
                float f = (k >> 16 & 0xFF) / 255.0F;
                float g = (k >> 8 & 0xFF) / 255.0F;
                float h = (k & 0xFF) / 255.0F;
                i = (int)(i + Math.max(f, Math.max(g, h)) * 255.0F);
                is[0] = (int)(is[0] + f * 255.0F);
                is[1] = (int)(is[1] + g * 255.0F);
                is[2] = (int)(is[2] + h * 255.0F);
                j++;
            }

            for (DyeItem dyeItem : list) {
                float[] fs = dyeItem.getColor().getColorComponents();
                int l = (int)(fs[0] * 255.0F);
                int m = (int)(fs[1] * 255.0F);
                int n = (int)(fs[2] * 255.0F);
                i += Math.max(l, Math.max(m, n));
                is[0] += l;
                is[1] += m;
                is[2] += n;
                j++;
            }
        }

        if (dyeableItem == null) {
            return ItemStack.EMPTY;
        }

        int o = is[0] / j;
        int p = is[1] / j;
        int q = is[2] / j;
        float r = (float)i / j;
        float s = Math.max(o, Math.max(p, q));
        o = (int)(o * r / s);
        p = (int)(p * r / s);
        q = (int)(q * r / s);
        int t = o;
        t = (t << 8) + p;
        t = (t << 8) + q;
        dyeableItem.setColor(itemStack2, t);
        return itemStack2;
    }
}

