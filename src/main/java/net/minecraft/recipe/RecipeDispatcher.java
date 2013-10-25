package net.minecraft.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
        this.recipes.add(new BookCloningRecipeType());
        this.recipes.add(new MapCloningRecipeType());
        this.recipes.add(new MapUpscaleRecipeType());
        this.recipes.add(new FireworkRecipeType());
        this.registerShapedRecipe(new ItemStack(Items.PAPER, 3), "###", '#', Items.SUGARCANE);
        this.registerShapelessRecipe(new ItemStack(Items.BOOK, 1), Items.PAPER, Items.PAPER, Items.PAPER, Items.LEATHER);
        this.registerShapelessRecipe(new ItemStack(Items.WRITABLE_BOOK, 1), Items.BOOK, new ItemStack(Items.DYE, 1, 0), Items.FEATHER);
        this.registerShapedRecipe(new ItemStack(Blocks.FENCE, 2), "###", "###", '#', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Blocks.COBBLESTONE_WALL, 6, 0), "###", "###", '#', Blocks.COBBLESTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.COBBLESTONE_WALL, 6, 1), "###", "###", '#', Blocks.MOSSY_COBBLESTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.NETHER_BRICK_FENCE, 6), "###", "###", '#', Blocks.NETHER_BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.FENCE_GATE, 1), "#W#", "#W#", '#', Items.STICK, 'W', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Blocks.JUKEBOX, 1), "###", "#X#", "###", '#', Blocks.PLANKS, 'X', Items.DIAMOND);
        this.registerShapedRecipe(new ItemStack(Items.LEAD, 2), "~~ ", "~O ", "  ~", '~', Items.STRING, 'O', Items.SLIME_BALL);
        this.registerShapedRecipe(new ItemStack(Blocks.NOTEBLOCK, 1), "###", "#X#", "###", '#', Blocks.PLANKS, 'X', Items.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.BOOKSHELF, 1), "###", "XXX", "###", '#', Blocks.PLANKS, 'X', Items.BOOK);
        this.registerShapedRecipe(new ItemStack(Blocks.SNOW, 1), "##", "##", '#', Items.SNOWBALL);
        this.registerShapedRecipe(new ItemStack(Blocks.SNOW_LAYER, 6), "###", '#', Blocks.SNOW);
        this.registerShapedRecipe(new ItemStack(Blocks.CLAY, 1), "##", "##", '#', Items.CLAY_BALL);
        this.registerShapedRecipe(new ItemStack(Blocks.BRICKS, 1), "##", "##", '#', Items.BRICK);
        this.registerShapedRecipe(new ItemStack(Blocks.GLOWSTONE, 1), "##", "##", '#', Items.GLOWSTONE_DUST);
        this.registerShapedRecipe(new ItemStack(Blocks.QUARTZ_BLOCK, 1), "##", "##", '#', Items.QUARTZ);
        this.registerShapedRecipe(new ItemStack(Blocks.WOOL, 1), "##", "##", '#', Items.STRING);
        this.registerShapedRecipe(new ItemStack(Blocks.TNT, 1), "X#X", "#X#", "X#X", 'X', Items.GUNPOWDER, '#', Blocks.field_7431);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 3), "###", '#', Blocks.COBBLESTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 0), "###", '#', Blocks.STONE);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 1), "###", '#', Blocks.SANDSTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 4), "###", '#', Blocks.BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 5), "###", '#', Blocks.STONE_BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 6), "###", '#', Blocks.NETHER_BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_SLAB, 6, 7), "###", '#', Blocks.QUARTZ_BLOCK);
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_SLAB, 6, 0), "###", '#', new ItemStack(Blocks.PLANKS, 1, 0));
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_SLAB, 6, 2), "###", '#', new ItemStack(Blocks.PLANKS, 1, 2));
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_SLAB, 6, 1), "###", '#', new ItemStack(Blocks.PLANKS, 1, 1));
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_SLAB, 6, 3), "###", '#', new ItemStack(Blocks.PLANKS, 1, 3));
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_SLAB, 6, 4), "###", '#', new ItemStack(Blocks.PLANKS, 1, 4));
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_SLAB, 6, 5), "###", '#', new ItemStack(Blocks.PLANKS, 1, 5));
        this.registerShapedRecipe(new ItemStack(Blocks.LADDER, 3), "# #", "###", "# #", '#', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Items.WOODEN_DOOR, 1), "##", "##", "##", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Blocks.TRAPDOOR, 2), "###", "###", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Items.IRON_DOOR, 1), "##", "##", "##", '#', Items.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Items.SIGN, 3), "###", "###", " X ", '#', Blocks.PLANKS, 'X', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Items.CAKE, 1), "AAA", "BEB", "CCC", 'A', Items.MILK_BUCKET, 'B', Items.SUGAR, 'C', Items.WHEAT, 'E', Items.EGG);
        this.registerShapedRecipe(new ItemStack(Items.SUGAR, 1), "#", '#', Items.SUGARCANE);
        this.registerShapedRecipe(new ItemStack(Blocks.PLANKS, 4, 0), "#", '#', new ItemStack(Blocks.LOG, 1, 0));
        this.registerShapedRecipe(new ItemStack(Blocks.PLANKS, 4, 1), "#", '#', new ItemStack(Blocks.LOG, 1, 1));
        this.registerShapedRecipe(new ItemStack(Blocks.PLANKS, 4, 2), "#", '#', new ItemStack(Blocks.LOG, 1, 2));
        this.registerShapedRecipe(new ItemStack(Blocks.PLANKS, 4, 3), "#", '#', new ItemStack(Blocks.LOG, 1, 3));
        this.registerShapedRecipe(new ItemStack(Blocks.PLANKS, 4, 4), "#", '#', new ItemStack(Blocks.LOG2, 1, 0));
        this.registerShapedRecipe(new ItemStack(Blocks.PLANKS, 4, 5), "#", '#', new ItemStack(Blocks.LOG2, 1, 1));
        this.registerShapedRecipe(new ItemStack(Items.STICK, 4), "#", "#", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Blocks.TORCH, 4), "X", "#", 'X', Items.COAL, '#', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Blocks.TORCH, 4), "X", "#", 'X', new ItemStack(Items.COAL, 1, 1), '#', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Items.BOWL, 4), "# #", " # ", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Items.GLASS_BOTTLE, 3), "# #", " # ", '#', Blocks.GLASS);
        this.registerShapedRecipe(new ItemStack(Blocks.RAIL, 16), "X X", "X#X", "X X", 'X', Items.IRON_INGOT, '#', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Blocks.POWERED_RAIL, 6), "X X", "X#X", "XRX", 'X', Items.GOLD_INGOT, 'R', Items.REDSTONE, '#', Items.STICK);
        this.registerShapedRecipe(
            new ItemStack(Blocks.ACTIVATOR_RAIL, 6), "XSX", "X#X", "XSX", 'X', Items.IRON_INGOT, '#', Blocks.REDSTONE_TORCH, 'S', Items.STICK
        );
        this.registerShapedRecipe(
            new ItemStack(Blocks.DETECTOR_RAIL, 6), "X X", "X#X", "XRX", 'X', Items.IRON_INGOT, 'R', Items.REDSTONE, '#', Blocks.STONE_PRESSURE_PLATE
        );
        this.registerShapedRecipe(new ItemStack(Items.MINECART, 1), "# #", "###", '#', Items.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Items.CAULDRON, 1), "# #", "# #", "###", '#', Items.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Items.BREWING_STAND, 1), " B ", "###", '#', Blocks.COBBLESTONE, 'B', Items.BLAZE_ROD);
        this.registerShapedRecipe(new ItemStack(Blocks.JACK_O_LANTERN, 1), "A", "B", 'A', Blocks.PUMPKIN, 'B', Blocks.TORCH);
        this.registerShapedRecipe(new ItemStack(Items.MINECART_WITH_CHEST, 1), "A", "B", 'A', Blocks.CHEST, 'B', Items.MINECART);
        this.registerShapedRecipe(new ItemStack(Items.MINECART_WITH_FURNACE, 1), "A", "B", 'A', Blocks.FURNACE, 'B', Items.MINECART);
        this.registerShapedRecipe(new ItemStack(Items.MINECART_WITH_TNT, 1), "A", "B", 'A', Blocks.TNT, 'B', Items.MINECART);
        this.registerShapedRecipe(new ItemStack(Items.MINECART_WITH_HOPPER, 1), "A", "B", 'A', Blocks.HOPPER, 'B', Items.MINECART);
        this.registerShapedRecipe(new ItemStack(Items.BOAT, 1), "# #", "###", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Items.BUCKET, 1), "# #", " # ", '#', Items.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Items.FLOWER_POT, 1), "# #", " # ", '#', Items.BRICK);
        this.registerShapelessRecipe(new ItemStack(Items.FLINT_AND_STEEL, 1), new ItemStack(Items.IRON_INGOT, 1), new ItemStack(Items.FLINT, 1));
        this.registerShapedRecipe(new ItemStack(Items.BREAD, 1), "###", '#', Items.WHEAT);
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Blocks.PLANKS, 1, 0));
        this.registerShapedRecipe(new ItemStack(Blocks.BIRCH_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Blocks.PLANKS, 1, 2));
        this.registerShapedRecipe(new ItemStack(Blocks.SPRUCE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Blocks.PLANKS, 1, 1));
        this.registerShapedRecipe(new ItemStack(Blocks.JUNGLE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Blocks.PLANKS, 1, 3));
        this.registerShapedRecipe(new ItemStack(Blocks.ACACIA_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Blocks.PLANKS, 1, 4));
        this.registerShapedRecipe(new ItemStack(Blocks.DARK_OAK_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Blocks.PLANKS, 1, 5));
        this.registerShapedRecipe(new ItemStack(Items.FISHING_ROD, 1), "  #", " #X", "# X", '#', Items.STICK, 'X', Items.STRING);
        this.registerShapedRecipe(new ItemStack(Items.CARROT_ON_A_STICK, 1), "# ", " X", '#', Items.FISHING_ROD, 'X', Items.CARROT).method_4641();
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_STAIRS, 4), "#  ", "## ", "###", '#', Blocks.COBBLESTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Blocks.BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Blocks.STONE_BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.NETHER_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Blocks.NETHER_BRICKS);
        this.registerShapedRecipe(new ItemStack(Blocks.SANDSTONE_STAIRS, 4), "#  ", "## ", "###", '#', Blocks.SANDSTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.QUARTZ_STAIRS, 4), "#  ", "## ", "###", '#', Blocks.QUARTZ_BLOCK);
        this.registerShapedRecipe(new ItemStack(Items.PAINTING, 1), "###", "#X#", "###", '#', Items.STICK, 'X', Blocks.WOOL);
        this.registerShapedRecipe(new ItemStack(Items.ITEM_FRAME, 1), "###", "#X#", "###", '#', Items.STICK, 'X', Items.LEATHER);
        this.registerShapedRecipe(new ItemStack(Items.GOLDEN_APPLE, 1, 0), "###", "#X#", "###", '#', Items.GOLD_INGOT, 'X', Items.APPLE);
        this.registerShapedRecipe(new ItemStack(Items.GOLDEN_APPLE, 1, 1), "###", "#X#", "###", '#', Blocks.GOLD_BLOCK, 'X', Items.APPLE);
        this.registerShapedRecipe(new ItemStack(Items.GOLDEN_CARROT, 1, 0), "###", "#X#", "###", '#', Items.GOLD_NUGGET, 'X', Items.CARROT);
        this.registerShapedRecipe(new ItemStack(Items.GLISTERING_MELON, 1), "###", "#X#", "###", '#', Items.GOLD_NUGGET, 'X', Items.MELON);
        this.registerShapedRecipe(new ItemStack(Blocks.LEVER, 1), "X", "#", '#', Blocks.COBBLESTONE, 'X', Items.STICK);
        this.registerShapedRecipe(new ItemStack(Blocks.TRIPWIRE_HOOK, 2), "I", "S", "#", '#', Blocks.PLANKS, 'S', Items.STICK, 'I', Items.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Blocks.REDSTONE_TORCH, 1), "X", "#", '#', Items.STICK, 'X', Items.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Items.REPEATER, 1), "#X#", "III", '#', Blocks.REDSTONE_TORCH, 'X', Items.REDSTONE, 'I', Blocks.STONE);
        this.registerShapedRecipe(new ItemStack(Items.COMPARATOR, 1), " # ", "#X#", "III", '#', Blocks.REDSTONE_TORCH, 'X', Items.QUARTZ, 'I', Blocks.STONE);
        this.registerShapedRecipe(new ItemStack(Items.CLOCK, 1), " # ", "#X#", " # ", '#', Items.GOLD_INGOT, 'X', Items.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Items.COMPASS, 1), " # ", "#X#", " # ", '#', Items.IRON_INGOT, 'X', Items.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Items.MAP, 1), "###", "#X#", "###", '#', Items.PAPER, 'X', Items.COMPASS);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_BUTTON, 1), "#", '#', Blocks.STONE);
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_BUTTON, 1), "#", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Blocks.STONE_PRESSURE_PLATE, 1), "##", '#', Blocks.STONE);
        this.registerShapedRecipe(new ItemStack(Blocks.WOODEN_PRESSURE_PLATE, 1), "##", '#', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, 1), "##", '#', Items.IRON_INGOT);
        this.registerShapedRecipe(new ItemStack(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, 1), "##", '#', Items.GOLD_INGOT);
        this.registerShapedRecipe(new ItemStack(Blocks.DISPENSER, 1), "###", "#X#", "#R#", '#', Blocks.COBBLESTONE, 'X', Items.BOW, 'R', Items.REDSTONE);
        this.registerShapedRecipe(new ItemStack(Blocks.DROPPER, 1), "###", "# #", "#R#", '#', Blocks.COBBLESTONE, 'R', Items.REDSTONE);
        this.registerShapedRecipe(
            new ItemStack(Blocks.PISTON, 1), "TTT", "#X#", "#R#", '#', Blocks.COBBLESTONE, 'X', Items.IRON_INGOT, 'R', Items.REDSTONE, 'T', Blocks.PLANKS
        );
        this.registerShapedRecipe(new ItemStack(Blocks.STICKY_PISTON, 1), "S", "P", 'S', Items.SLIME_BALL, 'P', Blocks.PISTON);
        this.registerShapedRecipe(new ItemStack(Items.BED, 1), "###", "XXX", '#', Blocks.WOOL, 'X', Blocks.PLANKS);
        this.registerShapedRecipe(new ItemStack(Blocks.ENCHANTING_TABLE, 1), " B ", "D#D", "###", '#', Blocks.OBSIDIAN, 'B', Items.BOOK, 'D', Items.DIAMOND);
        this.registerShapedRecipe(new ItemStack(Blocks.ANVIL, 1), "III", " i ", "iii", 'I', Blocks.IRON_BLOCK, 'i', Items.IRON_INGOT);
        this.registerShapelessRecipe(new ItemStack(Items.EYE_OF_ENDER, 1), Items.ENDER_PEARL, Items.BLAZE_POWDER);
        this.registerShapelessRecipe(new ItemStack(Items.FIRE_CHARGE, 3), Items.GUNPOWDER, Items.BLAZE_POWDER, Items.COAL);
        this.registerShapelessRecipe(new ItemStack(Items.FIRE_CHARGE, 3), Items.GUNPOWDER, Items.BLAZE_POWDER, new ItemStack(Items.COAL, 1, 1));
        this.registerShapedRecipe(new ItemStack(Blocks.DAYLIGHT_DETECTOR), "GGG", "QQQ", "WWW", 'G', Blocks.GLASS, 'Q', Items.QUARTZ, 'W', Blocks.WOODEN_SLAB);
        this.registerShapedRecipe(new ItemStack(Blocks.HOPPER), "I I", "ICI", " I ", 'I', Items.IRON_INGOT, 'C', Blocks.CHEST);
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

        if (var3 == 2 && var4.getItem() == var5.getItem() && var4.count == 1 && var5.count == 1 && var4.getItem().isDamageable()) {
            Item var12 = var4.getItem();
            int var14 = var12.getMaxDamage() - var4.getDamage();
            int var8 = var12.getMaxDamage() - var5.getDamage();
            int var9 = var14 + var8 + var12.getMaxDamage() * 5 / 100;
            int var10 = var12.getMaxDamage() - var9;
            if (var10 < 0) {
                var10 = 0;
            }

            return new ItemStack(var4.getItem(), 1, var10);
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

