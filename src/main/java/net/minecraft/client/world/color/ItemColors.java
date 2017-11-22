package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.Id2ObjectBiMap;

@Environment(EnvType.CLIENT)
public class ItemColors {
    private final Id2ObjectBiMap<ItemColor> registry = new Id2ObjectBiMap<>(32);

    public static ItemColors create(final BlockColors blockColors) {
        ItemColors itemColors = new ItemColors();
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                return i > 0 ? -1 : ((ArmorItem)itemStack.getItem()).getColor(itemStack);
            }
        }, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                return GrassColors.getColor(0.5, 1.0);
            }
        }, Blocks.TALL_GRASS, Blocks.LARGE_FERN);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                if (i != 1) {
                    return -1;
                }

                NbtCompound nbtCompound = itemStack.getNbt("Explosion");
                int[] is = nbtCompound != null && nbtCompound.contains("Colors", 11) ? nbtCompound.getIntArray("Colors") : null;
                if (is == null) {
                    return 9079434;
                }

                if (is.length == 1) {
                    return is[0];
                }

                int j = 0;
                int k = 0;
                int l = 0;

                for (int m : is) {
                    j += (m & 0xFF0000) >> 16;
                    k += (m & 0xFF00) >> 8;
                    l += (m & 0xFF) >> 0;
                }

                j /= is.length;
                k /= is.length;
                l /= is.length;
                return j << 16 | k << 8 | l;
            }
        }, Items.FIREWORKS_CHARGE);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                return i > 0 ? -1 : PotionUtils.getColor(itemStack);
            }
        }, Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

        for (SpawnEggItem spawnEggItem : SpawnEggItem.getAll()) {
            itemColors.register((itemStack, i) -> spawnEggItem.getColor(i), spawnEggItem);
        }

        itemColors.register(
            new ItemColor() {
                @Override
                public int getColor(ItemStack itemStack, int i) {
                    BlockState blockState = ((BlockItem)itemStack.getItem()).getBlock().defaultState();
                    return blockColors.get(blockState, null, null, i);
                }
            },
            Blocks.GRASS_BLOCK,
            Blocks.GRASS,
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
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                return i == 0 ? PotionUtils.getColor(itemStack) : -1;
            }
        }, Items.TIPPED_ARROW);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                return i == 0 ? -1 : FilledMapItem.getColor(itemStack);
            }
        }, Items.FILLED_MAP);
        return itemColors;
    }

    public int get(ItemStack itemStack, int i) {
        ItemColor itemColor = this.registry.get(Item.REGISTRY.getId(itemStack.getItem()));
        return itemColor == null ? -1 : itemColor.getColor(itemStack, i);
    }

    public void register(ItemColor itemColor, Block... blocks) {
        for (Block block : blocks) {
            this.registry.put(itemColor, Item.getId(Item.byBlock(block)));
        }
    }

    public void register(ItemColor itemColor, Item... items) {
        for (Item item : items) {
            this.registry.put(itemColor, Item.getId(item));
        }
    }
}

