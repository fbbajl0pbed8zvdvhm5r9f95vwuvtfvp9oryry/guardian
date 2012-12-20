package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ArmorRecipeDispatcher {
    private String[][] pattern = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
    private Object[][] field_4429 = new Object[][]{
        {Item.LEATHER, Block.FIRE, Item.IRON_INGOT, Item.DIAMOND, Item.GOLD_INGOT},
        {Item.HELMET_CLOTH, Item.HELMET_CHAIN, Item.HELMET_IRON, Item.HELMET_DIAMOND, Item.HELMET_GOLD},
        {Item.CHESTPLATE_CLOTH, Item.CHESTPLATE_CHAIN, Item.CHESTPLATE_IRON, Item.CHESTPLATE_DIAMOND, Item.CHESTPLATE_GOLD},
        {Item.LEGGINGS_CLOTH, Item.LEGGINGS_CHAIN, Item.LEGGINGS_IRON, Item.LEGGINGS_DIAMOND, Item.LEGGINGS_GOLD},
        {Item.BOOTS_CLOTH, Item.BOOTS_CHAIN, Item.BOOTS_IRON, Item.BOOTS_DIAMOND, Item.BOOTS_GOLD}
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

