package net.minecraft.data.tag;

import com.google.common.collect.Lists;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.data.DataGenerator;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemTagsProvider extends TagsProvider<Item> {
    private static final Logger LOGGER = LogManager.getLogger();

    public ItemTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, Registry.ITEM);
    }

    @Override
    protected void addTags() {
        this.copy(BlockTags.WOOL, ItemTags.WOOL);
        this.copy(BlockTags.PLANKS, ItemTags.PLANKS);
        this.copy(BlockTags.STONE_BRICKS, ItemTags.STONE_BRICKS);
        this.copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        this.copy(BlockTags.BUTTONS, ItemTags.BUTTONS);
        this.copy(BlockTags.CARPETS, ItemTags.CARPETS);
        this.copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        this.copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        this.copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        this.copy(BlockTags.f_4833841, ItemTags.f_8353655);
        this.copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
        this.copy(BlockTags.DOORS, ItemTags.DOORS);
        this.copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        this.copy(BlockTags.OAK_LOGS, ItemTags.OAK_LOGS);
        this.copy(BlockTags.DARK_OAK_LOGS, ItemTags.DARK_OAK_LOGS);
        this.copy(BlockTags.BIRCH_LOGS, ItemTags.BIRCH_LOGS);
        this.copy(BlockTags.ACACIA_LOGS, ItemTags.ACACIA_LOGS);
        this.copy(BlockTags.SPRUCE_LOGS, ItemTags.SPRUCE_LOGS);
        this.copy(BlockTags.JUNGLE_LOGS, ItemTags.JUNGLE_LOGS);
        this.copy(BlockTags.LOGS, ItemTags.LOGS);
        this.copy(BlockTags.SAND, ItemTags.SAND);
        this.copy(BlockTags.SLABS, ItemTags.SLABS);
        this.copy(BlockTags.f_7578940, ItemTags.f_0585184);
        this.copy(BlockTags.STAIRS, ItemTags.STAIRS);
        this.copy(BlockTags.ANVIL, ItemTags.ANVIL);
        this.copy(BlockTags.RAILS, ItemTags.RAILS);
        this.copy(BlockTags.LEAVES, ItemTags.LEAVES);
        this.copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
        this.copy(BlockTags.TRAPDOORS, ItemTags.TRAPDOORS);
        this.copy(BlockTags.f_3017628, ItemTags.f_2147526);
        this.copy(BlockTags.f_9902330, ItemTags.f_8324223);
        this.copy(BlockTags.f_1995398, ItemTags.f_4985373);
        this.getBuilder(ItemTags.BANNERS)
            .add(
                Items.WHITE_BANNER,
                Items.ORANGE_BANNER,
                Items.MAGENTA_BANNER,
                Items.LIGHT_BLUE_BANNER,
                Items.YELLOW_BANNER,
                Items.LIME_BANNER,
                Items.PINK_BANNER,
                Items.GRAY_BANNER,
                Items.LIGHT_GRAY_BANNER,
                Items.CYAN_BANNER,
                Items.PURPLE_BANNER,
                Items.BLUE_BANNER,
                Items.BROWN_BANNER,
                Items.GREEN_BANNER,
                Items.RED_BANNER,
                Items.BLACK_BANNER
            );
        this.getBuilder(ItemTags.BOATS).add(Items.OAK_BOAT, Items.SPRUCE_BOAT, Items.BIRCH_BOAT, Items.JUNGLE_BOAT, Items.ACACIA_BOAT, Items.DARK_OAK_BOAT);
        this.getBuilder(ItemTags.FISHES).add(Items.COD, Items.COOKED_COD, Items.SALMON, Items.COOKED_SALMON, Items.PUFFERFISH, Items.TROPICAL_FISH);
        this.copy(BlockTags.f_0468199, ItemTags.f_9635755);
        this.getBuilder(ItemTags.f_1298725)
            .add(
                Items.RECORD_13,
                Items.RECORD_CAT,
                Items.RECORD_BLOCKS,
                Items.RECORD_CHIRP,
                Items.RECORD_FAR,
                Items.RECORD_MALL,
                Items.RECORD_MELLOHI,
                Items.RECORD_STAL,
                Items.RECORD_STRAD,
                Items.RECORD_WARD,
                Items.RECORD_11,
                Items.RECORD_WAIT
            );
        this.getBuilder(ItemTags.f_8867345).add(Items.COAL, Items.CHARCOAL);
        this.getBuilder(ItemTags.f_9811178).add(Items.ARROW, Items.TIPPED_ARROW, Items.SPECTRAL_ARROW);
    }

    protected void copy(Tag<Block> tag, Tag<Item> tag2) {
        Tag.Builder<Item> builder = this.getBuilder(tag2);

        for (Tag.Entry<Block> entry : tag.entries()) {
            Tag.Entry<Item> entry2 = this.copy(entry);
            builder.add(entry2);
        }
    }

    private Tag.Entry<Item> copy(Tag.Entry<Block> entry) {
        if (entry instanceof Tag.TagEntry) {
            return new Tag.TagEntry<>(((Tag.TagEntry)entry).getId());
        }

        if (entry instanceof Tag.ValuesEntry) {
            List<Item> list = Lists.newArrayList();

            for (Block block : ((Tag.ValuesEntry)entry).values()) {
                Item item = block.asItem();
                if (item == Items.AIR) {
                    LOGGER.warn("Itemless block copied to item tag: {}", Registry.BLOCK.getKey(block));
                } else {
                    list.add(item);
                }
            }

            return new Tag.ValuesEntry<>(list);
        } else {
            throw new UnsupportedOperationException("Unknown tag entry " + entry);
        }
    }

    @Override
    protected Path getPath(Identifier identifier) {
        return this.generator.getOutput().resolve("data/" + identifier.getNamespace() + "/tags/items/" + identifier.getPath() + ".json");
    }

    @Override
    public String getName() {
        return "Item Tags";
    }

    @Override
    protected void useTags(TagCollection<Item> tagCollection) {
        ItemTags.reset(tagCollection);
    }
}

