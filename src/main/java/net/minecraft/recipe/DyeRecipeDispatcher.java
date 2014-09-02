package net.minecraft.recipe;

import net.minecraft.class_2184;
import net.minecraft.class_2185;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;

public class DyeRecipeDispatcher {
    public void register(RecipeDispatcher var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            var1.registerShapelessRecipe(
                new ItemStack(Blocks.WOOL, 1, var2), new ItemStack(Items.DYE, 1, 15 - var2), new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 0)
            );
            var1.registerShapedRecipe(
                new ItemStack(Blocks.STAINED_TERRACOTTA, 8, 15 - var2),
                "###",
                "#X#",
                "###",
                '#',
                new ItemStack(Blocks.TERRACOTTA),
                'X',
                new ItemStack(Items.DYE, 1, var2)
            );
            var1.registerShapedRecipe(
                new ItemStack(Blocks.STAINED_GLASS, 8, 15 - var2),
                "###",
                "#X#",
                "###",
                '#',
                new ItemStack(Blocks.GLASS),
                'X',
                new ItemStack(Items.DYE, 1, var2)
            );
            var1.registerShapedRecipe(new ItemStack(Blocks.STAINED_GLASS_PANE, 16, var2), "###", "###", '#', new ItemStack(Blocks.STAINED_GLASS, 1, var2));
        }

        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.YELLOW.getSwappedId()), new ItemStack(Blocks.YELLOW_FLOWER, 1, class_2185.DANDELION.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.POPPY.method_8786())
        );
        var1.registerShapelessRecipe(new ItemStack(Items.DYE, 3, DyeColor.WHITE.getSwappedId()), Items.BONE);
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.PINK.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.ORANGE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.YELLOW.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.LIME.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.GREEN.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.GRAY.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLACK.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.SILVER.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.GRAY.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 3, DyeColor.SILVER.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLACK.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.LIGHT_BLUE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.CYAN.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.GREEN.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.PURPLE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.MAGENTA.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.PURPLE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.PINK.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 3, DyeColor.MAGENTA.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.PINK.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 4, DyeColor.MAGENTA.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()),
            new ItemStack(Items.DYE, 1, DyeColor.WHITE.getSwappedId())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.LIGHT_BLUE.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.BLUE_ORCHID.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.MAGENTA.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.ALLIUM.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.SILVER.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.HOUSTONIA.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.RED.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.RED_TULIP.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.ORANGE.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.ORANGE_TULIP.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.SILVER.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.WHITE_TULIP.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.PINK.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.PINK_TULIP.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 1, DyeColor.SILVER.getSwappedId()), new ItemStack(Blocks.RED_FLOWER, 1, class_2185.OXEYE_DAISY.method_8786())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.YELLOW.getSwappedId()), new ItemStack(Blocks.DOUBLE_PLANT, 1, class_2184.SUNFLOWER.method_8755())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.MAGENTA.getSwappedId()), new ItemStack(Blocks.DOUBLE_PLANT, 1, class_2184.SYRINGA.method_8755())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.RED.getSwappedId()), new ItemStack(Blocks.DOUBLE_PLANT, 1, class_2184.ROSE.method_8755())
        );
        var1.registerShapelessRecipe(
            new ItemStack(Items.DYE, 2, DyeColor.PINK.getSwappedId()), new ItemStack(Blocks.DOUBLE_PLANT, 1, class_2184.PAEONIA.method_8755())
        );

        for (int var3 = 0; var3 < 16; var3++) {
            var1.registerShapedRecipe(new ItemStack(Blocks.CARPET, 3, var3), "##", '#', new ItemStack(Blocks.WOOL, 1, var3));
        }
    }
}

