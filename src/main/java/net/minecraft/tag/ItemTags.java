package net.minecraft.tag;

import java.util.Collection;
import java.util.Collections;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;

public class ItemTags {
    private static TagCollection<Item> all;
    private static int resetCount;
    public static final Tag<Item> WOOL = register("wool");
    public static final Tag<Item> PLANKS = register("planks");

    public static void reset(TagCollection<Item> tagCollection) {
        all = tagCollection;
        resetCount++;
    }

    public static TagCollection<Item> getAll() {
        return all;
    }

    private static Tag<Item> register(String string) {
        return new ItemTags.ItemTag(new Identifier(string));
    }

    public static class ItemTag extends Tag<Item> {
        private int lastResetCount;
        private Tag<Item> delegate;

        public ItemTag(Identifier identifier) {
            super(identifier, Collections.emptyList());
        }

        public boolean contains(Item item) {
            if (this.lastResetCount != ItemTags.resetCount) {
                this.delegate = ItemTags.all.getOrEmpty(this.getId());
                this.lastResetCount = ItemTags.resetCount;
            }

            return this.delegate.contains(item);
        }

        @Override
        public Collection<Item> values() {
            if (this.lastResetCount != ItemTags.resetCount) {
                this.delegate = ItemTags.all.getOrEmpty(this.getId());
                this.lastResetCount = ItemTags.resetCount;
            }

            return this.delegate.values();
        }
    }
}

