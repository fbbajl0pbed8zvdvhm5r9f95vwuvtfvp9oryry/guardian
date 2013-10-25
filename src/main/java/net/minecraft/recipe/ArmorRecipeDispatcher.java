package net.minecraft.recipe;

import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ArmorRecipeDispatcher {
    private String[][] pattern = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
    private Object[][] field_4429 = new Object[][]{
        {Items.LEATHER, Blocks.FIRE, Items.IRON_INGOT, Items.DIAMOND, Items.GOLD_INGOT},
        {Items.LEATHER_HELMET, Items.CHAINMAIL_HELMET, Items.IRON_HELMET, Items.DIAMOND_HELMET, Items.GOLDEN_HELMET},
        {Items.LEATHER_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.IRON_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.GOLDEN_CHESTPLATE},
        {Items.LEATHER_LEGGINGS, Items.CHAINMAIL_LEGGINGS, Items.IRON_LEGGINGS, Items.DIAMOND_LEGGINGS, Items.GOLDEN_LEGGINGS},
        {Items.LEATHER_BOOTS, Items.CHAINMAIL_BOOTS, Items.IRON_BOOTS, Items.DIAMOND_BOOTS, Items.GOLDEN_BOOTS}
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

