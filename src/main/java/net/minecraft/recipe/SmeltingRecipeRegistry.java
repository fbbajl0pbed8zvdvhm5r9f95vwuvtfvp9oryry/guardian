package net.minecraft.recipe;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneBrickBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;
import net.minecraft.util.FishType;

public class SmeltingRecipeRegistry {
    private static final SmeltingRecipeRegistry INSTANCE = new SmeltingRecipeRegistry();
    private Map ORIGINAL_PRODUCT_MAP = Maps.newHashMap();
    private Map PRODUCT_XP_MAP = Maps.newHashMap();

    public static SmeltingRecipeRegistry getInstance() {
        return INSTANCE;
    }

    private SmeltingRecipeRegistry() {
        this.addBlock(Blocks.IRON_ORE, new ItemStack(Items.IRON_INGOT), 0.7F);
        this.addBlock(Blocks.GOLD_ORE, new ItemStack(Items.GOLD_INGOT), 1.0F);
        this.addBlock(Blocks.DIAMOND_ORE, new ItemStack(Items.DIAMOND), 1.0F);
        this.addBlock(Blocks.SAND, new ItemStack(Blocks.GLASS), 0.1F);
        this.addItem(Items.RAW_PORKCHOP, new ItemStack(Items.COOKED_PORKCHOP), 0.35F);
        this.addItem(Items.BEEF, new ItemStack(Items.COOKED_BEEF), 0.35F);
        this.addItem(Items.CHICKEN, new ItemStack(Items.COOKED_CHICKEN), 0.35F);
        this.addItem(Items.RAW_RABBIT, new ItemStack(Items.COOKED_RABBIT), 0.35F);
        this.addItem(Items.MUTTON, new ItemStack(Items.COOKED_MUTTON), 0.35F);
        this.addBlock(Blocks.COBBLESTONE, new ItemStack(Blocks.STONE), 0.1F);
        this.addItemStack(
            new ItemStack(Blocks.STONE_BRICKS, 1, StoneBrickBlock.DEFAULT_ID), new ItemStack(Blocks.STONE_BRICKS, 1, StoneBrickBlock.CRACKED_ID), 0.1F
        );
        this.addItem(Items.CLAY_BALL, new ItemStack(Items.BRICK), 0.3F);
        this.addBlock(Blocks.CLAY, new ItemStack(Blocks.TERRACOTTA), 0.35F);
        this.addBlock(Blocks.CACTUS, new ItemStack(Items.DYE, 1, DyeColor.GREEN.getSwappedId()), 0.2F);
        this.addBlock(Blocks.LOG, new ItemStack(Items.COAL, 1, 1), 0.15F);
        this.addBlock(Blocks.LOG2, new ItemStack(Items.COAL, 1, 1), 0.15F);
        this.addBlock(Blocks.EMERALD_ORE, new ItemStack(Items.EMERALD), 1.0F);
        this.addItem(Items.POTATO, new ItemStack(Items.BAKED_POTATO), 0.35F);
        this.addBlock(Blocks.NETHERRACK, new ItemStack(Items.NETHERBRICK), 0.1F);
        this.addItemStack(new ItemStack(Blocks.SPONGE, 1, 1), new ItemStack(Blocks.SPONGE, 1, 0), 0.15F);

        for (FishType var4 : FishType.values()) {
            if (var4.method_6359()) {
                this.addItemStack(new ItemStack(Items.RAW_FISH, 1, var4.getMeta()), new ItemStack(Items.COOKED_FISH, 1, var4.getMeta()), 0.35F);
            }
        }

        this.addBlock(Blocks.COAL_ORE, new ItemStack(Items.COAL), 0.1F);
        this.addBlock(Blocks.REDSTONE_ORE, new ItemStack(Items.REDSTONE), 0.7F);
        this.addBlock(Blocks.LAPIS_LAZULI_ORE, new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()), 0.2F);
        this.addBlock(Blocks.NETHER_QUARTZ_ORE, new ItemStack(Items.QUARTZ), 0.2F);
    }

    public void addBlock(Block var1, ItemStack var2, float var3) {
        this.addItem(Item.fromBlock(var1), var2, var3);
    }

    public void addItem(Item var1, ItemStack var2, float var3) {
        this.addItemStack(new ItemStack(var1, 1, 32767), var2, var3);
    }

    public void addItemStack(ItemStack var1, ItemStack var2, float var3) {
        this.ORIGINAL_PRODUCT_MAP.put(var1, var2);
        this.PRODUCT_XP_MAP.put(var2, var3);
    }

    public ItemStack getResult(ItemStack var1) {
        for (Entry var3 : this.ORIGINAL_PRODUCT_MAP.entrySet()) {
            if (this.stackEquals(var1, (ItemStack)var3.getKey())) {
                return (ItemStack)var3.getValue();
            }
        }

        return null;
    }

    private boolean stackEquals(ItemStack var1, ItemStack var2) {
        return var2.getItem() == var1.getItem() && (var2.getData() == 32767 || var2.getData() == var1.getData());
    }

    public Map getRecipeMap() {
        return this.ORIGINAL_PRODUCT_MAP;
    }

    public float getXp(ItemStack var1) {
        for (Entry var3 : this.PRODUCT_XP_MAP.entrySet()) {
            if (this.stackEquals(var1, (ItemStack)var3.getKey())) {
                return (Float)var3.getValue();
            }
        }

        return 0.0F;
    }
}

