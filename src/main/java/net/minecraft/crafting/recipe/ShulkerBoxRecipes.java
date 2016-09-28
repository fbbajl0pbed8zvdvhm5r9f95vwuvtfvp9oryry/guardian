package net.minecraft.crafting.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class ShulkerBoxRecipes {
    void register(CraftingManager craftingManager) {
        craftingManager.registerShaped(
            ShulkerBoxBlock.getItemForColor(ShulkerEntity.DEFAULT_SHELL_COLOR), " - ", " # ", " - ", '-', Items.SHULKER_SHELL, '#', Blocks.CHEST
        );
        craftingManager.register(new ShulkerBoxRecipes.Coloring());
    }

    static class Coloring implements Recipe {
        private Coloring() {
        }

        @Override
        public boolean matches(CraftingInventory craftingInventory, World world) {
            int i = 0;
            int j = 0;

            for (int k = 0; k < craftingInventory.getSize(); k++) {
                ItemStack itemStack = craftingInventory.getItem(k);
                if (!itemStack.isEmpty()) {
                    if (itemStack.getItem() == Item.byBlock(Blocks.SHULKER_BOX)) {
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
                    if (itemStack3.getItem() == Item.byBlock(Blocks.SHULKER_BOX)) {
                        itemStack = itemStack3;
                    } else if (itemStack3.getItem() == Items.DYE) {
                        itemStack2 = itemStack3;
                    }
                }
            }

            ItemStack itemStack4 = itemStack.copy();
            int j = DyeColor.byMetadata(itemStack2.getMetadata()).getId();
            itemStack4.setSize(1);
            if (!itemStack4.hasNbt()) {
                itemStack4.setNbt(new NbtCompound());
            }

            itemStack4.getNbt().putByte("Color", (byte)j);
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
    }
}

