package net.minecraft.recipe;

import net.minecraft.class_2180;
import net.minecraft.class_2201;
import net.minecraft.class_2205;
import net.minecraft.class_2208;
import net.minecraft.class_2210;
import net.minecraft.class_2211;
import net.minecraft.class_2217;
import net.minecraft.class_2219;
import net.minecraft.block.Blocks;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.StoneBrickBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;

public class BlockRecipeDispatcher {
    public void register(RecipeDispatcher var1) {
        var1.registerShapedRecipe(new ItemStack(Blocks.CHEST), "###", "# #", "###", '#', Blocks.PLANKS);
        var1.registerShapedRecipe(new ItemStack(Blocks.TRAPPED_CHEST), "#-", '#', Blocks.CHEST, '-', Blocks.TRIPWIRE_HOOK);
        var1.registerShapedRecipe(new ItemStack(Blocks.ENDERCHEST), "###", "#E#", "###", '#', Blocks.OBSIDIAN, 'E', Items.EYE_OF_ENDER);
        var1.registerShapedRecipe(new ItemStack(Blocks.FURNACE), "###", "# #", "###", '#', Blocks.COBBLESTONE);
        var1.registerShapedRecipe(new ItemStack(Blocks.CRAFTING_TABLE), "##", "##", '#', Blocks.PLANKS);
        var1.registerShapedRecipe(new ItemStack(Blocks.SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, class_2210.SAND.method_8888()));
        var1.registerShapedRecipe(new ItemStack(Blocks.RED_SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, class_2210.RED_SAND.method_8888()));
        var1.registerShapedRecipe(
            new ItemStack(Blocks.SANDSTONE, 4, class_2211.SMOOTH.method_8892()),
            "##",
            "##",
            '#',
            new ItemStack(Blocks.SANDSTONE, 1, class_2211.DEFAULT.method_8892())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.RED_SANDSTONE, 4, class_2208.SMOOTH.method_8869()),
            "##",
            "##",
            '#',
            new ItemStack(Blocks.RED_SANDSTONE, 1, class_2208.DEFAULT.method_8869())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.SANDSTONE, 1, class_2211.CHISELED.method_8892()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, class_2219.SAND.method_8926())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.RED_SANDSTONE, 1, class_2208.CHISELED.method_8869()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB2, 1, class_2201.RED_SANDSTONE.method_8835())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.QUARTZ_BLOCK, 1, class_2205.CHISELED.method_8867()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, class_2219.QUARTZ.method_8926())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.QUARTZ_BLOCK, 2, class_2205.LINES_Y.method_8867()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.QUARTZ_BLOCK, 1, class_2205.DEFAULT.method_8867())
        );
        var1.registerShapedRecipe(new ItemStack(Blocks.STONE_BRICKS, 4), "##", "##", '#', new ItemStack(Blocks.STONE, 1, class_2217.STONE.method_8919()));
        var1.registerShapedRecipe(
            new ItemStack(Blocks.STONE_BRICKS, 1, StoneBrickBlock.CHISELED_ID),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, class_2219.SMOOTHBRICK.method_8926())
        );
        var1.registerShapelessRecipe(new ItemStack(Blocks.STONE_BRICKS, 1, StoneBrickBlock.MOSSY_ID), Blocks.STONE_BRICKS, Blocks.VINE);
        var1.registerShapelessRecipe(new ItemStack(Blocks.MOSSY_COBBLESTONE, 1), Blocks.COBBLESTONE, Blocks.VINE);
        var1.registerShapedRecipe(new ItemStack(Blocks.IRON_BARS, 16), "###", "###", '#', Items.IRON_INGOT);
        var1.registerShapedRecipe(new ItemStack(Blocks.GLASS_PANE, 16), "###", "###", '#', Blocks.GLASS);
        var1.registerShapedRecipe(new ItemStack(Blocks.REDSTONE_LAMP, 1), " R ", "RGR", " R ", 'R', Items.REDSTONE, 'G', Blocks.GLOWSTONE);
        var1.registerShapedRecipe(new ItemStack(Blocks.BEACON, 1), "GGG", "GSG", "OOO", 'G', Blocks.GLASS, 'S', Items.NETHER_STAR, 'O', Blocks.OBSIDIAN);
        var1.registerShapedRecipe(new ItemStack(Blocks.NETHER_BRICKS, 1), "NN", "NN", 'N', Items.NETHERBRICK);
        var1.registerShapedRecipe(new ItemStack(Blocks.STONE, 2, class_2217.DIORITE.method_8919()), "CQ", "QC", 'C', Blocks.COBBLESTONE, 'Q', Items.QUARTZ);
        var1.registerShapelessRecipe(
            new ItemStack(Blocks.STONE, 1, class_2217.GRANITE.method_8919()), new ItemStack(Blocks.STONE, 1, class_2217.DIORITE.method_8919()), Items.QUARTZ
        );
        var1.registerShapelessRecipe(
            new ItemStack(Blocks.STONE, 2, class_2217.ANDESITE.method_8919()),
            new ItemStack(Blocks.STONE, 1, class_2217.DIORITE.method_8919()),
            Blocks.COBBLESTONE
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.DIRT, 4, class_2180.COARSE_DIRT.method_8736()),
            "DG",
            "GD",
            'D',
            new ItemStack(Blocks.DIRT, 1, class_2180.DIRT.method_8736()),
            'G',
            Blocks.GRAVEL
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.STONE, 4, class_2217.DIORITE_SMOOTH.method_8919()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, class_2217.DIORITE.method_8919())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.STONE, 4, class_2217.GRANITE_SMOOTH.method_8919()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, class_2217.GRANITE.method_8919())
        );
        var1.registerShapedRecipe(
            new ItemStack(Blocks.STONE, 4, class_2217.ANDESITE_SMOOTH.method_8919()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, class_2217.ANDESITE.method_8919())
        );
        var1.registerShapedRecipe(new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.ROUGH_ID), "SS", "SS", 'S', Items.PRISMARINE_SHARD);
        var1.registerShapedRecipe(new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.BRICKS_ID), "SSS", "SSS", "SSS", 'S', Items.PRISMARINE_SHARD);
        var1.registerShapedRecipe(
            new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.DARK_ID),
            "SSS",
            "SIS",
            "SSS",
            'S',
            Items.PRISMARINE_SHARD,
            'I',
            new ItemStack(Items.DYE, 1, DyeColor.BLACK.getSwappedId())
        );
        var1.registerShapedRecipe(new ItemStack(Blocks.SEA_LANTERN, 1, 0), "SCS", "CCC", "SCS", 'S', Items.PRISMARINE_SHARD, 'C', Items.PRISMARINE_CRYSTALS);
    }
}

