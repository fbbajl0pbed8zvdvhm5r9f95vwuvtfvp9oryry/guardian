package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class CloneBookRecipe extends Recipe {
    public CloneBookRecipe() {
        super(new Identifier("bookcloning"));
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        int i = 0;
        ItemStack itemStack = ItemStack.EMPTY;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (!itemStack2.isEmpty()) {
                if (itemStack2.getItem() == Items.WRITTEN_BOOK) {
                    if (!itemStack.isEmpty()) {
                        return false;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.WRITABLE_BOOK) {
                        return false;
                    }

                    i++;
                }
            }
        }

        return !itemStack.isEmpty() && itemStack.hasNbt() && i > 0;
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        int i = 0;
        ItemStack itemStack = ItemStack.EMPTY;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (!itemStack2.isEmpty()) {
                if (itemStack2.getItem() == Items.WRITTEN_BOOK) {
                    if (!itemStack.isEmpty()) {
                        return ItemStack.EMPTY;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.WRITABLE_BOOK) {
                        return ItemStack.EMPTY;
                    }

                    i++;
                }
            }
        }

        if (!itemStack.isEmpty() && itemStack.hasNbt() && i >= 1 && WrittenBookItem.getGeneration(itemStack) < 2) {
            ItemStack itemStack3 = new ItemStack(Items.WRITTEN_BOOK, i);
            itemStack3.setNbt(itemStack.getNbt().copy());
            itemStack3.getNbt().putInt("generation", WrittenBookItem.getGeneration(itemStack) + 1);
            if (itemStack.hasCustomHoverName()) {
                itemStack3.setHoverName(itemStack.getHoverName());
            }

            return itemStack3;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public int size() {
        return 9;
    }

    @Override
    public ItemStack getResult() {
        return ItemStack.EMPTY;
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack.getItem() instanceof WrittenBookItem) {
                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setSize(1);
                defaultedList.set(i, itemStack2);
                break;
            }
        }

        return defaultedList;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List<ItemStack> getIngredients() {
        return Lists.newArrayList();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}

