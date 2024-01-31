package net.minecraft.item;

import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.tag.ItemTags;

public interface DyeableItem {
    String COLOR_KEY = "color";
    String DISPLAY_KEY = "display";
    int DEFAULT_COLOR = 10511680;

    static boolean hasColor(ItemStack stack) {
        NbtCompound nbtCompound = stack.getSubNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", NbtElement.NUMBER_TYPE);
    }

    static int getColor(ItemStack stack) {
        NbtCompound nbtCompound = stack.getSubNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", NbtElement.NUMBER_TYPE) ? nbtCompound.getInt("color") : 10511680;
    }

    static void removeColor(ItemStack stack) {
        NbtCompound nbtCompound = stack.getSubNbt("display");
        if (nbtCompound != null && nbtCompound.contains("color")) {
            nbtCompound.remove("color");
        }
    }

    static void setColor(ItemStack stack, int color) {
        stack.getOrCreateSubNbt("display").putInt("color", color);
    }

    static ItemStack blendAndSetColor(ItemStack stack, List<DyeItem> colors) {
        if (!stack.isIn(ItemTags.DYEABLE)) {
            return ItemStack.EMPTY;
        }

        int[] is = new int[3];
        int i = 0;
        int j = 0;
        ItemStack itemStack = stack.copyWithCount(1);
        if (hasColor(stack)) {
            int k = getColor(itemStack);
            float f = (k >> 16 & 0xFF) / 255.0F;
            float g = (k >> 8 & 0xFF) / 255.0F;
            float h = (k & 0xFF) / 255.0F;
            i += (int)(Math.max(f, Math.max(g, h)) * 255.0F);
            is[0] += (int)(f * 255.0F);
            is[1] += (int)(g * 255.0F);
            is[2] += (int)(h * 255.0F);
            j++;
        }

        for (DyeItem dyeItem : colors) {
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
        setColor(itemStack, t);
        return itemStack;
    }
}

