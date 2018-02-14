package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class CloneBookRecipe extends CustomRecipe {
    public CloneBookRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        int i = 0;
        ItemStack itemStack = ItemStack.EMPTY;

        for (int j = 0; j < inventory.getSize(); j++) {
            ItemStack itemStack2 = inventory.getItem(j);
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
    public ItemStack getResult(Inventory inventory) {
        int i = 0;
        ItemStack itemStack = ItemStack.EMPTY;

        for (int j = 0; j < inventory.getSize(); j++) {
            ItemStack itemStack2 = inventory.getItem(j);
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
            NbtCompound nbtCompound = itemStack.getNbt().copy();
            nbtCompound.putInt("generation", WrittenBookItem.getGeneration(itemStack) + 1);
            itemStack3.setNbt(nbtCompound);
            return itemStack3;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(Inventory inventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(inventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (itemStack.getItem().hasRecipeRemainder()) {
                defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
            } else if (itemStack.getItem() instanceof WrittenBookItem) {
                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setSize(1);
                defaultedList.set(i, itemStack2);
                break;
            }
        }

        return defaultedList;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.CLONE_BOOK;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i >= 3 && j >= 3;
    }
}

