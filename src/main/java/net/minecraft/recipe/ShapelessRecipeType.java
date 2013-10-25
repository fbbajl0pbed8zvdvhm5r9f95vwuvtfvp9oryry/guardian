package net.minecraft.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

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
    public boolean matches(CraftingInventory var1, World var2) {
        ArrayList var3 = new ArrayList(this.stacks);

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 3; var5++) {
                ItemStack var6 = var1.getStackAt(var5, var4);
                if (var6 != null) {
                    boolean var7 = false;

                    for (ItemStack var9 : var3) {
                        if (var6.getItem() == var9.getItem() && (var9.getData() == 32767 || var6.getData() == var9.getData())) {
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
    public int getSize() {
        return this.stacks.size();
    }
}

