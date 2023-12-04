package net.minecraft.client.color.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class ItemColors {
    private static final int DEFAULT = -1;
    private final IdMapper<ItemColor> itemColors = new IdMapper<>(32);

    public static ItemColors createDefault(BlockColors colors) {
        ItemColors itemColors = new ItemColors();
        itemColors.register(
            (stack, tintIndex) -> tintIndex > 0 ? -1 : ((DyeableLeatherItem)stack.getItem()).getColor(stack),
            Items.LEATHER_HELMET,
            Items.LEATHER_CHESTPLATE,
            Items.LEATHER_LEGGINGS,
            Items.LEATHER_BOOTS,
            Items.LEATHER_HORSE_ARMOR
        );
        itemColors.register((stack, tintIndex) -> GrassColor.get(0.5, 1.0), Blocks.TALL_GRASS, Blocks.LARGE_FERN);
        itemColors.register((stack, tintIndex) -> {
            if (tintIndex != 1) {
                return -1;
            }

            CompoundTag compoundTag = stack.getTagElement("Explosion");
            int[] is = compoundTag != null && compoundTag.contains("Colors", 11) ? compoundTag.getIntArray("Colors") : null;
            if (is != null && is.length != 0) {
                if (is.length == 1) {
                    return is[0];
                }

                int i = 0;
                int j = 0;
                int k = 0;

                for (int l : is) {
                    i += (l & 0xFF0000) >> 16;
                    j += (l & 0xFF00) >> 8;
                    k += (l & 0xFF) >> 0;
                }

                i /= is.length;
                j /= is.length;
                k /= is.length;
                return i << 16 | j << 8 | k;
            } else {
                return 9079434;
            }
        }, Items.FIREWORK_STAR);
        itemColors.register((stack, tintIndex) -> tintIndex > 0 ? -1 : PotionUtils.getColor(stack), Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

        for (SpawnEggItem spawnEggItem : SpawnEggItem.eggs()) {
            itemColors.register((stack, tintIndex) -> spawnEggItem.getColor(tintIndex), spawnEggItem);
        }

        itemColors.register(
            (stack, tintIndex) -> {
                BlockState blockState = ((BlockItem)stack.getItem()).getBlock().defaultBlockState();
                return colors.getColor(blockState, null, null, tintIndex);
            },
            Blocks.GRASS_BLOCK,
            Blocks.SHORT_GRASS,
            Blocks.FERN,
            Blocks.VINE,
            Blocks.OAK_LEAVES,
            Blocks.SPRUCE_LEAVES,
            Blocks.BIRCH_LEAVES,
            Blocks.JUNGLE_LEAVES,
            Blocks.ACACIA_LEAVES,
            Blocks.DARK_OAK_LEAVES,
            Blocks.LILY_PAD
        );
        itemColors.register((stack, tintIndex) -> FoliageColor.getMangroveColor(), Blocks.MANGROVE_LEAVES);
        itemColors.register((stack, tintIndex) -> tintIndex == 0 ? PotionUtils.getColor(stack) : -1, Items.TIPPED_ARROW);
        itemColors.register((itemStack, i) -> i == 0 ? -1 : MapItem.getColor(itemStack), Items.FILLED_MAP);
        return itemColors;
    }

    public int getColor(ItemStack stack, int tintIndex) {
        ItemColor itemColor = this.itemColors.byId(BuiltInRegistries.ITEM.getId(stack.getItem()));
        return itemColor == null ? -1 : itemColor.getColor(stack, tintIndex);
    }

    public void register(ItemColor itemColor, ItemLike... items) {
        for (ItemLike itemLike : items) {
            this.itemColors.addMapping(itemColor, Item.getId(itemLike.asItem()));
        }
    }
}

