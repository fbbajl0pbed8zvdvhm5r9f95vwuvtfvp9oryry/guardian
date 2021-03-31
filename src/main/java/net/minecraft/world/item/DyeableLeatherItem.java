package net.minecraft.world.item;

import java.util.List;
import net.minecraft.nbt.CompoundTag;

public interface DyeableLeatherItem {
    String TAG_COLOR = "color";
    String TAG_DISPLAY = "display";
    int DEFAULT_LEATHER_COLOR = 10511680;

    default boolean hasCustomColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTagElement("display");
        return compoundTag != null && compoundTag.contains("color", 99);
    }

    default int getColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTagElement("display");
        return compoundTag != null && compoundTag.contains("color", 99) ? compoundTag.getInt("color") : 10511680;
    }

    default void clearColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTagElement("display");
        if (compoundTag != null && compoundTag.contains("color")) {
            compoundTag.remove("color");
        }
    }

    default void setColor(ItemStack itemStack, int i) {
        itemStack.getOrCreateTagElement("display").putInt("color", i);
    }

    static ItemStack dyeArmor(ItemStack itemStack, List<DyeItem> list) {
        ItemStack itemStack2 = ItemStack.EMPTY;
        int[] is = new int[3];
        int i = 0;
        int j = 0;
        DyeableLeatherItem dyeableLeatherItem = null;
        Item item = itemStack.getItem();
        if (item instanceof DyeableLeatherItem) {
            dyeableLeatherItem = (DyeableLeatherItem)item;
            itemStack2 = itemStack.copy();
            itemStack2.setCount(1);
            if (dyeableLeatherItem.hasCustomColor(itemStack)) {
                int k = dyeableLeatherItem.getColor(itemStack2);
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
                float[] fs = dyeItem.getDyeColor().getTextureDiffuseColors();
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

        if (dyeableLeatherItem == null) {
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
        dyeableLeatherItem.setColor(itemStack2, t);
        return itemStack2;
    }
}

