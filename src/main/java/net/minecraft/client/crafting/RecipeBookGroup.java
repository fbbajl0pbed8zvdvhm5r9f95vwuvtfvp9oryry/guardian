package net.minecraft.client.crafting;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public enum RecipeBookGroup {
    SEARCH(Collections.singletonList(new ItemStack(Items.COMPASS))),
    BUILDING_BLOCKS(Collections.singletonList(new ItemStack(Item.byBlock(Blocks.BRICKS)))),
    REDSTONE(Collections.singletonList(new ItemStack(Items.REDSTONE))),
    EQUIPMENT(Arrays.asList(new ItemStack(Items.IRON_AXE), new ItemStack(Items.GOLDEN_SWORD))),
    MISC(Arrays.asList(new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.APPLE))),
    FURNACE_SEARCH(Collections.singletonList(new ItemStack(Items.COMPASS))),
    FURNACE_FOOD(Collections.singletonList(new ItemStack(Items.PORKCHOP))),
    FURNACE_BLOCKS(Collections.singletonList(new ItemStack(Blocks.STONE))),
    FURNACE_MISC(Collections.singletonList(new ItemStack(Items.APPLE)));

    private List<ItemStack> icons;

    RecipeBookGroup(List<ItemStack> list) {
        this.icons = list;
    }

    public List<ItemStack> getIcons() {
        return this.icons;
    }
}

