package net.minecraft.crafting;

import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.QuartzBlock__Variant;
import net.minecraft.block.RedSandstoneBlock__Type;
import net.minecraft.block.RedSandstoneSlab__Variant;
import net.minecraft.block.SandBlock__Variant;
import net.minecraft.block.SandstoneBlock__Type;
import net.minecraft.block.StoneBlock__Variant;
import net.minecraft.block.StoneSlabBlock__Variant;
import net.minecraft.block.StonebrickBlock;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class BlockRecipes {
    public void register(CraftingManager var1) {
        var1.registerShaped(new ItemStack(Blocks.CHEST), "###", "# #", "###", '#', Blocks.PLANKS);
        var1.registerShaped(new ItemStack(Blocks.TRAPPED_CHEST), "#-", '#', Blocks.CHEST, '-', Blocks.TRIPWIRE_HOOK);
        var1.registerShaped(new ItemStack(Blocks.ENDER_CHEST), "###", "#E#", "###", '#', Blocks.OBSIDIAN, 'E', Items.ENDER_EYE);
        var1.registerShaped(new ItemStack(Blocks.FURNACE), "###", "# #", "###", '#', Blocks.COBBLESTONE);
        var1.registerShaped(new ItemStack(Blocks.CRAFTING_TABLE), "##", "##", '#', Blocks.PLANKS);
        var1.registerShaped(new ItemStack(Blocks.SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, SandBlock__Variant.SAND.getId()));
        var1.registerShaped(new ItemStack(Blocks.RED_SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, SandBlock__Variant.RED_SAND.getId()));
        var1.registerShaped(
            new ItemStack(Blocks.SANDSTONE, 4, SandstoneBlock__Type.SMOOTH.getId()),
            "##",
            "##",
            '#',
            new ItemStack(Blocks.SANDSTONE, 1, SandstoneBlock__Type.DEFAULT.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.RED_SANDSTONE, 4, RedSandstoneBlock__Type.SMOOTH.getId()),
            "##",
            "##",
            '#',
            new ItemStack(Blocks.RED_SANDSTONE, 1, RedSandstoneBlock__Type.DEFAULT.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.SANDSTONE, 1, SandstoneBlock__Type.CHISELED.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, StoneSlabBlock__Variant.SAND.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.RED_SANDSTONE, 1, RedSandstoneBlock__Type.CHISELED.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.RED_SANDSTONE_SLAB, 1, RedSandstoneSlab__Variant.RED_SANDSTONE.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.QUARTZ_BLOCK, 1, QuartzBlock__Variant.CHISELED.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, StoneSlabBlock__Variant.QUARTZ.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.QUARTZ_BLOCK, 2, QuartzBlock__Variant.LINES_Y.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.QUARTZ_BLOCK, 1, QuartzBlock__Variant.DEFAULT.getId())
        );
        var1.registerShaped(new ItemStack(Blocks.STONE_BRICKS, 4), "##", "##", '#', new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.STONE.getId()));
        var1.registerShaped(
            new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.CHISELED_ID),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, StoneSlabBlock__Variant.SMOOTHBRICK.getId())
        );
        var1.registerShapeless(new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.MOSSY_ID), Blocks.STONE_BRICKS, Blocks.VINE);
        var1.registerShapeless(new ItemStack(Blocks.MOSSY_COBBLESTONE, 1), Blocks.COBBLESTONE, Blocks.VINE);
        var1.registerShaped(new ItemStack(Blocks.IRON_BARS, 16), "###", "###", '#', Items.IRON_INGOT);
        var1.registerShaped(new ItemStack(Blocks.GLASS_PANE, 16), "###", "###", '#', Blocks.GLASS);
        var1.registerShaped(new ItemStack(Blocks.REDSTONE_LAMP, 1), " R ", "RGR", " R ", 'R', Items.REDSTONE, 'G', Blocks.GLOWSTONE);
        var1.registerShaped(new ItemStack(Blocks.BEACON, 1), "GGG", "GSG", "OOO", 'G', Blocks.GLASS, 'S', Items.NETHER_STAR, 'O', Blocks.OBSIDIAN);
        var1.registerShaped(new ItemStack(Blocks.NETHER_BRICKS, 1), "NN", "NN", 'N', Items.NETHERBRICK);
        var1.registerShaped(new ItemStack(Blocks.STONE, 2, StoneBlock__Variant.DIORITE.getId()), "CQ", "QC", 'C', Blocks.COBBLESTONE, 'Q', Items.QUARTZ);
        var1.registerShapeless(
            new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.GRANITE.getId()),
            new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.DIORITE.getId()),
            Items.QUARTZ
        );
        var1.registerShapeless(
            new ItemStack(Blocks.STONE, 2, StoneBlock__Variant.ANDESITE.getId()),
            new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.DIORITE.getId()),
            Blocks.COBBLESTONE
        );
        var1.registerShaped(
            new ItemStack(Blocks.DIRT, 4, DirtBlock__Variant.COARSE_DIRT.getId()),
            "DG",
            "GD",
            'D',
            new ItemStack(Blocks.DIRT, 1, DirtBlock__Variant.DIRT.getId()),
            'G',
            Blocks.GRAVEL
        );
        var1.registerShaped(
            new ItemStack(Blocks.STONE, 4, StoneBlock__Variant.DIORITE_SMOOTH.getId()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.DIORITE.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.STONE, 4, StoneBlock__Variant.GRANITE_SMOOTH.getId()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.GRANITE.getId())
        );
        var1.registerShaped(
            new ItemStack(Blocks.STONE, 4, StoneBlock__Variant.ANDESITE_SMOOTH.getId()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, StoneBlock__Variant.ANDESITE.getId())
        );
        var1.registerShaped(new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.ROUGH_VARIANT), "SS", "SS", 'S', Items.PRISMARINE_SHARD);
        var1.registerShaped(new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.BRICKS_VARIANT), "SSS", "SSS", "SSS", 'S', Items.PRISMARINE_SHARD);
        var1.registerShaped(
            new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.DARK_VARIANT),
            "SSS",
            "SIS",
            "SSS",
            'S',
            Items.PRISMARINE_SHARD,
            'I',
            new ItemStack(Items.DYE, 1, DyeColor.BLACK.getMetadata())
        );
        var1.registerShaped(new ItemStack(Blocks.SEA_LANTERN, 1, 0), "SCS", "CCC", "SCS", 'S', Items.PRISMARINE_SHARD, 'C', Items.PRISMARINE_CRYSTALS);
    }
}

