package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CombatItemRecipeDispatcher {
    private String[][] pattern = new String[][]{{"X", "X", "#"}};
    private Object[][] items = new Object[][]{
        {Block.PLANKS, Block.STONE_BRICKS, Item.IRON_INGOT, Item.DIAMOND, Item.GOLD_INGOT},
        {Item.WOOD_SWORD, Item.STONE_SWORD, Item.IRON_SWORD, Item.DIAMOND_SWORD, Item.GOLD_SWORD}
    };

    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < this.items[0].length; var2++) {
            Object var3 = this.items[0][var2];

            for (int var4 = 0; var4 < this.items.length - 1; var4++) {
                Item var5 = (Item)this.items[var4 + 1][var2];
                var1.registerShapedRecipe(new ItemStack(var5), this.pattern[var4], '#', Item.STICK, 'X', var3);
            }
        }

        var1.registerShapedRecipe(new ItemStack(Item.field_4349, 1), " #X", "# X", " #X", 'X', Item.STRING, '#', Item.STICK);
        var1.registerShapedRecipe(new ItemStack(Item.ARROW, 4), "X", "#", "Y", 'Y', Item.FEATHER, 'X', Item.FLINT, '#', Item.STICK);
    }
}

