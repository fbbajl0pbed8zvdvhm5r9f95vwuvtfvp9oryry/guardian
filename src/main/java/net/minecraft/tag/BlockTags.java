package net.minecraft.tag;

import java.util.Collection;
import java.util.Collections;
import net.minecraft.block.Block;
import net.minecraft.resource.Identifier;

public class BlockTags {
    private static TagCollection<Block> all;
    private static int resetCount;
    public static final Tag<Block> WOOL = register("wool");
    public static final Tag<Block> PLANKS = register("planks");

    public static void reset(TagCollection<Block> tagCollection) {
        all = tagCollection;
        resetCount++;
    }

    public static TagCollection<Block> getAll() {
        return all;
    }

    private static Tag<Block> register(String string) {
        return new BlockTags.BlockTag(new Identifier(string));
    }

    static class BlockTag extends Tag<Block> {
        private int lastResetCount;
        private Tag<Block> delegate;

        public BlockTag(Identifier identifier) {
            super(identifier, Collections.emptyList());
        }

        public boolean contains(Block block) {
            if (this.lastResetCount != BlockTags.resetCount) {
                this.delegate = BlockTags.all.getOrEmpty(this.getId());
                this.lastResetCount = BlockTags.resetCount;
            }

            return this.delegate.contains(block);
        }

        @Override
        public Collection<Block> values() {
            if (this.lastResetCount != BlockTags.resetCount) {
                this.delegate = BlockTags.all.getOrEmpty(this.getId());
                this.lastResetCount = BlockTags.resetCount;
            }

            return this.delegate.values();
        }
    }
}

