package net.minecraft.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;

public class ShapelessRecipeType implements RecipeType {
    private final ItemStack result;
    private final List stacks;

    public ShapelessRecipeType(ItemStack var1, List var2) {
        this.result = var1;
        this.stacks = var2;
    }

    @Override
    public ItemStack getOutput() {
        return this.result;
    }

    @Override
    public boolean method_3500(CraftingInventory var1) {
        ArrayList var2 = new ArrayList(this.stacks);

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 3; var4++) {
                ItemStack var5 = var1.getStackAt(var4, var3);
                if (var5 != null) {
                    boolean var6 = false;

                    for (ItemStack var8 : var2) {
                        if (var5.id == var8.id && (var8.getData() == -1 || var5.getData() == var8.getData())) {
                            var6 = true;
                            var2.remove(var8);
                            break;
                        }
                    }

                    if (!var6) {
                        return false;
                    }
                }
            }
        }

        return var2.isEmpty();
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        return this.result.copy();
    }

    @Override
    public int getSize() {
        return this.stacks.size();
    }
}

