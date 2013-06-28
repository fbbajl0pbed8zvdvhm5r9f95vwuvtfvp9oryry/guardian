package net.minecraft.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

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
        this.recipes.add(new ArmorDyeRecipeType());
        this.recipes.add(new MapCloningRecipeType());
        this.recipes.add(new MapUpscaleRecipeType());
        this.recipes.add(new FireworkRecipeType());
        this.registerShapedRecipe(new ItemStack(Item.PAPER, 3), "###", '#', Item.SUGARCANE);
        this.registerShapelessRecipe(new ItemStack(Item.BOOK, 1), Item.PAPER, Item.PAPER, Item.PAPER, Item.LEATHER);
        this.registerShapelessRecipe(new ItemStack(Item.WRITABLE_BOOK, 1), Item.BOOK, new ItemStack(Item.DYES, 1, 0), Item.FEATHER);
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_FENCE, 2), "###", "###", '#', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Block.COBBLESTONE_WALL, 6, 0), "###", "###", '#', Block.STONE_BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.COBBLESTONE_WALL, 6, 1), "###", "###", '#', Block.MOSSY_COBBLESTONE);
        this.registerShapedRecipe(new ItemStack(Block.NETHER_BRICK_FENCE, 6), "###", "###", '#', Block.NETHER_BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.FENCE_GATE, 1), "#W#", "#W#", '#', Item.STICK, 'W', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Block.JUKEBOX, 1), "###", "#X#", "###", '#', Block.PLANKS, 'X', Item.DIAMOND);
        this.registerShapedRecipe(new ItemStack(Item.LEAD, 2), "~~ ", "~O ", "  ~", '~', Item.STRING, 'O', Item.SLIMEBALL);
        this.registerShapedRecipe(new ItemStack(Block.HAY, 1), "###", "###", "###", '#', Item.WHEAT);
        this.registerShapedRecipe(new ItemStack(Block.NOTEBLOCK, 1), "###", "#X#", "###", '#', Block.PLANKS, 'X', Item.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Block.BOOKSHELF, 1), "###", "XXX", "###", '#', Block.PLANKS, 'X', Item.BOOK);
        this.registerShapedRecipe(new ItemStack(Block.SNOW_BLOCK, 1), "##", "##", '#', Item.SNOWBALL);
        this.registerShapedRecipe(new ItemStack(Block.SNOW_LAYER, 6), "###", '#', Block.SNOW_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.CLAY, 1), "##", "##", '#', Item.CLAY);
        this.registerShapedRecipe(new ItemStack(Block.BRICKS, 1), "##", "##", '#', Item.BRICK);
        this.registerShapedRecipe(new ItemStack(Block.GLOWSTONE, 1), "##", "##", '#', Item.GLOWSTONE);
        this.registerShapedRecipe(new ItemStack(Block.QUARTZ_BLOCK, 1), "##", "##", '#', Item.NETHER_QUARTZ);
        this.registerShapedRecipe(new ItemStack(Block.WOOL, 1), "##", "##", '#', Item.STRING);
        this.registerShapedRecipe(new ItemStack(Block.TNT, 1), "X#X", "#X#", "X#X", 'X', Item.GUNPOWDER, '#', Block.SAND_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 3), "###", '#', Block.STONE_BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 0), "###", '#', Block.STONE_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 1), "###", '#', Block.SANDSTONE);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 4), "###", '#', Block.BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 5), "###", '#', Block.STONE_BRICK);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 6), "###", '#', Block.NETHER_BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.STONE_SLAB, 6, 7), "###", '#', Block.QUARTZ_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_SLAB, 6, 0), "###", '#', new ItemStack(Block.PLANKS, 1, 0));
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_SLAB, 6, 2), "###", '#', new ItemStack(Block.PLANKS, 1, 2));
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_SLAB, 6, 1), "###", '#', new ItemStack(Block.PLANKS, 1, 1));
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_SLAB, 6, 3), "###", '#', new ItemStack(Block.PLANKS, 1, 3));
        this.registerShapedRecipe(new ItemStack(Block.LADDER_BLOCK, 3), "# #", "###", "# #", '#', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Item.WOODEN_DOOR, 1), "##", "##", "##", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Block.TRAPDOOR, 2), "###", "###", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Item.IRON_DOOR, 1), "##", "##", "##", '#', Item.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Item.SIGN, 3), "###", "###", " X ", '#', Block.PLANKS, 'X', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Item.CAKE, 1), "AAA", "BEB", "CCC", 'A', Item.MILK_BUCKET, 'B', Item.SUGAR, 'C', Item.WHEAT, 'E', Item.EGG);
        this.registerShapedRecipe(new ItemStack(Item.SUGAR, 1), "#", '#', Item.SUGARCANE);
        this.registerShapedRecipe(new ItemStack(Block.PLANKS, 4, 0), "#", '#', new ItemStack(Block.LOG, 1, 0));
        this.registerShapedRecipe(new ItemStack(Block.PLANKS, 4, 1), "#", '#', new ItemStack(Block.LOG, 1, 1));
        this.registerShapedRecipe(new ItemStack(Block.PLANKS, 4, 2), "#", '#', new ItemStack(Block.LOG, 1, 2));
        this.registerShapedRecipe(new ItemStack(Block.PLANKS, 4, 3), "#", '#', new ItemStack(Block.LOG, 1, 3));
        this.registerShapedRecipe(new ItemStack(Item.STICK, 4), "#", "#", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Block.TORCH, 4), "X", "#", 'X', Item.COAL, '#', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Block.TORCH, 4), "X", "#", 'X', new ItemStack(Item.COAL, 1, 1), '#', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Item.BOWL, 4), "# #", " # ", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Item.GLASS_BOTTLE, 3), "# #", " # ", '#', Block.GLASS_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.RAIL_BLOCK, 16), "X X", "X#X", "X X", 'X', Item.IRON_INGOT, '#', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Block.POWERED_RAIL, 6), "X X", "X#X", "XRX", 'X', Item.GOLD_INGOT, 'R', Item.REDSTONE, '#', Item.STICK);
        this.registerShapedRecipe(
            new ItemStack(Block.ACTIVATOR_RAIL, 6), "XSX", "X#X", "XSX", 'X', Item.IRON_INGOT, '#', Block.LIT_REDSTONE_TORCH, 'S', Item.STICK
        );
        this.registerShapedRecipe(
            new ItemStack(Block.DETECTOR_RAIL, 6), "X X", "X#X", "XRX", 'X', Item.IRON_INGOT, 'R', Item.REDSTONE, '#', Block.STONE_PRESSURE_PLATE
        );
        this.registerShapedRecipe(new ItemStack(Item.MINECART, 1), "# #", "###", '#', Item.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Item.CAULDRON, 1), "# #", "# #", "###", '#', Item.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Item.BREWING_STAND, 1), " B ", "###", '#', Block.STONE_BRICKS, 'B', Item.BLAZE_ROD);
        this.registerShapedRecipe(new ItemStack(Block.JACK_O_LANTERN, 1), "A", "B", 'A', Block.PUMPKIN, 'B', Block.TORCH);
        this.registerShapedRecipe(new ItemStack(Item.MINECART_CHEST, 1), "A", "B", 'A', Block.CHEST, 'B', Item.MINECART);
        this.registerShapedRecipe(new ItemStack(Item.MINECART_FURNACE, 1), "A", "B", 'A', Block.FURNACE, 'B', Item.MINECART);
        this.registerShapedRecipe(new ItemStack(Item.MINECART_TNT, 1), "A", "B", 'A', Block.TNT, 'B', Item.MINECART);
        this.registerShapedRecipe(new ItemStack(Item.MINECART_HOPPER, 1), "A", "B", 'A', Block.HOPPER, 'B', Item.MINECART);
        this.registerShapedRecipe(new ItemStack(Item.BOAT, 1), "# #", "###", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Item.BUCKET, 1), "# #", " # ", '#', Item.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Item.FLOWER_POT, 1), "# #", " # ", '#', Item.BRICK);
        this.registerShapedRecipe(new ItemStack(Item.FLINT_AND_STEEL, 1), "A ", " B", 'A', Item.IRON_INGOT, 'B', Item.FLINT);
        this.registerShapedRecipe(new ItemStack(Item.BREAD, 1), "###", '#', Item.WHEAT);
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 0));
        this.registerShapedRecipe(new ItemStack(Block.BIRCH_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 2));
        this.registerShapedRecipe(new ItemStack(Block.SPRUCE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 1));
        this.registerShapedRecipe(new ItemStack(Block.JUNGLE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 3));
        this.registerShapedRecipe(new ItemStack(Item.FISHING_ROD, 1), "  #", " #X", "# X", '#', Item.STICK, 'X', Item.STRING);
        this.registerShapedRecipe(new ItemStack(Item.CARROT_ON_A_STICK, 1), "# ", " X", '#', Item.FISHING_ROD, 'X', Item.CARROTS).method_4641();
        this.registerShapedRecipe(new ItemStack(Block.STONE_STAIRS, 4), "#  ", "## ", "###", '#', Block.STONE_BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.STONE_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.STONE_BRICK);
        this.registerShapedRecipe(new ItemStack(Block.NETHER_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.NETHER_BRICKS);
        this.registerShapedRecipe(new ItemStack(Block.SANDSTONE_STAIRS, 4), "#  ", "## ", "###", '#', Block.SANDSTONE);
        this.registerShapedRecipe(new ItemStack(Block.QUARTZ_STAIRS, 4), "#  ", "## ", "###", '#', Block.QUARTZ_BLOCK);
        this.registerShapedRecipe(new ItemStack(Item.PAINTING, 1), "###", "#X#", "###", '#', Item.STICK, 'X', Block.WOOL);
        this.registerShapedRecipe(new ItemStack(Item.ITEM_FRAME, 1), "###", "#X#", "###", '#', Item.STICK, 'X', Item.LEATHER);
        this.registerShapedRecipe(new ItemStack(Item.GOLDEN_APPLE, 1, 0), "###", "#X#", "###", '#', Item.GOLD_INGOT, 'X', Item.APPLE);
        this.registerShapedRecipe(new ItemStack(Item.GOLDEN_APPLE, 1, 1), "###", "#X#", "###", '#', Block.GOLD_BLOCK, 'X', Item.APPLE);
        this.registerShapedRecipe(new ItemStack(Item.GOLDEN_CARROT, 1, 0), "###", "#X#", "###", '#', Item.GOLD_NUGGET, 'X', Item.CARROTS);
        this.registerShapedRecipe(new ItemStack(Item.GLISTERING_MELON, 1), "###", "#X#", "###", '#', Item.GOLD_NUGGET, 'X', Item.MELON);
        this.registerShapedRecipe(new ItemStack(Block.LEVER, 1), "X", "#", '#', Block.STONE_BRICKS, 'X', Item.STICK);
        this.registerShapedRecipe(new ItemStack(Block.TRIPWIRE_HOOK, 2), "I", "S", "#", '#', Block.PLANKS, 'S', Item.STICK, 'I', Item.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Block.LIT_REDSTONE_TORCH, 1), "X", "#", '#', Item.STICK, 'X', Item.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Item.REDSTONE_LAMP, 1), "#X#", "III", '#', Block.LIT_REDSTONE_TORCH, 'X', Item.REDSTONE, 'I', Block.STONE_BLOCK);
        this.registerShapedRecipe(
            new ItemStack(Item.COMPARATOR, 1), " # ", "#X#", "III", '#', Block.LIT_REDSTONE_TORCH, 'X', Item.NETHER_QUARTZ, 'I', Block.STONE_BLOCK
        );
        this.registerShapedRecipe(new ItemStack(Item.CLOCK, 1), " # ", "#X#", " # ", '#', Item.GOLD_INGOT, 'X', Item.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Item.COMPASS, 1), " # ", "#X#", " # ", '#', Item.IRON_INGOT, 'X', Item.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Item.EMPTY_MAP, 1), "###", "#X#", "###", '#', Item.PAPER, 'X', Item.COMPASS);
        this.registerShapedRecipe(new ItemStack(Block.STONE_BUTTON, 1), "#", '#', Block.STONE_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_BUTTON, 1), "#", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Block.STONE_PRESSURE_PLATE, 1), "##", '#', Block.STONE_BLOCK);
        this.registerShapedRecipe(new ItemStack(Block.WOODEN_PRESSURE_PLATE, 1), "##", '#', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Block.HEAVY_WEIGHTED_PRESSURE_PLATE, 1), "##", '#', Item.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Block.LIGHT_WEIGHTED_PRESSURE_PLATE, 1), "##", '#', Item.GOLD_INGOT);
        this.registerShapedRecipe(new ItemStack(Block.DISPENSER, 1), "###", "#X#", "#R#", '#', Block.STONE_BRICKS, 'X', Item.BOW, 'R', Item.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Block.DROPPER, 1), "###", "# #", "#R#", '#', Block.STONE_BRICKS, 'R', Item.REDSTONE);
        this.registerShapedRecipe(
            new ItemStack(Block.PISTON, 1), "TTT", "#X#", "#R#", '#', Block.STONE_BRICKS, 'X', Item.IRON_INGOT, 'R', Item.REDSTONE, 'T', Block.PLANKS
        );
        this.registerShapedRecipe(new ItemStack(Block.STICKY_PISTON, 1), "S", "P", 'S', Item.SLIMEBALL, 'P', Block.PISTON);
        this.registerShapedRecipe(new ItemStack(Item.BED, 1), "###", "XXX", '#', Block.WOOL, 'X', Block.PLANKS);
        this.registerShapedRecipe(new ItemStack(Block.ENCHANTING_TABLE, 1), " B ", "D#D", "###", '#', Block.OBSIDIAN, 'B', Item.BOOK, 'D', Item.DIAMOND);
        this.registerShapedRecipe(new ItemStack(Block.ANVIL_BLOCK, 1), "III", " i ", "iii", 'I', Block.IRON_BLOCK, 'i', Item.IRON_INGOT);
        this.registerShapelessRecipe(new ItemStack(Item.EYE_OF_ENDER, 1), Item.ENDER_PEARL, Item.BLAZE_POWDER);
        this.registerShapelessRecipe(new ItemStack(Item.FIREBALL, 3), Item.GUNPOWDER, Item.BLAZE_POWDER, Item.COAL);
        this.registerShapelessRecipe(new ItemStack(Item.FIREBALL, 3), Item.GUNPOWDER, Item.BLAZE_POWDER, new ItemStack(Item.COAL, 1, 1));
        this.registerShapedRecipe(
            new ItemStack(Block.DAYLIGHT_DETECTOR), "GGG", "QQQ", "WWW", 'G', Block.GLASS_BLOCK, 'Q', Item.NETHER_QUARTZ, 'W', Block.WOODEN_SLAB
        );
        this.registerShapedRecipe(new ItemStack(Block.HOPPER), "I I", "ICI", " I ", 'I', Item.IRON_INGOT, 'C', Block.CHEST);
        Collections.sort(this.recipes, new class_1113(this));
    }

    ShapedRecipeType registerShapedRecipe(ItemStack var1, Object... var2) {
        String var3 = "";
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;
        if (var2[var4] instanceof String[]) {
            String[] var11 = (String[])var2[var4++];

            for (int var8 = 0; var8 < var11.length; var8++) {
                String var9 = var11[var8];
                var6++;
                var5 = var9.length();
                var3 = var3 + var9;
            }
        } else {
            while (var2[var4] instanceof String) {
                String var7 = (String)var2[var4++];
                var6++;
                var5 = var7.length();
                var3 = var3 + var7;
            }
        }

        HashMap var12 = new HashMap();

        while (var4 < var2.length) {
            Character var13 = (Character)var2[var4];
            ItemStack var15 = null;
            if (var2[var4 + 1] instanceof Item) {
                var15 = new ItemStack((Item)var2[var4 + 1]);
            } else if (var2[var4 + 1] instanceof Block) {
                var15 = new ItemStack((Block)var2[var4 + 1], 1, 32767);
            } else if (var2[var4 + 1] instanceof ItemStack) {
                var15 = (ItemStack)var2[var4 + 1];
            }

            var12.put(var13, var15);
            var4 += 2;
        }

        ItemStack[] var14 = new ItemStack[var5 * var6];

        for (int var16 = 0; var16 < var5 * var6; var16++) {
            char var10 = var3.charAt(var16);
            if (var12.containsKey(var10)) {
                var14[var16] = ((ItemStack)var12.get(var10)).copy();
            } else {
                var14[var16] = null;
            }
        }

        ShapedRecipeType var17 = new ShapedRecipeType(var5, var6, var14, var1);
        this.recipes.add(var17);
        return var17;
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

    public ItemStack matches(CraftingInventory var1, World var2) {
        int var3 = 0;
        ItemStack var4 = null;
        ItemStack var5 = null;

        for (int var6 = 0; var6 < var1.getInvSize(); var6++) {
            ItemStack var7 = var1.getInvStack(var6);
            if (var7 != null) {
                if (var3 == 0) {
                    var4 = var7;
                }

                if (var3 == 1) {
                    var5 = var7;
                }

                var3++;
            }
        }

        if (var3 == 2 && var4.id == var5.id && var4.count == 1 && var5.count == 1 && Item.ITEMS[var4.id].isDamageable()) {
            Item var12 = Item.ITEMS[var4.id];
            int var14 = var12.getMaxDamage() - var4.getDamage();
            int var8 = var12.getMaxDamage() - var5.getDamage();
            int var9 = var14 + var8 + var12.getMaxDamage() * 5 / 100;
            int var10 = var12.getMaxDamage() - var9;
            if (var10 < 0) {
                var10 = 0;
            }

            return new ItemStack(var4.id, 1, var10);
        } else {
            for (int var11 = 0; var11 < this.recipes.size(); var11++) {
                RecipeType var13 = (RecipeType)this.recipes.get(var11);
                if (var13.matches(var1, var2)) {
                    return var13.getResult(var1);
                }
            }

            return null;
        }
    }

    public List getAllRecipes() {
        return this.recipes;
    }
}

