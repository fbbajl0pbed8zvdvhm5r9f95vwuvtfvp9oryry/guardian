package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ShapelessRecipe implements Recipe {
    private final ItemStack result;
    private final List ingredients;

    public ShapelessRecipe(ItemStack var1, List var2) {
        this.result = var1;
        this.ingredients = var2;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory var1) {
        ItemStack[] var2 = new ItemStack[var1.getSize()];

        for (int var3 = 0; var3 < var2.length; var3++) {
            ItemStack var4 = var1.getItem(var3);
            if (var4 != null && var4.getItem().hasRecipeRemainder()) {
                var2[var3] = new ItemStack(var4.getItem().getRecipeRemainder());
            }
        }

        return var2;
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        ArrayList var3 = Lists.newArrayList(this.ingredients);

        for (int var4 = 0; var4 < var1.getHeight(); var4++) {
            for (int var5 = 0; var5 < var1.getWidth(); var5++) {
                ItemStack var6 = var1.getItem(var5, var4);
                if (var6 != null) {
                    boolean var7 = false;

                    for (ItemStack var9 : var3) {
                        if (var6.getItem() == var9.getItem() && (var9.getMetadata() == 32767 || var6.getMetadata() == var9.getMetadata())) {
                            var7 = true;
                            var3.remove(var9);
                            break;
                        }
                    }

                    if (!var7) {
                        return false;
                    }
                }
            }
        }

        return var3.isEmpty();
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        return this.result.copy();
    }

    @Override
    public int size() {
        return this.ingredients.size();
    }
}

