package net.minecraft.crafting.recipe;

import com.google.common.base.Predicate;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparators;
import it.unimi.dsi.fastutil.ints.IntList;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;

public class Ingredient implements Predicate<ItemStack> {
    public static final Ingredient EMPTY = new Ingredient() {
        @Override
        public boolean apply(@Nullable ItemStack itemStack) {
            return itemStack.isEmpty();
        }
    };
    private final ItemStack[] items;
    @Environment(EnvType.CLIENT)
    private IntList ids;

    private Ingredient(ItemStack... itemStacks) {
        this.items = itemStacks;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack[] getItems() {
        return this.items;
    }

    public boolean apply(@Nullable ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }

        for (ItemStack itemStack2 : this.items) {
            if (itemStack2.getItem() == itemStack.getItem()) {
                int i = itemStack2.getMetadata();
                if (i == 32767 || i == itemStack.getMetadata()) {
                    return true;
                }
            }
        }

        return false;
    }

    public static Ingredient of(Item item) {
        return of(new ItemStack[]{new ItemStack(item, 1, 32767)});
    }

    @Environment(EnvType.CLIENT)
    public IntList getIds() {
        if (this.ids == null) {
            this.ids = new IntArrayList(this.items.length);

            for (ItemStack itemStack : this.items) {
                this.ids.add(StackedContents.getStackingIndex(itemStack));
            }

            this.ids.sort(IntComparators.NATURAL_COMPARATOR);
        }

        return this.ids;
    }

    public static Ingredient of(Item... items) {
        ItemStack[] itemStacks = new ItemStack[items.length];

        for (int i = 0; i < items.length; i++) {
            itemStacks[i] = new ItemStack(items[i]);
        }

        return of(itemStacks);
    }

    public static Ingredient of(ItemStack... itemStacks) {
        if (itemStacks.length > 0) {
            for (ItemStack itemStack : itemStacks) {
                if (!itemStack.isEmpty()) {
                    return new Ingredient(itemStacks);
                }
            }
        }

        return EMPTY;
    }
}

