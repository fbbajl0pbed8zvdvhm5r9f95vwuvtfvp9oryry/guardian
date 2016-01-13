package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entities;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FireworksChargeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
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
                return i > 0 ? -1 : BannerItem.getBaseColor(itemStack).getMapColor().color;
            }
        }, Items.BANNER, Items.SHIELD);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                DoublePlantBlock.Variant variant = DoublePlantBlock.Variant.byId(itemStack.getMetadata());
                return variant != DoublePlantBlock.Variant.GRASS && variant != DoublePlantBlock.Variant.FERN ? -1 : GrassColors.getColor(0.5, 1.0);
            }
        }, Blocks.DOUBLE_PLANT);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                if (i != 1) {
                    return -1;
                }

                NbtElement nbtElement = FireworksChargeItem.getExplosionNbt(itemStack, "Colors");
                if (!(nbtElement instanceof NbtIntArray)) {
                    return 9079434;
                }

                int[] is = ((NbtIntArray)nbtElement).getIntArray();
                if (is.length == 1) {
                    return is[0];
                }

                int j = 0;
                int k = 0;
                int l = 0;
                int m = 0;

                for (int n = is.length; m < n; m++) {
                    int o = is[m];
                    j += (o & 0xFF0000) >> 16;
                    k += (o & 0xFF00) >> 8;
                    l += (o & 0xFF) >> 0;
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
                return i > 0 ? -1 : PotionUtils.getColor(PotionUtils.getPotionEffects(itemStack));
            }
        }, Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                Entities.SpawnEggData spawnEggData = Entities.SPAWN_EGG_DATA.get(SpawnEggItem.readTypeFromNbt(itemStack));
                if (spawnEggData == null) {
                    return -1;
                } else {
                    return i == 0 ? spawnEggData.baseColor : spawnEggData.spotsColor;
                }
            }
        }, Items.SPAWN_EGG);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                BlockState blockState = ((BlockItem)itemStack.getItem()).getBlock().getStateFromMetadata(itemStack.getMetadata());
                return blockColors.get(blockState, null, null, i);
            }
        }, Blocks.GRASS, Blocks.TALLGRASS, Blocks.VINE, Blocks.LEAVES, Blocks.LEAVES2, Blocks.LILY_PAD);
        itemColors.register(new ItemColor() {
            @Override
            public int getColor(ItemStack itemStack, int i) {
                return i == 0 ? PotionUtils.getColor(PotionUtils.getPotionEffects(itemStack)) : -1;
            }
        }, Items.TIPPED_ARROW);
        return itemColors;
    }

    public int get(ItemStack itemStack, int i) {
        ItemColor itemColor = this.registry.get(Item.REGISTRY.getId(itemStack.getItem()));
        return itemColor == null ? -1 : itemColor.getColor(itemStack, i);
    }

    public void register(ItemColor itemColor, Block... blocks) {
        int i = 0;

        for (int j = blocks.length; i < j; i++) {
            this.registry.put(itemColor, Item.getId(Item.byBlock(blocks[i])));
        }
    }

    public void register(ItemColor itemColor, Item... items) {
        int i = 0;

        for (int j = items.length; i < j; i++) {
            this.registry.put(itemColor, Item.getId(items[i]));
        }
    }
}

