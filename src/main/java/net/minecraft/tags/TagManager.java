package net.minecraft.tags;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;

public class TagManager implements PreparableReloadListener {
    private final SynchronizableTagCollection<Block> blocks;
    private final SynchronizableTagCollection<Item> items;
    private final SynchronizableTagCollection<Fluid> fluids;
    private final SynchronizableTagCollection<EntityType<?>> entityTypes;

    public TagManager() {
        this.blocks = new SynchronizableTagCollection(Registry.BLOCK, "tags/blocks", "block");
        this.items = new SynchronizableTagCollection(Registry.ITEM, "tags/items", "item");
        this.fluids = new SynchronizableTagCollection(Registry.FLUID, "tags/fluids", "fluid");
        this.entityTypes = new SynchronizableTagCollection(Registry.ENTITY_TYPE, "tags/entity_types", "entity_type");
    }

    public SynchronizableTagCollection<Block> getBlocks() {
        return this.blocks;
    }

    public SynchronizableTagCollection<Item> getItems() {
        return this.items;
    }

    public SynchronizableTagCollection<Fluid> getFluids() {
        return this.fluids;
    }

    public SynchronizableTagCollection<EntityType<?>> getEntityTypes() {
        return this.entityTypes;
    }

    public void serializeToNetwork(FriendlyByteBuf friendlyByteBuf) {
        this.blocks.serializeToNetwork(friendlyByteBuf);
        this.items.serializeToNetwork(friendlyByteBuf);
        this.fluids.serializeToNetwork(friendlyByteBuf);
        this.entityTypes.serializeToNetwork(friendlyByteBuf);
    }

    public static TagManager deserializeFromNetwork(FriendlyByteBuf friendlyByteBuf) {
        TagManager tagManager = new TagManager();
        tagManager.getBlocks().loadFromNetwork(friendlyByteBuf);
        tagManager.getItems().loadFromNetwork(friendlyByteBuf);
        tagManager.getFluids().loadFromNetwork(friendlyByteBuf);
        tagManager.getEntityTypes().loadFromNetwork(friendlyByteBuf);
        return tagManager;
    }

    public CompletableFuture<Void> reload(PreparableReloadListener.PreparationBarrier preparationBarrier, ResourceManager resourceManager, ProfilerFiller profilerFiller, ProfilerFiller profilerFiller2, Executor executor, Executor executor2) {
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture = this.blocks.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture2 = this.items.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture3 = this.fluids.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture4 = this.entityTypes.prepare(resourceManager, executor);
        CompletableFuture var10000 = CompletableFuture.allOf(completableFuture, completableFuture2, completableFuture3, completableFuture4);
        preparationBarrier.getClass();
        return var10000.thenCompose(preparationBarrier::wait).thenAcceptAsync((void_) -> {
            this.blocks.load((Map)completableFuture.join());
            this.items.load((Map)completableFuture2.join());
            this.fluids.load((Map)completableFuture3.join());
            this.entityTypes.load((Map)completableFuture4.join());
            SerializationTags.bind(this.blocks, this.items, this.fluids, this.entityTypes);
            Multimap<String, ResourceLocation> multimap = HashMultimap.create();
            multimap.putAll("blocks", BlockTags.getMissingTags(this.blocks));
            multimap.putAll("items", ItemTags.getMissingTags(this.items));
            multimap.putAll("fluids", FluidTags.getMissingTags(this.fluids));
            multimap.putAll("entity_types", EntityTypeTags.getMissingTags(this.entityTypes));
            if (!multimap.isEmpty()) {
                throw new IllegalStateException("Missing required tags: " + (String)multimap.entries().stream().map((entry) -> {
                    return (String)entry.getKey() + ":" + entry.getValue();
                }).sorted().collect(Collectors.joining(",")));
            }
        }, executor2);
    }

    public void bindToGlobal() {
        BlockTags.reset(this.blocks);
        ItemTags.reset(this.items);
        FluidTags.reset(this.fluids);
        EntityTypeTags.reset(this.entityTypes);
        Blocks.rebuildCache();
    }
}

