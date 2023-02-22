package net.minecraft.data.tags;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class UpdateOneTwentyItemTagsProvider extends ItemTagsProvider {
    public UpdateOneTwentyItemTagsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> completableFuture, CompletableFuture<TagsProvider.TagLookup<Item>> completableFuture2, CompletableFuture<TagsProvider.TagLookup<Block>> completableFuture3) {
        super(packOutput, completableFuture, completableFuture2, completableFuture3);
    }

    protected void addTags(HolderLookup.Provider provider) {
        this.copy(BlockTags.PLANKS, ItemTags.PLANKS);
        this.copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        this.copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        this.copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        this.copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        this.copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
        this.copy(BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
        this.copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
        this.copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
        this.copy(BlockTags.STANDING_SIGNS, ItemTags.SIGNS);
        this.copy(BlockTags.BAMBOO_BLOCKS, ItemTags.BAMBOO_BLOCKS);
        this.copy(BlockTags.CEILING_HANGING_SIGNS, ItemTags.HANGING_SIGNS);
        this.copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        this.copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        this.copy(BlockTags.LEAVES, ItemTags.LEAVES);
        this.copy(BlockTags.FLOWERS, ItemTags.FLOWERS);
        this.copy(BlockTags.SAND, ItemTags.SAND);
        this.tag(ItemTags.CHEST_BOATS).add((Object)Items.BAMBOO_CHEST_RAFT);
        this.tag(ItemTags.BOATS).add((Object)Items.BAMBOO_RAFT);
        this.tag(ItemTags.BOOKSHELF_BOOKS).add((Object[])(Items.BOOK, Items.WRITTEN_BOOK, Items.ENCHANTED_BOOK, Items.WRITABLE_BOOK));
        this.tag(ItemTags.NON_FLAMMABLE_WOOD).add((Object[])(Items.WARPED_HANGING_SIGN, Items.CRIMSON_HANGING_SIGN));
        this.tag(ItemTags.NOTE_BLOCK_TOP_INSTRUMENTS).add((Object[])(Items.ZOMBIE_HEAD, Items.SKELETON_SKULL, Items.CREEPER_HEAD, Items.DRAGON_HEAD, Items.WITHER_SKELETON_SKULL, Items.PIGLIN_HEAD, Items.PLAYER_HEAD));
        this.tag(ItemTags.TRIMMABLE_ARMOR).add((Object)Items.NETHERITE_HELMET).add((Object)Items.NETHERITE_CHESTPLATE).add((Object)Items.NETHERITE_LEGGINGS).add((Object)Items.NETHERITE_BOOTS).add((Object)Items.DIAMOND_HELMET).add((Object)Items.DIAMOND_CHESTPLATE).add((Object)Items.DIAMOND_LEGGINGS).add((Object)Items.DIAMOND_BOOTS).add((Object)Items.GOLDEN_HELMET).add((Object)Items.GOLDEN_CHESTPLATE).add((Object)Items.GOLDEN_LEGGINGS).add((Object)Items.GOLDEN_BOOTS).add((Object)Items.IRON_HELMET).add((Object)Items.IRON_CHESTPLATE).add((Object)Items.IRON_LEGGINGS).add((Object)Items.IRON_BOOTS).add((Object)Items.CHAINMAIL_HELMET).add((Object)Items.CHAINMAIL_CHESTPLATE).add((Object)Items.CHAINMAIL_LEGGINGS).add((Object)Items.CHAINMAIL_BOOTS).add((Object)Items.LEATHER_HELMET).add((Object)Items.LEATHER_CHESTPLATE).add((Object)Items.LEATHER_LEGGINGS).add((Object)Items.LEATHER_BOOTS).add((Object)Items.TURTLE_HELMET);
        this.tag(ItemTags.TRIM_MATERIALS).add((Object)Items.IRON_INGOT).add((Object)Items.COPPER_INGOT).add((Object)Items.GOLD_INGOT).add((Object)Items.LAPIS_LAZULI).add((Object)Items.EMERALD).add((Object)Items.DIAMOND).add((Object)Items.NETHERITE_INGOT).add((Object)Items.REDSTONE).add((Object)Items.QUARTZ).add((Object)Items.AMETHYST_SHARD);
        this.tag(ItemTags.TRIM_TEMPLATES).add((Object)Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE).add((Object)Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE);
        this.tag(ItemTags.SNIFFER_FOOD).add((Object)Items.TORCHFLOWER_SEEDS);
        this.copy(BlockTags.SMALL_FLOWERS, ItemTags.SMALL_FLOWERS);
        this.copy(BlockTags.CHERRY_LOGS, ItemTags.CHERRY_LOGS);
        this.tag(ItemTags.BOATS).add((Object)Items.CHERRY_BOAT);
        this.tag(ItemTags.CHEST_BOATS).add((Object)Items.CHERRY_CHEST_BOAT);
        this.tag(ItemTags.DECORATED_POT_SHARDS).add((Object[])(Items.BRICK, Items.POTTERY_SHARD_ARCHER, Items.POTTERY_SHARD_PRIZE, Items.POTTERY_SHARD_ARMS_UP, Items.POTTERY_SHARD_SKULL));
        this.tag(ItemTags.BREAKS_DECORATED_POTS).addTag(ItemTags.TOOLS);
    }
}

