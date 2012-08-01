package net.minecraft.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class RecipeDispatcher {
    private static final RecipeDispatcher INSTANCE = new RecipeDispatcher();
    private List recipes = new ArrayList();

    public static final RecipeDispatcher getInstance() {
        return INSTANCE;
    }

    private RecipeDispatcher() {
        new HoeRecipeDispatcher().register(this);
        new CombatItemRecipeDispatcher().register(this);
        new NineGoldRecipeDispatcher().register(this);
        new FoodRecipeDispatcher().register(this);
        new BlockRecipeDispatcher().register(this);
        new ArmorRecipeDispatcher().register(this);
        new DyeRecipeDispatcher().register(this);
        this.method_3495(new ItemStack(Item.PAPER, 3), "###", '#', Item.SUGARCANE);
        this.registerShapelessRecipe(new ItemStack(Item.BOOK, 1), Item.PAPER, Item.PAPER, Item.PAPER, Item.LEATHER);
        this.registerShapelessRecipe(new ItemStack(Item.WRITABLE_BOOK, 1), Item.BOOK, new ItemStack(Item.DYES, 1, 0), Item.FEATHER);
        this.method_3495(new ItemStack(Block.WOODEN_FENCE, 2), "###", "###", '#', Item.STICK);
        this.method_3495(new ItemStack(Block.NETHER_BRICK_FENCE, 6), "###", "###", '#', Block.NETHER_BRICKS);
        this.method_3495(new ItemStack(Block.FENCE_GATE, 1), "#W#", "#W#", '#', Item.STICK, 'W', Block.PLANKS);
        this.method_3495(new ItemStack(Block.JUKEBOX, 1), "###", "#X#", "###", '#', Block.PLANKS, 'X', Item.DIAMOND);
        this.method_3495(new ItemStack(Block.NOTEBLOCK, 1), "###", "#X#", "###", '#', Block.PLANKS, 'X', Item.REDSTONE);
        this.method_3495(new ItemStack(Block.BOOKSHELF, 1), "###", "XXX", "###", '#', Block.PLANKS, 'X', Item.BOOK);
        this.method_3495(new ItemStack(Block.SNOW_BLOCK, 1), "##", "##", '#', Item.SNOWBALL);
        this.method_3495(new ItemStack(Block.CLAY, 1), "##", "##", '#', Item.CLAY);
        this.method_3495(new ItemStack(Block.BRICKS, 1), "##", "##", '#', Item.BRICK);
        this.method_3495(new ItemStack(Block.GLOWSTONE, 1), "##", "##", '#', Item.GLOWSTONE);
        this.method_3495(new ItemStack(Block.WOOL, 1), "##", "##", '#', Item.STRING);
        this.method_3495(new ItemStack(Block.TNT, 1), "X#X", "#X#", "X#X", 'X', Item.GUNPOWDER, '#', Block.SAND_BLOCK);
        this.method_3495(new ItemStack(Block.STONE_SLAB, 6, 3), "###", '#', Block.STONE_BRICKS);
        this.method_3495(new ItemStack(Block.STONE_SLAB, 6, 0), "###", '#', Block.STONE_BLOCK);
        this.method_3495(new ItemStack(Block.STONE_SLAB, 6, 1), "###", '#', Block.SANDSTONE);
        this.method_3495(new ItemStack(Block.STONE_SLAB, 6, 4), "###", '#', Block.BRICKS);
        this.method_3495(new ItemStack(Block.STONE_SLAB, 6, 5), "###", '#', Block.STONE_BRICK);
        this.method_3495(new ItemStack(Block.WOODEN_SLAB, 6, 0), "###", '#', new ItemStack(Block.PLANKS, 1, 0));
        this.method_3495(new ItemStack(Block.WOODEN_SLAB, 6, 2), "###", '#', new ItemStack(Block.PLANKS, 1, 2));
        this.method_3495(new ItemStack(Block.WOODEN_SLAB, 6, 1), "###", '#', new ItemStack(Block.PLANKS, 1, 1));
        this.method_3495(new ItemStack(Block.WOODEN_SLAB, 6, 3), "###", '#', new ItemStack(Block.PLANKS, 1, 3));
        this.method_3495(new ItemStack(Block.LADDER_BLOCK, 3), "# #", "###", "# #", '#', Item.STICK);
        this.method_3495(new ItemStack(Item.WOODEN_DOOR, 1), "##", "##", "##", '#', Block.PLANKS);
        this.method_3495(new ItemStack(Block.TRAPDOOR, 2), "###", "###", '#', Block.PLANKS);
        this.method_3495(new ItemStack(Item.IRON_DOOR, 1), "##", "##", "##", '#', Item.IRON_INGOT);
        this.method_3495(new ItemStack(Item.SIGN, 3), "###", "###", " X ", '#', Block.PLANKS, 'X', Item.STICK);
        this.method_3495(new ItemStack(Item.CAKE, 1), "AAA", "BEB", "CCC", 'A', Item.MILK_BUCKET, 'B', Item.SUGAR, 'C', Item.WHEAT, 'E', Item.EGG);
        this.method_3495(new ItemStack(Item.SUGAR, 1), "#", '#', Item.SUGARCANE);
        this.method_3495(new ItemStack(Block.PLANKS, 4, 0), "#", '#', new ItemStack(Block.LOG, 1, 0));
        this.method_3495(new ItemStack(Block.PLANKS, 4, 1), "#", '#', new ItemStack(Block.LOG, 1, 1));
        this.method_3495(new ItemStack(Block.PLANKS, 4, 2), "#", '#', new ItemStack(Block.LOG, 1, 2));
        this.method_3495(new ItemStack(Block.PLANKS, 4, 3), "#", '#', new ItemStack(Block.LOG, 1, 3));
        this.method_3495(new ItemStack(Item.STICK, 4), "#", "#", '#', Block.PLANKS);
        this.method_3495(new ItemStack(Block.TORCH, 4), "X", "#", 'X', Item.COAL, '#', Item.STICK);
        this.method_3495(new ItemStack(Block.TORCH, 4), "X", "#", 'X', new ItemStack(Item.COAL, 1, 1), '#', Item.STICK);
        this.method_3495(new ItemStack(Item.BOWL, 4), "# #", " # ", '#', Block.PLANKS);
        this.method_3495(new ItemStack(Item.GLASS_BOTTLE, 3), "# #", " # ", '#', Block.GLASS_BLOCK);
        this.method_3495(new ItemStack(Block.RAIL_BLOCK, 16), "X X", "X#X", "X X", 'X', Item.IRON_INGOT, '#', Item.STICK);
        this.method_3495(new ItemStack(Block.POWERED_RAIL, 6), "X X", "X#X", "XRX", 'X', Item.GOLD_INGOT, 'R', Item.REDSTONE, '#', Item.STICK);
        this.method_3495(new ItemStack(Block.DETECTOR_RAIL, 6), "X X", "X#X", "XRX", 'X', Item.IRON_INGOT, 'R', Item.REDSTONE, '#', Block.STONE_PRESSURE_PLATE);
        this.method_3495(new ItemStack(Item.MINECART, 1), "# #", "###", '#', Item.IRON_INGOT);
        this.method_3495(new ItemStack(Item.CAULDRON, 1), "# #", "# #", "###", '#', Item.IRON_INGOT);
        this.method_3495(new ItemStack(Item.BREWING_STAND, 1), " B ", "###", '#', Block.STONE_BRICKS, 'B', Item.BLAZE_ROD);
        this.method_3495(new ItemStack(Block.JACK_O_LANTERN, 1), "A", "B", 'A', Block.PUMPKIN, 'B', Block.TORCH);
        this.method_3495(new ItemStack(Item.MINECART_CHEST, 1), "A", "B", 'A', Block.field_407, 'B', Item.MINECART);
        this.method_3495(new ItemStack(Item.MINECART_FURNACE, 1), "A", "B", 'A', Block.FURNACE, 'B', Item.MINECART);
        this.method_3495(new ItemStack(Item.BOAT, 1), "# #", "###", '#', Block.PLANKS);
        this.method_3495(new ItemStack(Item.BUCKET, 1), "# #", " # ", '#', Item.IRON_INGOT);
        this.method_3495(new ItemStack(Item.FLINT_AND_STEEL, 1), "A ", " B", 'A', Item.IRON_INGOT, 'B', Item.FLINT);
        this.method_3495(new ItemStack(Item.BREAD, 1), "###", '#', Item.WHEAT);
        this.method_3495(new ItemStack(Block.WOODEN_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 0));
        this.method_3495(new ItemStack(Block.BIRCH_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 2));
        this.method_3495(new ItemStack(Block.SPRUCE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 1));
        this.method_3495(new ItemStack(Block.JUNGLE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 3));
        this.method_3495(new ItemStack(Item.field_4253, 1), "  #", " #X", "# X", '#', Item.STICK, 'X', Item.STRING);
        this.method_3495(new ItemStack(Block.STONE_STAIRS, 4), "#  ", "## ", "###", '#', Block.STONE_BRICKS);
        this.method_3495(new ItemStack(Block.BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.BRICKS);
        this.method_3495(new ItemStack(Block.STONE_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.STONE_BRICK);
        this.method_3495(new ItemStack(Block.NETHER_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.NETHER_BRICKS);
        this.method_3495(new ItemStack(Block.SANDSTONE_STAIRS, 4), "#  ", "## ", "###", '#', Block.SANDSTONE);
        this.method_3495(new ItemStack(Item.PAINTING, 1), "###", "#X#", "###", '#', Item.STICK, 'X', Block.WOOL);
        this.method_3495(new ItemStack(Item.GOLDEN_APPLE, 1, 0), "###", "#X#", "###", '#', Item.GOLD_NUGGET, 'X', Item.APPLE);
        this.method_3495(new ItemStack(Item.GOLDEN_APPLE, 1, 1), "###", "#X#", "###", '#', Block.GOLD_BLOCK, 'X', Item.APPLE);
        this.method_3495(new ItemStack(Block.LEVER, 1), "X", "#", '#', Block.STONE_BRICKS, 'X', Item.STICK);
        this.method_3495(new ItemStack(Block.TRIPWIRE_HOOK, 2), "I", "S", "#", '#', Block.PLANKS, 'S', Item.STICK, 'I', Item.IRON_INGOT);
        this.method_3495(new ItemStack(Block.LIT_REDSTONE_TORCH, 1), "X", "#", '#', Item.STICK, 'X', Item.REDSTONE);
        this.method_3495(new ItemStack(Item.REDSTONE_LAMP, 1), "#X#", "III", '#', Block.LIT_REDSTONE_TORCH, 'X', Item.REDSTONE, 'I', Block.STONE_BLOCK);
        this.method_3495(new ItemStack(Item.CLOCK, 1), " # ", "#X#", " # ", '#', Item.GOLD_INGOT, 'X', Item.REDSTONE);
        this.method_3495(new ItemStack(Item.COMPASS, 1), " # ", "#X#", " # ", '#', Item.IRON_INGOT, 'X', Item.REDSTONE);
        this.method_3495(new ItemStack(Item.MAP, 1), "###", "#X#", "###", '#', Item.PAPER, 'X', Item.COMPASS);
        this.method_3495(new ItemStack(Block.STONE_BUTTON, 1), "#", "#", '#', Block.STONE_BLOCK);
        this.method_3495(new ItemStack(Block.STONE_PRESSURE_PLATE, 1), "##", '#', Block.STONE_BLOCK);
        this.method_3495(new ItemStack(Block.WOODEN_PRESSURE_PLATE, 1), "##", '#', Block.PLANKS);
        this.method_3495(new ItemStack(Block.DISPENSER, 1), "###", "#X#", "#R#", '#', Block.STONE_BRICKS, 'X', Item.field_4349, 'R', Item.REDSTONE);
        this.method_3495(
            new ItemStack(Block.field_359, 1), "TTT", "#X#", "#R#", '#', Block.STONE_BRICKS, 'X', Item.IRON_INGOT, 'R', Item.REDSTONE, 'T', Block.PLANKS
        );
        this.method_3495(new ItemStack(Block.field_355, 1), "S", "P", 'S', Item.SLIMEBALL, 'P', Block.field_359);
        this.method_3495(new ItemStack(Item.BED, 1), "###", "XXX", '#', Block.WOOL, 'X', Block.PLANKS);
        this.method_3495(new ItemStack(Block.ENCHANTING_TABLE, 1), " B ", "D#D", "###", '#', Block.OBSIDIAN, 'B', Item.BOOK, 'D', Item.DIAMOND);
        this.registerShapelessRecipe(new ItemStack(Item.EYE_OF_ENDER, 1), Item.ENDER_PEARL, Item.BLAZE_POWDER);
        this.registerShapelessRecipe(new ItemStack(Item.FIREBALL, 3), Item.GUNPOWDER, Item.BLAZE_POWDER, Item.COAL);
        this.registerShapelessRecipe(new ItemStack(Item.FIREBALL, 3), Item.GUNPOWDER, Item.BLAZE_POWDER, new ItemStack(Item.COAL, 1, 1));
        Collections.sort(this.recipes, new class_1113(this));
        System.out.println(this.recipes.size() + " recipes");
    }

    void method_3495(ItemStack var1, Object... var2) {
        String var3 = "";
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;
        if (var2[var4] instanceof String[]) {
            String[] var13 = (String[])var2[var4++];

            for (String var11 : var13) {
                String var12 = var11;
                var6++;
                var5 = var12.length();
                var3 = var3 + var12;
            }
        } else {
            while (var2[var4] instanceof String) {
                String var7 = (String)var2[var4++];
                var6++;
                var5 = var7.length();
                var3 = var3 + var7;
            }
        }

        HashMap var14 = new HashMap();

        while (var4 < var2.length) {
            Character var15 = (Character)var2[var4];
            ItemStack var17 = null;
            if (var2[var4 + 1] instanceof Item) {
                var17 = new ItemStack((Item)var2[var4 + 1]);
            } else if (var2[var4 + 1] instanceof Block) {
                var17 = new ItemStack((Block)var2[var4 + 1], 1, -1);
            } else if (var2[var4 + 1] instanceof ItemStack) {
                var17 = (ItemStack)var2[var4 + 1];
            }

            var14.put(var15, var17);
            var4 += 2;
        }

        ItemStack[] var16 = new ItemStack[var5 * var6];

        for (int var18 = 0; var18 < var5 * var6; var18++) {
            char var19 = var3.charAt(var18);
            if (var14.containsKey(var19)) {
                var16[var18] = ((ItemStack)var14.get(var19)).copy();
            } else {
                var16[var18] = null;
            }
        }

        this.recipes.add(new ShapedRecipeType(var5, var6, var16, var1));
    }

    void registerShapelessRecipe(ItemStack var1, Object... var2) {
        ArrayList var3 = new ArrayList();

        for (Object var7 : var2) {
            if (var7 instanceof ItemStack) {
                var3.add(((ItemStack)var7).copy());
            } else if (var7 instanceof Item) {
                var3.add(new ItemStack((Item)var7));
            } else {
                if (!(var7 instanceof Block)) {
                    throw new RuntimeException("Invalid shapeless recipy!");
                }

                var3.add(new ItemStack((Block)var7));
            }
        }

        this.recipes.add(new ShapelessRecipeType(var1, var3));
    }

    public ItemStack method_3494(CraftingInventory var1) {
        int var2 = 0;
        ItemStack var3 = null;
        ItemStack var4 = null;

        for (int var5 = 0; var5 < var1.getInvSize(); var5++) {
            ItemStack var6 = var1.getInvStack(var5);
            if (var6 != null) {
                if (var2 == 0) {
                    var3 = var6;
                }

                if (var2 == 1) {
                    var4 = var6;
                }

                var2++;
            }
        }

        if (var2 == 2 && var3.id == var4.id && var3.count == 1 && var4.count == 1 && Item.ITEMS[var3.id].isDamageable()) {
            Item var11 = Item.ITEMS[var3.id];
            int var13 = var11.getMaxDamage() - var3.getDamage();
            int var7 = var11.getMaxDamage() - var4.getDamage();
            int var8 = var13 + var7 + var11.getMaxDamage() * 10 / 100;
            int var9 = var11.getMaxDamage() - var8;
            if (var9 < 0) {
                var9 = 0;
            }

            return new ItemStack(var3.id, 1, var9);
        } else {
            for (RecipeType var12 : this.recipes) {
                if (var12.method_3500(var1)) {
                    return var12.getResult(var1);
                }
            }

            return null;
        }
    }

    public List getAllRecipes() {
        return this.recipes;
    }
}

