package net.minecraft.item;

import java.util.List;
import net.minecraft.nbt.NbtCompound;

public interface DyeableArmorItem {
    default boolean hasColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", 99);
    }

    default int getColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", 99) ? nbtCompound.getInt("color") : 10511680;
    }

    default void removeColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        if (nbtCompound != null && nbtCompound.contains("color")) {
            nbtCompound.remove("color");
        }
    }

    default void setColor(ItemStack itemStack, int i) {
        itemStack.getOrCreateNbt("display").putInt("color", i);
    }

    static ItemStack m_12247440(ItemStack itemStack, List<DyeItem> list) {
        ItemStack itemStack2 = ItemStack.EMPTY;
        int[] is = new int[3];
        int i = 0;
        int j = 0;
        DyeableArmorItem dyeableArmorItem = null;
        Item item = itemStack.getItem();
        if (item instanceof DyeableArmorItem) {
            dyeableArmorItem = (DyeableArmorItem)item;
            itemStack2 = itemStack.copy();
            itemStack2.setSize(1);
            if (dyeableArmorItem.hasColor(itemStack)) {
                int k = dyeableArmorItem.getColor(itemStack2);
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
                float[] fs = dyeItem.getColor().getTextureDiffuseColors();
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

        if (dyeableArmorItem == null) {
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
        dyeableArmorItem.setColor(itemStack2, t);
        return itemStack2;
    }
}

