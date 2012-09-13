package net.minecraft.crafting;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class FoodRecipes {
    public void register(CraftingManager var1) {
        var1.registerShapeless(new ItemStack(Item.MUSHROOM_STEW), Block.BROWN_MUSHROOM, Block.RED_MUSHROOM, Item.BOWL);
        var1.registerShaped(new ItemStack(Item.COOKIE, 8), "#X#", 'X', new ItemStack(Item.DYE, 1, 3), '#', Item.WHEAT);
        var1.registerShaped(new ItemStack(Block.MELON_BLOCK), "MMM", "MMM", "MMM", 'M', Item.MELON);
        var1.registerShaped(new ItemStack(Item.MELON_SEEDS), "M", 'M', Item.MELON);
        var1.registerShaped(new ItemStack(Item.PUMPKIN_SEEDS, 4), "M", 'M', Block.PUMPKIN);
        var1.registerShapeless(new ItemStack(Item.PUMPKIN_PIE), Block.PUMPKIN, Item.SUGAR, Item.EGG);
        var1.registerShapeless(new ItemStack(Item.FERMENTED_SPIDER_EYE), Item.SPIDER_EYE, Block.BROWN_MUSHROOM, Item.SUGAR);
        var1.registerShapeless(new ItemStack(Item.SPECKLED_MELON), Item.MELON, Item.GOLD_NUGGET);
        var1.registerShapeless(new ItemStack(Item.BLAZE_POWDER, 2), Item.BLAZE_ROD);
        var1.registerShapeless(new ItemStack(Item.MAGMA_CREAM), Item.BLAZE_POWDER, Item.SLIMEBALL);
    }
}

