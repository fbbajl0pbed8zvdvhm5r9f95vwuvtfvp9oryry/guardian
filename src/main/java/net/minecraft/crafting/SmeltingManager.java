package net.minecraft.crafting;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SmeltingManager {
    private static final SmeltingManager INSTANCE = new SmeltingManager();
    private Map recipes = new HashMap();
    private Map xpResults = new HashMap();

    public static final SmeltingManager getInstance() {
        return INSTANCE;
    }

    private SmeltingManager() {
        this.register(Block.IRON_ORE.id, new ItemStack(Item.IRON_INGOT), 0.7F);
        this.register(Block.GOLD_ORE.id, new ItemStack(Item.GOLD_INGOT), 1.0F);
        this.register(Block.DIAMOND_ORE.id, new ItemStack(Item.DIAMOND), 1.0F);
        this.register(Block.SAND.id, new ItemStack(Block.GLASS), 0.1F);
        this.register(Item.PORKCHOP.id, new ItemStack(Item.COOKED_PORKCHOP), 0.35F);
        this.register(Item.BEEF.id, new ItemStack(Item.COOKED_BEEF), 0.35F);
        this.register(Item.CHICKEN.id, new ItemStack(Item.COOKED_CHICKEN), 0.35F);
        this.register(Item.FISH.id, new ItemStack(Item.COOKED_FISH), 0.35F);
        this.register(Block.COBBLESTONE.id, new ItemStack(Block.STONE), 0.1F);
        this.register(Item.CLAY.id, new ItemStack(Item.BRICK), 0.3F);
        this.register(Block.CLAY.id, new ItemStack(Block.HARDENED_CLAY), 0.35F);
        this.register(Block.CACTUS.id, new ItemStack(Item.DYE, 1, 2), 0.2F);
        this.register(Block.LOG.id, new ItemStack(Item.COAL, 1, 1), 0.15F);
        this.register(Block.EMERALD_ORE.id, new ItemStack(Item.EMERALD), 1.0F);
        this.register(Item.POTATO.id, new ItemStack(Item.BAKED_POTATO), 0.35F);
        this.register(Block.NETHERRACK.id, new ItemStack(Item.NETHERBRICK), 0.1F);
        this.register(Block.COAL_ORE.id, new ItemStack(Item.COAL), 0.1F);
        this.register(Block.REDSTONE_ORE.id, new ItemStack(Item.REDSTONE), 0.7F);
        this.register(Block.LAPIS_ORE.id, new ItemStack(Item.DYE, 1, 4), 0.2F);
        this.register(Block.QUARTZ_ORE.id, new ItemStack(Item.QUARTZ), 0.2F);
    }

    public void register(int var1, ItemStack var2, float var3) {
        this.recipes.put(var1, var2);
        this.xpResults.put(var2.id, var3);
    }

    public ItemStack getResult(int var1) {
        return (ItemStack)this.recipes.get(var1);
    }

    public Map getRecipes() {
        return this.recipes;
    }

    public float getXp(int var1) {
        return this.xpResults.containsKey(var1) ? (Float)this.xpResults.get(var1) : 0.0F;
    }
}

