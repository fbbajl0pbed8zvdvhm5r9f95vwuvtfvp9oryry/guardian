package net.minecraft.recipe;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SmeltingRecipeRegistry {
    private static final SmeltingRecipeRegistry INSTANCE = new SmeltingRecipeRegistry();
    private Map ORIGINAL_PRODUCT_MAP = new HashMap();
    private Map PRODUCT_XP_MAP = new HashMap();

    public static final SmeltingRecipeRegistry getInstance() {
        return INSTANCE;
    }

    private SmeltingRecipeRegistry() {
        this.method_3488(Block.IRON_ORE.id, new ItemStack(Item.IRON_INGOT), 0.7F);
        this.method_3488(Block.GOLD_ORE.id, new ItemStack(Item.GOLD_INGOT), 1.0F);
        this.method_3488(Block.DIAMOND_ORE.id, new ItemStack(Item.DIAMOND), 1.0F);
        this.method_3488(Block.SAND_BLOCK.id, new ItemStack(Block.GLASS_BLOCK), 0.1F);
        this.method_3488(Item.PORKCHOP.id, new ItemStack(Item.COOKED_PORKCHOP), 0.35F);
        this.method_3488(Item.MEAT.id, new ItemStack(Item.STEAK), 0.35F);
        this.method_3488(Item.CHICKEN.id, new ItemStack(Item.CHICKEN_COOKED), 0.35F);
        this.method_3488(Item.FISH.id, new ItemStack(Item.FISH_COOKED), 0.35F);
        this.method_3488(Block.STONE_BRICKS.id, new ItemStack(Block.STONE_BLOCK), 0.1F);
        this.method_3488(Item.CLAY.id, new ItemStack(Item.BRICK), 0.3F);
        this.method_3488(Block.CLAY.id, new ItemStack(Block.HARDENED_CLAY), 0.35F);
        this.method_3488(Block.CACTUS.id, new ItemStack(Item.DYES, 1, 2), 0.2F);
        this.method_3488(Block.LOG.id, new ItemStack(Item.COAL, 1, 1), 0.15F);
        this.method_3488(Block.EMERALD_ORE.id, new ItemStack(Item.EMERALD), 1.0F);
        this.method_3488(Item.POTATO.id, new ItemStack(Item.BAKED_POTATO), 0.35F);
        this.method_3488(Block.NETHERRACK.id, new ItemStack(Item.NETHER_BRICK), 0.1F);
        this.method_3488(Block.COAL_ORE.id, new ItemStack(Item.COAL), 0.1F);
        this.method_3488(Block.REDSTONE_ORE.id, new ItemStack(Item.REDSTONE), 0.7F);
        this.method_3488(Block.LAPIS_ORE.id, new ItemStack(Item.DYES, 1, 4), 0.2F);
        this.method_3488(Block.NETHER_QUARTZ_ORE.id, new ItemStack(Item.NETHER_QUARTZ), 0.2F);
    }

    public void method_3488(int var1, ItemStack var2, float var3) {
        this.ORIGINAL_PRODUCT_MAP.put(var1, var2);
        this.PRODUCT_XP_MAP.put(var2.id, var3);
    }

    public ItemStack method_3490(int var1) {
        return (ItemStack)this.ORIGINAL_PRODUCT_MAP.get(var1);
    }

    public Map getRecipeMap() {
        return this.ORIGINAL_PRODUCT_MAP;
    }

    public float method_3491(int var1) {
        return this.PRODUCT_XP_MAP.containsKey(var1) ? (Float)this.PRODUCT_XP_MAP.get(var1) : 0.0F;
    }
}

