package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class HoeRecipeDispatcher {
    private String[][] pattern = new String[][]{{"XXX", " # ", " # "}, {"X", "#", "#"}, {"XX", "X#", " #"}, {"XX", " #", " #"}};
    private Object[][] items = new Object[][]{
        {Block.PLANKS, Block.STONE_BRICKS, Item.IRON_INGOT, Item.DIAMOND, Item.GOLD_INGOT},
        {Item.WOOD_PICKAXE, Item.STONE_PICKAXE, Item.IRON_PICKAXE, Item.DIAMOND_PICKAXE, Item.GOLD_PICKAXE},
        {Item.WOOD_SHOVEL, Item.STONE_SHOVEL, Item.IRON_SHOVEL, Item.DIAMOND_SHOVEL, Item.GOLD_SHOVEL},
        {Item.WOOD_AXE, Item.STONE_AXE, Item.IRON_AXE, Item.DIAMOND_AXE, Item.GOLD_AXE},
        {Item.WOOD_HOE, Item.STONE_HOE, Item.IRON_HOE, Item.DIAMOND_HOE, Item.GOLD_HOE}
    };

    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < this.items[0].length; var2++) {
            Object var3 = this.items[0][var2];

            for (int var4 = 0; var4 < this.items.length - 1; var4++) {
                Item var5 = (Item)this.items[var4 + 1][var2];
                var1.registerShapedRecipe(new ItemStack(var5), this.pattern[var4], '#', Item.STICK, 'X', var3);
            }
        }

        var1.registerShapedRecipe(new ItemStack(Item.SHEARS), " #", "# ", '#', Item.IRON_INGOT);
    }
}

