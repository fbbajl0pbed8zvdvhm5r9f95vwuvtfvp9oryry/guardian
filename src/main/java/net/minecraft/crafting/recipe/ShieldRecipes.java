package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class ShieldRecipes {
    public void register(CraftingManager craftingManager) {
        craftingManager.register(new ShieldRecipes.Decoration());
    }

    static class Decoration extends Recipe {
        public Decoration() {
            super(new Identifier("shielddecoration"));
        }

        @Override
        public boolean matches(CraftingInventory craftingInventory, World world) {
            ItemStack itemStack = ItemStack.EMPTY;
            ItemStack itemStack2 = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (!itemStack3.isEmpty()) {
                    if (itemStack3.getItem() == Items.BANNER) {
                        if (!itemStack2.isEmpty()) {
                            return false;
                        }

                        itemStack2 = itemStack3;
                    } else {
                        if (itemStack3.getItem() != Items.SHIELD) {
                            return false;
                        }

                        if (!itemStack.isEmpty()) {
                            return false;
                        }

                        if (itemStack3.getNbt("BlockEntityTag") != null) {
                            return false;
                        }

                        itemStack = itemStack3;
                    }
                }
            }

            return !itemStack.isEmpty() && !itemStack2.isEmpty();
        }

        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            ItemStack itemStack = ItemStack.EMPTY;
            ItemStack itemStack2 = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (!itemStack3.isEmpty()) {
                    if (itemStack3.getItem() == Items.BANNER) {
                        itemStack = itemStack3;
                    } else if (itemStack3.getItem() == Items.SHIELD) {
                        itemStack2 = itemStack3.copy();
                    }
                }
            }

            if (itemStack2.isEmpty()) {
                return itemStack2;
            }

            NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
            NbtCompound nbtCompound2 = nbtCompound == null ? new NbtCompound() : nbtCompound.copy();
            nbtCompound2.putInt("Base", itemStack.getMetadata() & 15);
            itemStack2.addToNbt("BlockEntityTag", nbtCompound2);
            return itemStack2;
        }

        @Override
        public int size() {
            return 2;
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
                if (itemStack.getItem().hasRecipeRemainder()) {
                    defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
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
}

