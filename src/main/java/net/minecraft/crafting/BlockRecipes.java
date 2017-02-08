package net.minecraft.crafting;

import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.QuartzBlock;
import net.minecraft.block.RedSandstoneBlock;
import net.minecraft.block.RedSandstoneSlab;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandstoneBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.StonebrickBlock;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class BlockRecipes {
    public void register(CraftingManager craftingManager) {
        craftingManager.registerShaped(new ItemStack(Blocks.CHEST), "###", "# #", "###", '#', Blocks.PLANKS);
        craftingManager.registerShapeless(new ItemStack(Blocks.TRAPPED_CHEST), Blocks.CHEST, Blocks.TRIPWIRE_HOOK);
        craftingManager.registerShaped(new ItemStack(Blocks.ENDER_CHEST), "###", "#E#", "###", '#', Blocks.OBSIDIAN, 'E', Items.ENDER_EYE);
        craftingManager.registerShaped(new ItemStack(Blocks.FURNACE), "###", "# #", "###", '#', Blocks.COBBLESTONE);
        craftingManager.registerShaped(new ItemStack(Blocks.CRAFTING_TABLE), "##", "##", '#', Blocks.PLANKS);
        craftingManager.registerShaped(new ItemStack(Blocks.SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, SandBlock.Variant.SAND.getId()));
        craftingManager.registerShaped(new ItemStack(Blocks.RED_SANDSTONE), "##", "##", '#', new ItemStack(Blocks.SAND, 1, SandBlock.Variant.RED_SAND.getId()));
        craftingManager.registerShaped(
            new ItemStack(Blocks.SANDSTONE, 4, SandstoneBlock.Type.SMOOTH.getId()),
            "##",
            "##",
            '#',
            new ItemStack(Blocks.SANDSTONE, 1, SandstoneBlock.Type.DEFAULT.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.RED_SANDSTONE, 4, RedSandstoneBlock.Type.SMOOTH.getId()),
            "##",
            "##",
            '#',
            new ItemStack(Blocks.RED_SANDSTONE, 1, RedSandstoneBlock.Type.DEFAULT.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.SANDSTONE, 1, SandstoneBlock.Type.CHISELED.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, StoneSlabBlock.Variant.SAND.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.RED_SANDSTONE, 1, RedSandstoneBlock.Type.CHISELED.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.RED_SANDSTONE_SLAB, 1, RedSandstoneSlab.Variant.RED_SANDSTONE.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.QUARTZ_BLOCK, 1, QuartzBlock.Variant.CHISELED.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, StoneSlabBlock.Variant.QUARTZ.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.QUARTZ_BLOCK, 2, QuartzBlock.Variant.LINES_Y.getId()),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.QUARTZ_BLOCK, 1, QuartzBlock.Variant.DEFAULT.getId())
        );
        craftingManager.registerShaped(new ItemStack(Blocks.STONE_BRICKS, 4), "##", "##", '#', new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.STONE.getId()));
        craftingManager.registerShaped(
            new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.CHISELED_ID),
            "#",
            "#",
            '#',
            new ItemStack(Blocks.STONE_SLAB, 1, StoneSlabBlock.Variant.SMOOTHBRICK.getId())
        );
        craftingManager.registerShapeless(new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.MOSSY_ID), Blocks.STONE_BRICKS, Blocks.VINE);
        craftingManager.registerShapeless(new ItemStack(Blocks.MOSSY_COBBLESTONE, 1), Blocks.COBBLESTONE, Blocks.VINE);
        craftingManager.registerShaped(new ItemStack(Blocks.IRON_BARS, 16), "###", "###", '#', Items.IRON_INGOT);
        craftingManager.registerShaped(new ItemStack(Blocks.GLASS_PANE, 16), "###", "###", '#', Blocks.GLASS);
        craftingManager.registerShaped(new ItemStack(Blocks.REDSTONE_LAMP, 1), " R ", "RGR", " R ", 'R', Items.REDSTONE, 'G', Blocks.GLOWSTONE);
        craftingManager.registerShaped(new ItemStack(Blocks.BEACON, 1), "GGG", "GSG", "OOO", 'G', Blocks.GLASS, 'S', Items.NETHER_STAR, 'O', Blocks.OBSIDIAN);
        craftingManager.registerShaped(new ItemStack(Blocks.NETHER_BRICKS, 1), "NN", "NN", 'N', Items.NETHERBRICK);
        craftingManager.registerShaped(new ItemStack(Blocks.RED_NETHER_BRICK, 1), "NW", "WN", 'N', Items.NETHERBRICK, 'W', Items.NETHER_WART);
        craftingManager.registerShaped(
            new ItemStack(Blocks.STONE, 2, StoneBlock.Variant.DIORITE.getId()), "CQ", "QC", 'C', Blocks.COBBLESTONE, 'Q', Items.QUARTZ
        );
        craftingManager.registerShapeless(
            new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.GRANITE.getId()),
            new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.DIORITE.getId()),
            Items.QUARTZ
        );
        craftingManager.registerShapeless(
            new ItemStack(Blocks.STONE, 2, StoneBlock.Variant.ANDESITE.getId()),
            new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.DIORITE.getId()),
            Blocks.COBBLESTONE
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.DIRT, 4, DirtBlock.Variant.COARSE_DIRT.getId()),
            "DG",
            "GD",
            'D',
            new ItemStack(Blocks.DIRT, 1, DirtBlock.Variant.DIRT.getId()),
            'G',
            Blocks.GRAVEL
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.STONE, 4, StoneBlock.Variant.DIORITE_SMOOTH.getId()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.DIORITE.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.STONE, 4, StoneBlock.Variant.GRANITE_SMOOTH.getId()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.GRANITE.getId())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.STONE, 4, StoneBlock.Variant.ANDESITE_SMOOTH.getId()),
            "SS",
            "SS",
            'S',
            new ItemStack(Blocks.STONE, 1, StoneBlock.Variant.ANDESITE.getId())
        );
        craftingManager.registerShaped(new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.ROUGH_VARIANT), "SS", "SS", 'S', Items.PRISMARINE_SHARD);
        craftingManager.registerShaped(new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.BRICKS_VARIANT), "SSS", "SSS", "SSS", 'S', Items.PRISMARINE_SHARD);
        craftingManager.registerShaped(
            new ItemStack(Blocks.PRISMARINE, 1, PrismarineBlock.DARK_VARIANT),
            "SSS",
            "SIS",
            "SSS",
            'S',
            Items.PRISMARINE_SHARD,
            'I',
            new ItemStack(Items.DYE, 1, DyeColor.BLACK.getMetadata())
        );
        craftingManager.registerShaped(
            new ItemStack(Blocks.SEA_LANTERN, 1, 0), "SCS", "CCC", "SCS", 'S', Items.PRISMARINE_SHARD, 'C', Items.PRISMARINE_CRYSTALS
        );
        craftingManager.registerShaped(new ItemStack(Blocks.PURPUR_BLOCK, 4, 0), "FF", "FF", 'F', Items.CHORUS_FRUIT_POPPED);
        craftingManager.registerShaped(new ItemStack(Blocks.PURPUR_STAIRS, 4, 0), "#  ", "## ", "###", '#', Blocks.PURPUR_BLOCK);
        craftingManager.registerShaped(new ItemStack(Blocks.PURPUR_PILLAR, 1, 0), "#", "#", '#', Blocks.PURPUR_SLAB);
        craftingManager.registerShaped(new ItemStack(Blocks.END_BRICKS, 4, 0), "##", "##", '#', Blocks.END_STONE);
        craftingManager.registerShaped(new ItemStack(Blocks.MAGMA, 1, 0), "##", "##", '#', Items.MAGMA_CREAM);
        craftingManager.registerShaped(new ItemStack(Blocks.NETHER_WART_BLOCK, 1, 0), "###", "###", "###", '#', Items.NETHER_WART);

        for (DyeColor dyeColor : DyeColor.values()) {
            ItemStack itemStack = new ItemStack(Items.DYE, 1, dyeColor.getMetadata());
            craftingManager.registerShapeless(
                new ItemStack(Blocks.CONCRETE_POWDER, 8, dyeColor.getId()),
                itemStack,
                Blocks.SAND,
                Blocks.SAND,
                Blocks.SAND,
                Blocks.SAND,
                Blocks.GRAVEL,
                Blocks.GRAVEL,
                Blocks.GRAVEL,
                Blocks.GRAVEL
            );
        }
    }
}

