package net.minecraft.data.models;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.blockstates.BlockStateGenerator;
import net.minecraft.data.models.model.DelegatedModel;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModelProvider implements DataProvider {
    private final PackOutput.PathProvider blockStatePathProvider;
    private final PackOutput.PathProvider modelPathProvider;

    public ModelProvider(PackOutput packOutput) {
        this.blockStatePathProvider = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
        this.modelPathProvider = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models");
    }

    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        Map<Block, BlockStateGenerator> map = Maps.newHashMap();
        Consumer<BlockStateGenerator> consumer = (blockStateGenerator) -> {
            Block block = blockStateGenerator.getBlock();
            BlockStateGenerator blockStateGenerator2 = (BlockStateGenerator)map.put(block, blockStateGenerator);
            if (blockStateGenerator2 != null) {
                throw new IllegalStateException("Duplicate blockstate definition for " + block);
            }
        };
        Map<ResourceLocation, Supplier<JsonElement>> map2 = Maps.newHashMap();
        Set<Item> set = Sets.newHashSet();
        BiConsumer<ResourceLocation, Supplier<JsonElement>> biConsumer = (resourceLocation, supplier) -> {
            Supplier<JsonElement> supplier2 = (Supplier)map2.put(resourceLocation, supplier);
            if (supplier2 != null) {
                throw new IllegalStateException("Duplicate model definition for " + resourceLocation);
            }
        };
        Objects.requireNonNull(set);
        Consumer<Item> consumer2 = set::add;
        (new BlockModelGenerators(consumer, biConsumer, consumer2)).run();
        (new ItemModelGenerators(biConsumer)).run();
        List<Block> list = BuiltInRegistries.BLOCK.entrySet().stream().filter((entry) -> {
            return true;
        }).map(Map.Entry::getValue).filter((block) -> {
            return !map.containsKey(block);
        }).toList();
        if (!list.isEmpty()) {
            throw new IllegalStateException("Missing blockstate definitions for: " + list);
        } else {
            BuiltInRegistries.BLOCK.forEach((block) -> {
                Item item = (Item)Item.BY_BLOCK.get(block);
                if (item != null) {
                    if (set.contains(item)) {
                        return;
                    }

                    ResourceLocation resourceLocation = ModelLocationUtils.getModelLocation(item);
                    if (!map2.containsKey(resourceLocation)) {
                        map2.put(resourceLocation, new DelegatedModel(ModelLocationUtils.getModelLocation(block)));
                    }
                }

            });
            CompletableFuture[] var10000 = new CompletableFuture[]{this.saveCollection(cachedOutput, map, (block) -> {
                return this.blockStatePathProvider.json(block.builtInRegistryHolder().key().location());
            }), null};
            PackOutput.PathProvider var10006 = this.modelPathProvider;
            Objects.requireNonNull(var10006);
            var10000[1] = this.saveCollection(cachedOutput, map2, var10006::json);
            return CompletableFuture.allOf(var10000);
        }
    }

    private <T> CompletableFuture<?> saveCollection(CachedOutput cachedOutput, Map<T, ? extends Supplier<JsonElement>> map, Function<T, Path> function) {
        return CompletableFuture.allOf((CompletableFuture[])map.entrySet().stream().map((entry) -> {
            Path path = (Path)function.apply(entry.getKey());
            JsonElement jsonElement = (JsonElement)((Supplier)entry.getValue()).get();
            return DataProvider.saveStable(cachedOutput, jsonElement, path);
        }).toArray((i) -> {
            return new CompletableFuture[i];
        }));
    }

    public final String getName() {
        return "Model Definitions";
    }
}

