package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;

public class C_28428731 implements Recipe {
    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        ItemStack itemStack = null;
        ItemStack itemStack2 = null;

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack3 = craftingInventory.getItem(i);
            if (itemStack3 != null) {
                if (itemStack3.getItem() == Items.FILLED_MAP && itemStack == null) {
                    itemStack = itemStack3;
                } else {
                    if (itemStack3.getItem() != Items.SHEARS || itemStack2 != null) {
                        return false;
                    }

                    itemStack2 = itemStack3;
                }
            }
        }

        if (itemStack != null && itemStack2 != null) {
            SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, world);
            return savedMapData == null ? false : savedMapData.scale > 0;
        } else {
            return false;
        }
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = null;
        ItemStack itemStack2 = null;

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack3 = craftingInventory.getItem(i);
            if (itemStack3 != null) {
                if (itemStack3.getItem() == Items.FILLED_MAP && itemStack == null) {
                    itemStack = itemStack3;
                } else if (itemStack3.getItem() == Items.SHEARS && itemStack2 == null) {
                    itemStack2 = itemStack3;
                }
            }
        }

        itemStack = itemStack.copy();
        itemStack.size = 1;
        if (itemStack.getNbt() == null) {
            itemStack.setNbt(new NbtCompound());
        }

        itemStack.getNbt().putInt("map_scale_direction", -1);
        return itemStack;
    }

    @Override
    public int size() {
        return 2;
    }

    @Override
    public ItemStack getResult() {
        return null;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
        ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

        for (int i = 0; i < itemStacks.length; i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack != null) {
                if (itemStack.getItem() == Items.SHEARS) {
                    if (!itemStack.takeDamage(1, new Random())) {
                        itemStacks[i] = itemStack;
                    }
                } else if (itemStack.getItem().hasRecipeRemainder()) {
                    itemStacks[i] = new ItemStack(itemStack.getItem().getRecipeRemainder());
                }
            }
        }

        return itemStacks;
    }
}

