package net.minecraft.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class CombatItemRecipeDispatcher {
    private String[][] pattern = new String[][]{{"X", "X", "#"}};
    private Object[][] items = new Object[][]{
        {Blocks.PLANKS, Blocks.COBBLESTONE, Items.IRON_INGOT, Items.DIAMOND, Items.GOLD_INGOT},
        {Items.WOODEN_SWORD, Items.STONE_SWORD, Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.GOLDEN_SWORD}
    };

    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < this.items[0].length; var2++) {
            Object var3 = this.items[0][var2];

            for (int var4 = 0; var4 < this.items.length - 1; var4++) {
                Item var5 = (Item)this.items[var4 + 1][var2];
                var1.registerShapedRecipe(new ItemStack(var5), this.pattern[var4], '#', Items.STICK, 'X', var3);
            }
        }

        var1.registerShapedRecipe(new ItemStack(Items.BOW, 1), " #X", "# X", " #X", 'X', Items.STRING, '#', Items.STICK);
        var1.registerShapedRecipe(new ItemStack(Items.ARROW, 4), "X", "#", "Y", 'Y', Items.FEATHER, 'X', Items.FLINT, '#', Items.STICK);
    }
}

