package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class ShapelessRecipe implements Recipe {
    private final ItemStack result;
    private final List<ItemStack> ingredients;

    public ShapelessRecipe(ItemStack itemStack, List<ItemStack> list) {
        this.result = itemStack;
        this.ingredients = list;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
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

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        List<ItemStack> list = Lists.newArrayList(this.ingredients);

        for (int i = 0; i < craftingInventory.getHeight(); i++) {
            for (int j = 0; j < craftingInventory.getWidth(); j++) {
                ItemStack itemStack = craftingInventory.getItem(j, i);
                if (!itemStack.isEmpty()) {
                    boolean bl = false;

                    for (ItemStack itemStack2 : list) {
                        if (itemStack.getItem() == itemStack2.getItem()
                            && (itemStack2.getMetadata() == 32767 || itemStack.getMetadata() == itemStack2.getMetadata())) {
                            bl = true;
                            list.remove(itemStack2);
                            break;
                        }
                    }

                    if (!bl) {
                        return false;
                    }
                }
            }
        }

        return list.isEmpty();
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        return this.result.copy();
    }

    @Override
    public int size() {
        return this.ingredients.size();
    }
}

