package net.minecraft.client.crafting;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public enum RecipeBookGroup {
    SEARCH(new ItemStack(Items.COMPASS)),
    BUILDING_BLOCKS(new ItemStack(Blocks.BRICKS)),
    REDSTONE(new ItemStack(Items.REDSTONE)),
    EQUIPMENT(new ItemStack(Items.IRON_AXE), new ItemStack(Items.GOLDEN_SWORD)),
    MISC(new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.APPLE)),
    FURNACE_SEARCH(new ItemStack(Items.COMPASS)),
    FURNACE_FOOD(new ItemStack(Items.PORKCHOP)),
    FURNACE_BLOCKS(new ItemStack(Blocks.STONE)),
    FURNACE_MISC(new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.EMERALD)),
    f_3855748(new ItemStack(Items.COMPASS)),
    f_1399794(new ItemStack(Blocks.REDSTONE_ORE)),
    f_8326630(new ItemStack(Items.IRON_SHOVEL), new ItemStack(Items.GOLDEN_LEGGINGS)),
    f_3179933(new ItemStack(Items.COMPASS)),
    f_7171159(new ItemStack(Items.PORKCHOP)),
    f_4974657(new ItemStack(Items.CHISELED_STONE_BRICKS)),
    f_8195303(new ItemStack(Items.PORKCHOP));

    private final List<ItemStack> icons;

    RecipeBookGroup(ItemStack... itemStacks) {
        this.icons = ImmutableList.copyOf(itemStacks);
    }

    public List<ItemStack> getIcons() {
        return this.icons;
    }
}

