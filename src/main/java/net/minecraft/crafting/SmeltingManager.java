package net.minecraft.crafting;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StonebrickBlock;
import net.minecraft.item.DyeColor;
import net.minecraft.item.FishItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class SmeltingManager {
    private static final SmeltingManager INSTANCE = new SmeltingManager();
    private final Map<ItemStack, ItemStack> recipes = Maps.newHashMap();
    private final Map<ItemStack, Float> xpResults = Maps.newHashMap();

    public static SmeltingManager getInstance() {
        return INSTANCE;
    }

    private SmeltingManager() {
        this.register(Blocks.IRON_ORE, new ItemStack(Items.IRON_INGOT), 0.7F);
        this.register(Blocks.GOLD_ORE, new ItemStack(Items.GOLD_INGOT), 1.0F);
        this.register(Blocks.DIAMOND_ORE, new ItemStack(Items.DIAMOND), 1.0F);
        this.register(Blocks.SAND, new ItemStack(Blocks.GLASS), 0.1F);
        this.register(Items.PORKCHOP, new ItemStack(Items.COOKED_PORKCHOP), 0.35F);
        this.register(Items.BEEF, new ItemStack(Items.COOKED_BEEF), 0.35F);
        this.register(Items.CHICKEN, new ItemStack(Items.COOKED_CHICKEN), 0.35F);
        this.register(Items.RABBIT, new ItemStack(Items.COOKED_RABBIT), 0.35F);
        this.register(Items.MUTTON, new ItemStack(Items.COOKED_MUTTON), 0.35F);
        this.register(Blocks.COBBLESTONE, new ItemStack(Blocks.STONE), 0.1F);
        this.register(
            new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.DEFAULT_ID), new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.CRACKED_ID), 0.1F
        );
        this.register(Items.CLAY_BALL, new ItemStack(Items.BRICK), 0.3F);
        this.register(Blocks.CLAY, new ItemStack(Blocks.HARDENED_CLAY), 0.35F);
        this.register(Blocks.CACTUS, new ItemStack(Items.DYE, 1, DyeColor.GREEN.getMetadata()), 0.2F);
        this.register(Blocks.LOG, new ItemStack(Items.COAL, 1, 1), 0.15F);
        this.register(Blocks.LOG2, new ItemStack(Items.COAL, 1, 1), 0.15F);
        this.register(Blocks.EMERALD_ORE, new ItemStack(Items.EMERALD), 1.0F);
        this.register(Items.POTATO, new ItemStack(Items.BAKED_POTATO), 0.35F);
        this.register(Blocks.NETHERRACK, new ItemStack(Items.NETHERBRICK), 0.1F);
        this.register(new ItemStack(Blocks.SPONGE, 1, 1), new ItemStack(Blocks.SPONGE, 1, 0), 0.15F);
        this.register(Items.CHORUS_FRUIT, new ItemStack(Items.CHORUS_FRUIT_POPPED), 0.1F);

        for (FishItem.Type type : FishItem.Type.values()) {
            if (type.canBeCooked()) {
                this.register(new ItemStack(Items.FISH, 1, type.getId()), new ItemStack(Items.COOKED_FISH, 1, type.getId()), 0.35F);
            }
        }

        this.register(Blocks.COAL_ORE, new ItemStack(Items.COAL), 0.1F);
        this.register(Blocks.REDSTONE_ORE, new ItemStack(Items.REDSTONE), 0.7F);
        this.register(Blocks.LAPIS_ORE, new ItemStack(Items.DYE, 1, DyeColor.BLUE.getMetadata()), 0.2F);
        this.register(Blocks.QUARTZ_ORE, new ItemStack(Items.QUARTZ), 0.2F);
        this.register(Items.CHAINMAIL_HELMET, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.CHAINMAIL_CHESTPLATE, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.CHAINMAIL_LEGGINGS, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.CHAINMAIL_BOOTS, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_PICKAXE, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_SHOVEL, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_AXE, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_HOE, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_SWORD, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_HELMET, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_CHESTPLATE, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_LEGGINGS, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_BOOTS, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.IRON_HORSE_ARMOR, new ItemStack(Items.IRON_NUGGET), 0.1F);
        this.register(Items.GOLDEN_PICKAXE, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_SHOVEL, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_AXE, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_HOE, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_SWORD, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_HELMET, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_CHESTPLATE, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_LEGGINGS, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_BOOTS, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(Items.GOLDEN_HORSE_ARMOR, new ItemStack(Items.GOLD_NUGGET), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.WHITE.getId()), new ItemStack(Blocks.WHITE_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.ORANGE.getId()), new ItemStack(Blocks.ORANGE_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.MAGENTA.getId()), new ItemStack(Blocks.MAGENTA_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.LIGHT_BLUE.getId()), new ItemStack(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.YELLOW.getId()), new ItemStack(Blocks.YELLOW_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.LIME.getId()), new ItemStack(Blocks.LIME_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.PINK.getId()), new ItemStack(Blocks.PINK_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.GRAY.getId()), new ItemStack(Blocks.GRAY_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.SILVER.getId()), new ItemStack(Blocks.SILVER_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.CYAN.getId()), new ItemStack(Blocks.CYAN_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.PURPLE.getId()), new ItemStack(Blocks.PURPLE_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.BLUE.getId()), new ItemStack(Blocks.BLUE_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.BROWN.getId()), new ItemStack(Blocks.BROWN_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.GREEN.getId()), new ItemStack(Blocks.GREEN_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.RED.getId()), new ItemStack(Blocks.RED_GLAZED_TERRACOTTA), 0.1F);
        this.register(new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, DyeColor.BLACK.getId()), new ItemStack(Blocks.BLACK_GLAZED_TERRACOTTA), 0.1F);
    }

    public void register(Block block, ItemStack itemStack, float f) {
        this.register(Item.byBlock(block), itemStack, f);
    }

    public void register(Item item, ItemStack itemStack, float f) {
        this.register(new ItemStack(item, 1, 32767), itemStack, f);
    }

    public void register(ItemStack itemStack, ItemStack itemStack2, float f) {
        this.recipes.put(itemStack, itemStack2);
        this.xpResults.put(itemStack2, f);
    }

    public ItemStack getResult(ItemStack itemStack) {
        for (Entry<ItemStack, ItemStack> entry : this.recipes.entrySet()) {
            if (this.matchesInput(itemStack, entry.getKey())) {
                return entry.getValue();
            }
        }

        return ItemStack.EMPTY;
    }

    private boolean matchesInput(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack2.getItem() == itemStack.getItem() && (itemStack2.getMetadata() == 32767 || itemStack2.getMetadata() == itemStack.getMetadata());
    }

    public Map<ItemStack, ItemStack> getRecipes() {
        return this.recipes;
    }

    public float getXp(ItemStack itemStack) {
        for (Entry<ItemStack, Float> entry : this.xpResults.entrySet()) {
            if (this.matchesInput(itemStack, entry.getKey())) {
                return entry.getValue();
            }
        }

        return 0.0F;
    }
}

