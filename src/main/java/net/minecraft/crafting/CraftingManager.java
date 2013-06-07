package net.minecraft.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.crafting.recipe.CloneBookRecipe;
import net.minecraft.crafting.recipe.DyeArmorRecipe;
import net.minecraft.crafting.recipe.FireworksRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;
import net.minecraft.crafting.recipe.UpscaleMapRecipe;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CraftingManager {
    private static final CraftingManager INSTANCE = new CraftingManager();
    private List recipes = new ArrayList();

    public static final CraftingManager getInstance() {
        return INSTANCE;
    }

    private CraftingManager() {
        new ToolRecipes().register(this);
        new WeaponRecipes().register(this);
        new MineralRecipes().register(this);
        new FoodRecipes().register(this);
        new BlockRecipes().register(this);
        new ArmorRecipes().register(this);
        new DyeRecipes().register(this);
        this.recipes.add(new DyeArmorRecipe());
        this.recipes.add(new CloneBookRecipe());
        this.recipes.add(new UpscaleMapRecipe());
        this.recipes.add(new FireworksRecipe());
        this.registerShaped(new ItemStack(Item.PAPER, 3), "###", '#', Item.REEDS);
        this.registerShapeless(new ItemStack(Item.BOOK, 1), Item.PAPER, Item.PAPER, Item.PAPER, Item.LEATHER);
        this.registerShapeless(new ItemStack(Item.BOOK_AND_QUILL, 1), Item.BOOK, new ItemStack(Item.DYE, 1, 0), Item.FEATHER);
        this.registerShaped(new ItemStack(Block.FENCE, 2), "###", "###", '#', Item.STICK);
        this.registerShaped(new ItemStack(Block.COBBLESTONE_WALL, 6, 0), "###", "###", '#', Block.COBBLESTONE);
        this.registerShaped(new ItemStack(Block.COBBLESTONE_WALL, 6, 1), "###", "###", '#', Block.MOSSY_COBBLESTONE);
        this.registerShaped(new ItemStack(Block.NETHER_BRICK_FENCE, 6), "###", "###", '#', Block.NETHER_BRICKS);
        this.registerShaped(new ItemStack(Block.FENCE_GATE, 1), "#W#", "#W#", '#', Item.STICK, 'W', Block.PLANKS);
        this.registerShaped(new ItemStack(Block.JUKEBOX, 1), "###", "#X#", "###", '#', Block.PLANKS, 'X', Item.DIAMOND);
        this.registerShaped(new ItemStack(Item.LEAD, 2), "~~ ", "~O ", "  ~", '~', Item.STRING, 'O', Item.SLIMEBALL);
        this.registerShaped(new ItemStack(Block.HAY, 1), "###", "###", "###", '#', Item.WHEAT);
        this.registerShaped(new ItemStack(Block.NOTEBLOCK, 1), "###", "#X#", "###", '#', Block.PLANKS, 'X', Item.REDSTONE);
        this.registerShaped(new ItemStack(Block.BOOKSHELF, 1), "###", "XXX", "###", '#', Block.PLANKS, 'X', Item.BOOK);
        this.registerShaped(new ItemStack(Block.SNOW, 1), "##", "##", '#', Item.SNOWBALL);
        this.registerShaped(new ItemStack(Block.SNOW_LAYER, 6), "###", '#', Block.SNOW);
        this.registerShaped(new ItemStack(Block.CLAY, 1), "##", "##", '#', Item.CLAY);
        this.registerShaped(new ItemStack(Block.BRICKS, 1), "##", "##", '#', Item.BRICK);
        this.registerShaped(new ItemStack(Block.GLOWSTONE, 1), "##", "##", '#', Item.GLOWSTONE_DUST);
        this.registerShaped(new ItemStack(Block.QUARTZ_BLOCK, 1), "##", "##", '#', Item.QUARTZ);
        this.registerShaped(new ItemStack(Block.WOOL, 1), "##", "##", '#', Item.STRING);
        this.registerShaped(new ItemStack(Block.TNT, 1), "X#X", "#X#", "X#X", 'X', Item.GUNPOWDER, '#', Block.SAND);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 3), "###", '#', Block.COBBLESTONE);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 0), "###", '#', Block.STONE);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 1), "###", '#', Block.SANDSTONE);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 4), "###", '#', Block.BRICKS);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 5), "###", '#', Block.STONE_BRICKS);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 6), "###", '#', Block.NETHER_BRICKS);
        this.registerShaped(new ItemStack(Block.STONE_SLAB, 6, 7), "###", '#', Block.QUARTZ_BLOCK);
        this.registerShaped(new ItemStack(Block.WOODEN_SLAB, 6, 0), "###", '#', new ItemStack(Block.PLANKS, 1, 0));
        this.registerShaped(new ItemStack(Block.WOODEN_SLAB, 6, 2), "###", '#', new ItemStack(Block.PLANKS, 1, 2));
        this.registerShaped(new ItemStack(Block.WOODEN_SLAB, 6, 1), "###", '#', new ItemStack(Block.PLANKS, 1, 1));
        this.registerShaped(new ItemStack(Block.WOODEN_SLAB, 6, 3), "###", '#', new ItemStack(Block.PLANKS, 1, 3));
        this.registerShaped(new ItemStack(Block.LADDER, 3), "# #", "###", "# #", '#', Item.STICK);
        this.registerShaped(new ItemStack(Item.WOODEN_DOOR, 1), "##", "##", "##", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Block.TRAPDOOR, 2), "###", "###", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Item.IRON_DOOR, 1), "##", "##", "##", '#', Item.IRON_INGOT);
        this.registerShaped(new ItemStack(Item.SIGN, 3), "###", "###", " X ", '#', Block.PLANKS, 'X', Item.STICK);
        this.registerShaped(new ItemStack(Item.CAKE, 1), "AAA", "BEB", "CCC", 'A', Item.MILK_BUCKET, 'B', Item.SUGAR, 'C', Item.WHEAT, 'E', Item.EGG);
        this.registerShaped(new ItemStack(Item.SUGAR, 1), "#", '#', Item.REEDS);
        this.registerShaped(new ItemStack(Block.PLANKS, 4, 0), "#", '#', new ItemStack(Block.LOG, 1, 0));
        this.registerShaped(new ItemStack(Block.PLANKS, 4, 1), "#", '#', new ItemStack(Block.LOG, 1, 1));
        this.registerShaped(new ItemStack(Block.PLANKS, 4, 2), "#", '#', new ItemStack(Block.LOG, 1, 2));
        this.registerShaped(new ItemStack(Block.PLANKS, 4, 3), "#", '#', new ItemStack(Block.LOG, 1, 3));
        this.registerShaped(new ItemStack(Item.STICK, 4), "#", "#", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Block.TORCH, 4), "X", "#", 'X', Item.COAL, '#', Item.STICK);
        this.registerShaped(new ItemStack(Block.TORCH, 4), "X", "#", 'X', new ItemStack(Item.COAL, 1, 1), '#', Item.STICK);
        this.registerShaped(new ItemStack(Item.BOWL, 4), "# #", " # ", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Item.GLASS_BOTTLE, 3), "# #", " # ", '#', Block.GLASS);
        this.registerShaped(new ItemStack(Block.RAIL, 16), "X X", "X#X", "X X", 'X', Item.IRON_INGOT, '#', Item.STICK);
        this.registerShaped(new ItemStack(Block.POWERED_RAIL, 6), "X X", "X#X", "XRX", 'X', Item.GOLD_INGOT, 'R', Item.REDSTONE, '#', Item.STICK);
        this.registerShaped(new ItemStack(Block.ACTIVATOR_RAIL, 6), "XSX", "X#X", "XSX", 'X', Item.IRON_INGOT, '#', Block.REDSTONE_TORCH, 'S', Item.STICK);
        this.registerShaped(
            new ItemStack(Block.DETECTOR_RAIL, 6), "X X", "X#X", "XRX", 'X', Item.IRON_INGOT, 'R', Item.REDSTONE, '#', Block.STONE_PRESSURE_PLATE
        );
        this.registerShaped(new ItemStack(Item.MINECART, 1), "# #", "###", '#', Item.IRON_INGOT);
        this.registerShaped(new ItemStack(Item.CAULDRON, 1), "# #", "# #", "###", '#', Item.IRON_INGOT);
        this.registerShaped(new ItemStack(Item.BREWING_STAND, 1), " B ", "###", '#', Block.COBBLESTONE, 'B', Item.BLAZE_ROD);
        this.registerShaped(new ItemStack(Block.LIT_PUMPKIN, 1), "A", "B", 'A', Block.PUMPKIN, 'B', Block.TORCH);
        this.registerShaped(new ItemStack(Item.CHEST_MINECART, 1), "A", "B", 'A', Block.CHEST, 'B', Item.MINECART);
        this.registerShaped(new ItemStack(Item.FURNACE_MINECART, 1), "A", "B", 'A', Block.FURNACE, 'B', Item.MINECART);
        this.registerShaped(new ItemStack(Item.TNT_MINECART, 1), "A", "B", 'A', Block.TNT, 'B', Item.MINECART);
        this.registerShaped(new ItemStack(Item.HOPPER_MINECART, 1), "A", "B", 'A', Block.HOPPER, 'B', Item.MINECART);
        this.registerShaped(new ItemStack(Item.BOAT, 1), "# #", "###", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Item.BUCKET, 1), "# #", " # ", '#', Item.IRON_INGOT);
        this.registerShaped(new ItemStack(Item.FLOWER_POT, 1), "# #", " # ", '#', Item.BRICK);
        this.registerShaped(new ItemStack(Item.FLINT_AND_STEEL, 1), "A ", " B", 'A', Item.IRON_INGOT, 'B', Item.FLINT);
        this.registerShaped(new ItemStack(Item.BREAD, 1), "###", '#', Item.WHEAT);
        this.registerShaped(new ItemStack(Block.OAK_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 0));
        this.registerShaped(new ItemStack(Block.BIRCH_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 2));
        this.registerShaped(new ItemStack(Block.SPRUCE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 1));
        this.registerShaped(new ItemStack(Block.JUNGLE_STAIRS, 4), "#  ", "## ", "###", '#', new ItemStack(Block.PLANKS, 1, 3));
        this.registerShaped(new ItemStack(Item.FISHING_ROD, 1), "  #", " #X", "# X", '#', Item.STICK, 'X', Item.STRING);
        this.registerShaped(new ItemStack(Item.CARROT_ON_A_STICK, 1), "# ", " X", '#', Item.FISHING_ROD, 'X', Item.CARROT).setCopyNbt();
        this.registerShaped(new ItemStack(Block.STONE_STAIRS, 4), "#  ", "## ", "###", '#', Block.COBBLESTONE);
        this.registerShaped(new ItemStack(Block.BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.BRICKS);
        this.registerShaped(new ItemStack(Block.STONE_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.STONE_BRICKS);
        this.registerShaped(new ItemStack(Block.NETHER_BRICK_STAIRS, 4), "#  ", "## ", "###", '#', Block.NETHER_BRICKS);
        this.registerShaped(new ItemStack(Block.SANDSTONE_STAIRS, 4), "#  ", "## ", "###", '#', Block.SANDSTONE);
        this.registerShaped(new ItemStack(Block.QUARTZ_STAIRS, 4), "#  ", "## ", "###", '#', Block.QUARTZ_BLOCK);
        this.registerShaped(new ItemStack(Item.PAINTING, 1), "###", "#X#", "###", '#', Item.STICK, 'X', Block.WOOL);
        this.registerShaped(new ItemStack(Item.ITEM_FRAME, 1), "###", "#X#", "###", '#', Item.STICK, 'X', Item.LEATHER);
        this.registerShaped(new ItemStack(Item.GOLDEN_APPLE, 1, 0), "###", "#X#", "###", '#', Item.GOLD_INGOT, 'X', Item.APPLE);
        this.registerShaped(new ItemStack(Item.GOLDEN_APPLE, 1, 1), "###", "#X#", "###", '#', Block.GOLD_BLOCK, 'X', Item.APPLE);
        this.registerShaped(new ItemStack(Item.GOLDEN_CARROT, 1, 0), "###", "#X#", "###", '#', Item.GOLD_NUGGET, 'X', Item.CARROT);
        this.registerShaped(new ItemStack(Item.SPECKLED_MELON, 1), "###", "#X#", "###", '#', Item.GOLD_NUGGET, 'X', Item.MELON);
        this.registerShaped(new ItemStack(Block.LEVER, 1), "X", "#", '#', Block.COBBLESTONE, 'X', Item.STICK);
        this.registerShaped(new ItemStack(Block.TRIPWIRE_HOOK, 2), "I", "S", "#", '#', Block.PLANKS, 'S', Item.STICK, 'I', Item.IRON_INGOT);
        this.registerShaped(new ItemStack(Block.REDSTONE_TORCH, 1), "X", "#", '#', Item.STICK, 'X', Item.REDSTONE);
        this.registerShaped(new ItemStack(Item.REPEATER, 1), "#X#", "III", '#', Block.REDSTONE_TORCH, 'X', Item.REDSTONE, 'I', Block.STONE);
        this.registerShaped(new ItemStack(Item.COMPARATOR, 1), " # ", "#X#", "III", '#', Block.REDSTONE_TORCH, 'X', Item.QUARTZ, 'I', Block.STONE);
        this.registerShaped(new ItemStack(Item.CLOCK, 1), " # ", "#X#", " # ", '#', Item.GOLD_INGOT, 'X', Item.REDSTONE);
        this.registerShaped(new ItemStack(Item.COMPASS, 1), " # ", "#X#", " # ", '#', Item.IRON_INGOT, 'X', Item.REDSTONE);
        this.registerShaped(new ItemStack(Item.EMPTY_MAP, 1), "###", "#X#", "###", '#', Item.PAPER, 'X', Item.COMPASS);
        this.registerShaped(new ItemStack(Block.STONE_BUTTON, 1), "#", '#', Block.STONE);
        this.registerShaped(new ItemStack(Block.WOODEN_BUTTON, 1), "#", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Block.STONE_PRESSURE_PLATE, 1), "##", '#', Block.STONE);
        this.registerShaped(new ItemStack(Block.WOODEN_PRESSURE_PLATE, 1), "##", '#', Block.PLANKS);
        this.registerShaped(new ItemStack(Block.HEAVY_WEIGHTED_PRESSURE_PLATE, 1), "##", '#', Item.IRON_INGOT);
        this.registerShaped(new ItemStack(Block.LIGHT_WEIGHTED_PRESSURE_PLATE, 1), "##", '#', Item.GOLD_INGOT);
        this.registerShaped(new ItemStack(Block.DISPENSER, 1), "###", "#X#", "#R#", '#', Block.COBBLESTONE, 'X', Item.BOW, 'R', Item.REDSTONE);
        this.registerShaped(new ItemStack(Block.DROPPER, 1), "###", "# #", "#R#", '#', Block.COBBLESTONE, 'R', Item.REDSTONE);
        this.registerShaped(
            new ItemStack(Block.PISTON, 1), "TTT", "#X#", "#R#", '#', Block.COBBLESTONE, 'X', Item.IRON_INGOT, 'R', Item.REDSTONE, 'T', Block.PLANKS
        );
        this.registerShaped(new ItemStack(Block.STICKY_PISTON, 1), "S", "P", 'S', Item.SLIMEBALL, 'P', Block.PISTON);
        this.registerShaped(new ItemStack(Item.BED, 1), "###", "XXX", '#', Block.WOOL, 'X', Block.PLANKS);
        this.registerShaped(new ItemStack(Block.ENCHANTING_TABLE, 1), " B ", "D#D", "###", '#', Block.OBSIDIAN, 'B', Item.BOOK, 'D', Item.DIAMOND);
        this.registerShaped(new ItemStack(Block.ANVIL, 1), "III", " i ", "iii", 'I', Block.IRON_BLOCK, 'i', Item.IRON_INGOT);
        this.registerShapeless(new ItemStack(Item.EYE_OF_ENDER, 1), Item.ENDER_PEARL, Item.BLAZE_POWDER);
        this.registerShapeless(new ItemStack(Item.FIRE_CHARGE, 3), Item.GUNPOWDER, Item.BLAZE_POWDER, Item.COAL);
        this.registerShapeless(new ItemStack(Item.FIRE_CHARGE, 3), Item.GUNPOWDER, Item.BLAZE_POWDER, new ItemStack(Item.COAL, 1, 1));
        this.registerShaped(new ItemStack(Block.DAYLIGHT_DETECTOR), "GGG", "QQQ", "WWW", 'G', Block.GLASS, 'Q', Item.QUARTZ, 'W', Block.WOODEN_SLAB);
        this.registerShaped(new ItemStack(Block.HOPPER), "I I", "ICI", " I ", 'I', Item.IRON_INGOT, 'C', Block.CHEST);
        Collections.sort(this.recipes, new CraftingManager__57536588(this));
        System.out.println(this.recipes.size() + " recipes");
    }

    ShapedRecipe registerShaped(ItemStack var1, Object... var2) {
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

        ShapedRecipe var17 = new ShapedRecipe(var5, var6, var14, var1);
        this.recipes.add(var17);
        return var17;
    }

    void registerShapeless(ItemStack var1, Object... var2) {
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

        this.recipes.add(new ShapelessRecipe(var1, var3));
    }

    public ItemStack getResult(CraftingInventory var1, World var2) {
        int var3 = 0;
        ItemStack var4 = null;
        ItemStack var5 = null;

        for (int var6 = 0; var6 < var1.getSize(); var6++) {
            ItemStack var7 = var1.getItem(var6);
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

        if (var3 == 2 && var4.id == var5.id && var4.size == 1 && var5.size == 1 && Item.BY_ID[var4.id].isDamageable()) {
            Item var12 = Item.BY_ID[var4.id];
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
                Recipe var13 = (Recipe)this.recipes.get(var11);
                if (var13.matches(var1, var2)) {
                    return var13.getResult(var1);
                }
            }

            return null;
        }
    }

    public List getRecipes() {
        return this.recipes;
    }
}

