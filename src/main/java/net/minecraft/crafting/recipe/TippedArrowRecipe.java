package net.minecraft.crafting.recipe;

import javax.annotation.Nullable;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.world.World;

class TippedArrowRecipe implements Recipe {
    private static final ItemStack[] f_95962143 = new ItemStack[9];

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        if (craftingInventory.getWidth() == 3 && craftingInventory.getHeight() == 3) {
            for (int i = 0; i < craftingInventory.getWidth(); i++) {
                for (int j = 0; j < craftingInventory.getHeight(); j++) {
                    ItemStack itemStack = craftingInventory.getItem(i, j);
                    if (itemStack == null) {
                        return false;
                    }

                    Item item = itemStack.getItem();
                    if (i == 1 && j == 1) {
                        if (item != Items.LINGERING_POTION) {
                            return false;
                        }
                    } else if (item != Items.ARROW) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Nullable
    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = craftingInventory.getItem(1, 1);
        if (itemStack != null && itemStack.getItem() == Items.LINGERING_POTION) {
            ItemStack itemStack2 = new ItemStack(Items.TIPPED_ARROW, 8);
            PotionUtils.setPotion(itemStack2, PotionUtils.getPotion(itemStack));
            PotionUtils.setCustomPotionEffects(itemStack2, PotionUtils.getCustomPotionEffects(itemStack));
            return itemStack2;
        } else {
            return null;
        }
    }

    @Override
    public int size() {
        return 9;
    }

    @Nullable
    @Override
    public ItemStack getResult() {
        return null;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
        return f_95962143;
    }
}

