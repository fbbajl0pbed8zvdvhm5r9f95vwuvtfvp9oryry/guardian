package net.minecraft.crafting;

import net.minecraft.block.Block;
import net.minecraft.block.ColoredBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class DyeRecipes {
    public void register(CraftingManager var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            var1.registerShapeless(
                new ItemStack(Block.WOOL, 1, ColoredBlock.getItemMetadataForBlockMetadata(var2)),
                new ItemStack(Item.DYE, 1, var2),
                new ItemStack(Item.BY_ID[Block.WOOL.id], 1, 0)
            );
            var1.registerShaped(
                new ItemStack(Block.STAINED_HARDENED_CLAY, 8, ColoredBlock.getItemMetadataForBlockMetadata(var2)),
                "###",
                "#X#",
                "###",
                '#',
                new ItemStack(Block.HARDENED_CLAY),
                'X',
                new ItemStack(Item.DYE, 1, var2)
            );
        }

        var1.registerShapeless(new ItemStack(Item.DYE, 2, 11), Block.YELLOW_FLOWER);
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 1), Block.RED_FLOWER);
        var1.registerShapeless(new ItemStack(Item.DYE, 3, 15), Item.BONE);
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 9), new ItemStack(Item.DYE, 1, 1), new ItemStack(Item.DYE, 1, 15));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 14), new ItemStack(Item.DYE, 1, 1), new ItemStack(Item.DYE, 1, 11));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 10), new ItemStack(Item.DYE, 1, 2), new ItemStack(Item.DYE, 1, 15));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 8), new ItemStack(Item.DYE, 1, 0), new ItemStack(Item.DYE, 1, 15));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 7), new ItemStack(Item.DYE, 1, 8), new ItemStack(Item.DYE, 1, 15));
        var1.registerShapeless(new ItemStack(Item.DYE, 3, 7), new ItemStack(Item.DYE, 1, 0), new ItemStack(Item.DYE, 1, 15), new ItemStack(Item.DYE, 1, 15));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 12), new ItemStack(Item.DYE, 1, 4), new ItemStack(Item.DYE, 1, 15));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 6), new ItemStack(Item.DYE, 1, 4), new ItemStack(Item.DYE, 1, 2));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 5), new ItemStack(Item.DYE, 1, 4), new ItemStack(Item.DYE, 1, 1));
        var1.registerShapeless(new ItemStack(Item.DYE, 2, 13), new ItemStack(Item.DYE, 1, 5), new ItemStack(Item.DYE, 1, 9));
        var1.registerShapeless(new ItemStack(Item.DYE, 3, 13), new ItemStack(Item.DYE, 1, 4), new ItemStack(Item.DYE, 1, 1), new ItemStack(Item.DYE, 1, 9));
        var1.registerShapeless(
            new ItemStack(Item.DYE, 4, 13),
            new ItemStack(Item.DYE, 1, 4),
            new ItemStack(Item.DYE, 1, 1),
            new ItemStack(Item.DYE, 1, 1),
            new ItemStack(Item.DYE, 1, 15)
        );

        for (int var3 = 0; var3 < 16; var3++) {
            var1.registerShaped(new ItemStack(Block.CARPET, 3, var3), "##", '#', new ItemStack(Block.WOOL, 1, var3));
        }
    }
}

