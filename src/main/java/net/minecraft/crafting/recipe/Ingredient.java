package net.minecraft.crafting.recipe;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Ingredient implements Predicate<ItemStack> {
    public static final Ingredient EMPTY = new Ingredient() {
        @Override
        public boolean apply(@Nullable ItemStack itemStack) {
            return itemStack.isEmpty();
        }
    };
    private final ItemStack[] items;

    public Ingredient(ItemStack... itemStacks) {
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

    public static Ingredient of(Item... items) {
        ItemStack[] itemStacks = new ItemStack[items.length];

        for (int i = 0; i < items.length; i++) {
            itemStacks[i] = new ItemStack(items[i]);
        }

        return of(itemStacks);
    }

    public static Ingredient of(ItemStack... itemStacks) {
        return itemStacks.length == 0 ? EMPTY : new Ingredient(itemStacks);
    }
}

