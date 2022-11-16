package net.minecraft.data.tags;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class UpdateOneTwentyBlockTagsProvider extends IntrinsicHolderTagsProvider<Block> {
    public UpdateOneTwentyBlockTagsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(packOutput, Registries.BLOCK, completableFuture, (block) -> {
            return block.builtInRegistryHolder().key();
        });
    }

    protected void addTags(HolderLookup.Provider provider) {
        this.tag(BlockTags.PLANKS).add((Object)Blocks.BAMBOO_PLANKS);
        this.tag(BlockTags.WOODEN_BUTTONS).add((Object)Blocks.BAMBOO_BUTTON);
        this.tag(BlockTags.WOODEN_DOORS).add((Object)Blocks.BAMBOO_DOOR);
        this.tag(BlockTags.WOODEN_STAIRS).add((Object)Blocks.BAMBOO_STAIRS);
        this.tag(BlockTags.WOODEN_SLABS).add((Object)Blocks.BAMBOO_SLAB);
        this.tag(BlockTags.WOODEN_FENCES).add((Object)Blocks.BAMBOO_FENCE);
        this.tag(BlockTags.WOODEN_PRESSURE_PLATES).add((Object)Blocks.BAMBOO_PRESSURE_PLATE);
        this.tag(BlockTags.WOODEN_TRAPDOORS).add((Object)Blocks.BAMBOO_TRAPDOOR);
        this.tag(BlockTags.STANDING_SIGNS).add((Object)Blocks.BAMBOO_SIGN);
        this.tag(BlockTags.WALL_SIGNS).add((Object)Blocks.BAMBOO_WALL_SIGN);
        this.tag(BlockTags.FENCE_GATES).add((Object)Blocks.BAMBOO_FENCE_GATE);
        this.tag(BlockTags.BAMBOO_BLOCKS).add((Object[])(Blocks.BAMBOO_BLOCK, Blocks.STRIPPED_BAMBOO_BLOCK));
        this.tag(BlockTags.CEILING_HANGING_SIGNS).add((Object[])(Blocks.OAK_HANGING_SIGN, Blocks.SPRUCE_HANGING_SIGN, Blocks.BIRCH_HANGING_SIGN, Blocks.ACACIA_HANGING_SIGN, Blocks.JUNGLE_HANGING_SIGN, Blocks.DARK_OAK_HANGING_SIGN, Blocks.CRIMSON_HANGING_SIGN, Blocks.WARPED_HANGING_SIGN, Blocks.MANGROVE_HANGING_SIGN, Blocks.BAMBOO_HANGING_SIGN));
        this.tag(BlockTags.WALL_HANGING_SIGNS).add((Object[])(Blocks.OAK_WALL_HANGING_SIGN, Blocks.SPRUCE_WALL_HANGING_SIGN, Blocks.BIRCH_WALL_HANGING_SIGN, Blocks.ACACIA_WALL_HANGING_SIGN, Blocks.JUNGLE_WALL_HANGING_SIGN, Blocks.DARK_OAK_WALL_HANGING_SIGN, Blocks.CRIMSON_WALL_HANGING_SIGN, Blocks.WARPED_WALL_HANGING_SIGN, Blocks.MANGROVE_WALL_HANGING_SIGN, Blocks.BAMBOO_WALL_HANGING_SIGN));
        this.tag(BlockTags.ALL_HANGING_SIGNS).addTag(BlockTags.CEILING_HANGING_SIGNS).addTag(BlockTags.WALL_HANGING_SIGNS);
        this.tag(BlockTags.ALL_SIGNS).addTag(BlockTags.ALL_HANGING_SIGNS);
        this.tag(BlockTags.MINEABLE_WITH_AXE).addTag(BlockTags.ALL_HANGING_SIGNS).add((Object[])(Blocks.BAMBOO_MOSAIC, Blocks.BAMBOO_MOSAIC_SLAB, Blocks.BAMBOO_MOSAIC_STAIRS)).addTag(BlockTags.BAMBOO_BLOCKS).add((Object)Blocks.CHISELED_BOOKSHELF);
    }
}

