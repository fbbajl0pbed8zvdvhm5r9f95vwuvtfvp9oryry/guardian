package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class TippedArrowRecipe extends Recipe {
    public TippedArrowRecipe() {
        super(new Identifier("tippedarrow"));
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        if (craftingInventory.getWidth() == 3 && craftingInventory.getHeight() == 3) {
            for (int i = 0; i < craftingInventory.getWidth(); i++) {
                for (int j = 0; j < craftingInventory.getHeight(); j++) {
                    ItemStack itemStack = craftingInventory.getItem(i, j);
                    if (itemStack.isEmpty()) {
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

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = craftingInventory.getItem(1, 1);
        if (itemStack.getItem() != Items.LINGERING_POTION) {
            return ItemStack.EMPTY;
        }

        ItemStack itemStack2 = new ItemStack(Items.TIPPED_ARROW, 8);
        PotionUtils.setPotion(itemStack2, PotionUtils.getPotion(itemStack));
        PotionUtils.setCustomPotionEffects(itemStack2, PotionUtils.getCustomPotionEffects(itemStack));
        return itemStack2;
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
        return DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);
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

