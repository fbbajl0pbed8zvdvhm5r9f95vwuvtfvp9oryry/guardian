package net.minecraft.data.tags;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public abstract class ItemTagsProvider extends IntrinsicHolderTagsProvider<Item> {
    /**
     * A function that resolves block tag builders.
     */
    private final Function<TagKey<Block>, TagBuilder> blockTags;

    public ItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, TagsProvider<Block> tagsProvider) {
        super(output, Registries.ITEM, lookupProvider, item -> item.builtInRegistryHolder().key());
        this.blockTags = tagsProvider::getOrCreateRawBuilder;
    }

    /**
     * Copies the entries from a block tag into an item tag.
     */
    protected void copy(TagKey<Block> blockTag, TagKey<Item> itemTag) {
        TagBuilder tagBuilder = this.getOrCreateRawBuilder(itemTag);
        TagBuilder tagBuilder2 = this.blockTags.apply(blockTag);
        tagBuilder2.build().forEach(tagBuilder::add);
    }
}

