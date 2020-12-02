package net.minecraft.tags;

import com.google.common.collect.Multimap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;

public class TagManager implements PreparableReloadListener {
    private final TagLoader<Block> blocks;
    private final TagLoader<Item> items;
    private final TagLoader<Fluid> fluids;
    private final TagLoader<EntityType<?>> entityTypes;
    private final TagLoader<GameEvent> gameEvents;
    private TagContainer tags;

    public TagManager() {
        this.blocks = new TagLoader(Registry.BLOCK::getOptional, "tags/blocks", "block");
        this.items = new TagLoader(Registry.ITEM::getOptional, "tags/items", "item");
        this.fluids = new TagLoader(Registry.FLUID::getOptional, "tags/fluids", "fluid");
        this.entityTypes = new TagLoader(Registry.ENTITY_TYPE::getOptional, "tags/entity_types", "entity_type");
        this.gameEvents = new TagLoader(Registry.GAME_EVENT::getOptional, "tags/game_events", "game_event");
        this.tags = TagContainer.EMPTY;
    }

    public TagContainer getTags() {
        return this.tags;
    }

    public CompletableFuture<Void> reload(PreparableReloadListener.PreparationBarrier preparationBarrier, ResourceManager resourceManager, ProfilerFiller profilerFiller, ProfilerFiller profilerFiller2, Executor executor, Executor executor2) {
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture = this.blocks.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture2 = this.items.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture3 = this.fluids.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture4 = this.entityTypes.prepare(resourceManager, executor);
        CompletableFuture<Map<ResourceLocation, Tag.Builder>> completableFuture5 = this.gameEvents.prepare(resourceManager, executor);
        CompletableFuture var10000 = CompletableFuture.allOf(completableFuture, completableFuture2, completableFuture3, completableFuture4);
        preparationBarrier.getClass();
        return var10000.thenCompose(preparationBarrier::wait).thenAcceptAsync((void_) -> {
            TagCollection<Block> tagCollection = this.blocks.load((Map)completableFuture.join());
            TagCollection<Item> tagCollection2 = this.items.load((Map)completableFuture2.join());
            TagCollection<Fluid> tagCollection3 = this.fluids.load((Map)completableFuture3.join());
            TagCollection<EntityType<?>> tagCollection4 = this.entityTypes.load((Map)completableFuture4.join());
            TagCollection<GameEvent> tagCollection5 = this.gameEvents.load((Map)completableFuture5.join());
            TagContainer tagContainer = TagContainer.of(tagCollection, tagCollection2, tagCollection3, tagCollection4, tagCollection5);
            Multimap<ResourceLocation, ResourceLocation> multimap = StaticTags.getAllMissingTags(tagContainer);
            if (!multimap.isEmpty()) {
                throw new IllegalStateException("Missing required tags: " + (String)multimap.entries().stream().map((entry) -> {
                    return entry.getKey() + ":" + entry.getValue();
                }).sorted().collect(Collectors.joining(",")));
            } else {
                SerializationTags.bind(tagContainer);
                this.tags = tagContainer;
            }
        }, executor2);
    }
}

