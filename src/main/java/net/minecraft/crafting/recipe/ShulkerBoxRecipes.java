package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class ShulkerBoxRecipes {
    void register(CraftingManager craftingManager) {
        craftingManager.register(new ShulkerBoxRecipes.Coloring());
    }

    static class Coloring extends Recipe {
        public Coloring() {
            super(new Identifier("shulkerboxcoloring"));
        }

        @Override
        public boolean matches(CraftingInventory craftingInventory, World world) {
            int i = 0;
            int j = 0;

            for (int k = 0; k < craftingInventory.getSize(); k++) {
                ItemStack itemStack = craftingInventory.getItem(k);
                if (!itemStack.isEmpty()) {
                    if (Block.byItem(itemStack.getItem()) instanceof ShulkerBoxBlock) {
                        i++;
                    } else {
                        if (itemStack.getItem() != Items.DYE) {
                            return false;
                        }

                        j++;
                    }

                    if (j > 1 || i > 1) {
                        return false;
                    }
                }
            }

            return i == 1 && j == 1;
        }

        @Override
        public ItemStack getResult(CraftingInventory craftingInventory) {
            ItemStack itemStack = ItemStack.EMPTY;
            ItemStack itemStack2 = ItemStack.EMPTY;

            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack3 = craftingInventory.getItem(i);
                if (!itemStack3.isEmpty()) {
                    if (Block.byItem(itemStack3.getItem()) instanceof ShulkerBoxBlock) {
                        itemStack = itemStack3;
                    } else if (itemStack3.getItem() == Items.DYE) {
                        itemStack2 = itemStack3;
                    }
                }
            }

            ItemStack itemStack4 = ShulkerBoxBlock.getItemForColor(DyeColor.byMetadata(itemStack2.getMetadata()));
            if (itemStack.hasNbt()) {
                itemStack4.setNbt(itemStack.getNbt().copy());
            }

            return itemStack4;
        }

        @Override
        public int size() {
            return 10;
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

