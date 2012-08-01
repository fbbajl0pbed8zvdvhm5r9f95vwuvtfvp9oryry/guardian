package net.minecraft.recipe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class NineGoldRecipeDispatcher {
    private Object[][] recipe = new Object[][]{
        {Block.GOLD_BLOCK, new ItemStack(Item.GOLD_INGOT, 9)},
        {Block.IRON_BLOCK, new ItemStack(Item.IRON_INGOT, 9)},
        {Block.DIAMOND_BLOCK, new ItemStack(Item.DIAMOND, 9)},
        {Block.EMERALD_BLOCK, new ItemStack(Item.EMERALD, 9)},
        {Block.LAPIS_BLOCK, new ItemStack(Item.DYES, 9, 4)}
    };

    public void register(RecipeDispatcher var1) {
        for (Object[] var5 : this.recipe) {
            Block var6 = (Block)var5[0];
            ItemStack var7 = (ItemStack)var5[1];
            var1.method_3495(new ItemStack(var6), "###", "###", "###", '#', var7);
            var1.method_3495(var7, "#", '#', var6);
        }

        var1.method_3495(new ItemStack(Item.GOLD_INGOT), "###", "###", "###", '#', Item.GOLD_NUGGET);
        var1.method_3495(new ItemStack(Item.GOLD_NUGGET, 9), "#", '#', Item.GOLD_INGOT);
    }
}

