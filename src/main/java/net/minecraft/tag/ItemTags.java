package net.minecraft.tag;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;

public class ItemTags {
    private static TagCollection<Item> all = new TagCollection<>(identifier -> Optional.empty(), "", false, "");
    private static int resetCount;
    public static final Tag<Item> WOOL = register("wool");
    public static final Tag<Item> PLANKS = register("planks");
    public static final Tag<Item> STONE_BRICKS = register("stone_bricks");
    public static final Tag<Item> WOODEN_BUTTONS = register("wooden_buttons");
    public static final Tag<Item> BUTTONS = register("buttons");
    public static final Tag<Item> CARPETS = register("carpets");
    public static final Tag<Item> WOODEN_DOORS = register("wooden_doors");
    public static final Tag<Item> WOODEN_STAIRS = register("wooden_stairs");
    public static final Tag<Item> WOODEN_SLABS = register("wooden_slabs");
    public static final Tag<Item> f_8353655 = register("wooden_fences");
    public static final Tag<Item> WOODEN_PRESSURE_PLATES = register("wooden_pressure_plates");
    public static final Tag<Item> WOODEN_TRAPDOORS = register("wooden_trapdoors");
    public static final Tag<Item> DOORS = register("doors");
    public static final Tag<Item> SAPLINGS = register("saplings");
    public static final Tag<Item> LOGS = register("logs");
    public static final Tag<Item> DARK_OAK_LOGS = register("dark_oak_logs");
    public static final Tag<Item> OAK_LOGS = register("oak_logs");
    public static final Tag<Item> BIRCH_LOGS = register("birch_logs");
    public static final Tag<Item> ACACIA_LOGS = register("acacia_logs");
    public static final Tag<Item> JUNGLE_LOGS = register("jungle_logs");
    public static final Tag<Item> SPRUCE_LOGS = register("spruce_logs");
    public static final Tag<Item> BANNERS = register("banners");
    public static final Tag<Item> SAND = register("sand");
    public static final Tag<Item> STAIRS = register("stairs");
    public static final Tag<Item> SLABS = register("slabs");
    public static final Tag<Item> f_0585184 = register("walls");
    public static final Tag<Item> ANVIL = register("anvil");
    public static final Tag<Item> RAILS = register("rails");
    public static final Tag<Item> LEAVES = register("leaves");
    public static final Tag<Item> TRAPDOORS = register("trapdoors");
    public static final Tag<Item> f_2147526 = register("small_flowers");
    public static final Tag<Item> f_8324223 = register("beds");
    public static final Tag<Item> f_4985373 = register("fences");
    public static final Tag<Item> BOATS = register("boats");
    public static final Tag<Item> FISHES = register("fishes");
    public static final Tag<Item> f_9635755 = register("signs");
    public static final Tag<Item> f_1298725 = register("music_discs");
    public static final Tag<Item> f_8867345 = register("coals");
    public static final Tag<Item> f_9811178 = register("arrows");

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
        private int lastResetCount = -1;
        private Tag<Item> delegate;

        public ItemTag(Identifier identifier) {
            super(identifier);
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

        @Override
        public Collection<Tag.Entry<Item>> entries() {
            if (this.lastResetCount != ItemTags.resetCount) {
                this.delegate = ItemTags.all.getOrEmpty(this.getId());
                this.lastResetCount = ItemTags.resetCount;
            }

            return this.delegate.entries();
        }
    }
}

