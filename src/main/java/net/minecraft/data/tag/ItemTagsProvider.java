package net.minecraft.data.tag;

import com.google.common.collect.Lists;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.data.DataGenerator;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;

public class ItemTagsProvider extends TagsProvider<Item> {
    public ItemTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, Item.REGISTRY);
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
        this.copy(BlockTags.DOORS, ItemTags.DOORS);
        this.copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        this.copy(BlockTags.LOGS, ItemTags.LOGS);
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

        if (!(entry instanceof Tag.ValuesEntry)) {
            throw new UnsupportedOperationException("Unknown tag entry " + entry);
        }

        List<Item> list = Lists.newArrayList();

        for (Block block : ((Tag.ValuesEntry)entry).values()) {
            list.add(block.asItem());
        }

        return new Tag.ValuesEntry<>(list);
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

