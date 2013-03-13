package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ArmorRecipeDispatcher {
    private String[][] pattern = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
    private Object[][] field_4429 = new Object[][]{
        {Item.LEATHER, Block.FIRE, Item.IRON_INGOT, Item.DIAMOND, Item.GOLD_INGOT},
        {Item.LEATHER_HELMET, Item.CHAIN_HELMET, Item.IRON_HELMET, Item.DIAMOND_HELMET, Item.GOLD_HELMET},
        {Item.LEATHER_CHESTPLATE, Item.CHAIN_CHESTPLATE, Item.IRON_CHESTPLATE, Item.DIAMOND_CHESTPLATE, Item.GOLD_CHESTPLATE},
        {Item.LEATHER_LEGGINGS, Item.CHAIN_LEGGINGS, Item.IRON_LEGGINGS, Item.DIAMOND_LEGGINGS, Item.GOLD_LEGGINGS},
        {Item.LEATHER_BOOTS, Item.CHAIN_BOOTS, Item.IRON_BOOTS, Item.DIAMOND_BOOTS, Item.GOLD_BOOTS}
    };

    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < this.field_4429[0].length; var2++) {
            Object var3 = this.field_4429[0][var2];

            for (int var4 = 0; var4 < this.field_4429.length - 1; var4++) {
                Item var5 = (Item)this.field_4429[var4 + 1][var2];
                var1.registerShapedRecipe(new ItemStack(var5), this.pattern[var4], 'X', var3);
            }
        }
    }
}

