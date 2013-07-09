package net.minecraft.crafting;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class MineralRecipes {
    private Object[][] recipes = new Object[][]{
        {Block.GOLD_BLOCK, new ItemStack(Item.GOLD_INGOT, 9)},
        {Block.IRON_BLOCK, new ItemStack(Item.IRON_INGOT, 9)},
        {Block.DIAMOND_BLOCK, new ItemStack(Item.DIAMOND, 9)},
        {Block.EMERALD_BLOCK, new ItemStack(Item.EMERALD, 9)},
        {Block.LAPIS_BLOCK, new ItemStack(Item.DYE, 9, 4)},
        {Block.REDSTONE_BLOCK, new ItemStack(Item.REDSTONE, 9)},
        {Block.COAL_BLOCK, new ItemStack(Item.COAL, 9, 0)},
        {Block.HAY, new ItemStack(Item.WHEAT, 9)}
    };

    public void register(CraftingManager var1) {
        for (int var2 = 0; var2 < this.recipes.length; var2++) {
            Block var3 = (Block)this.recipes[var2][0];
            ItemStack var4 = (ItemStack)this.recipes[var2][1];
            var1.registerShaped(new ItemStack(var3), "###", "###", "###", '#', var4);
            var1.registerShaped(var4, "#", '#', var3);
        }

        var1.registerShaped(new ItemStack(Item.GOLD_INGOT), "###", "###", "###", '#', Item.GOLD_NUGGET);
        var1.registerShaped(new ItemStack(Item.GOLD_NUGGET, 9), "#", '#', Item.GOLD_INGOT);
    }
}

