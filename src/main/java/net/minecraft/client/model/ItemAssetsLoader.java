package net.minecraft.client.model;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.item.ItemAsset;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ItemAssetsLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceFinder FINDER = ResourceFinder.json("items");

    public static CompletableFuture<ItemAssetsLoader.Result> load(ResourceManager resourceManager, Executor executor) {
        return CompletableFuture.<Map<Identifier, Resource>>supplyAsync(() -> FINDER.findResources(resourceManager), executor)
            .thenCompose(
                resources -> {
                    List<CompletableFuture<ItemAssetsLoader.Definition>> list = new ArrayList<>(resources.size());
                    resources.forEach(
                        (path, resource) -> list.add(
                            CompletableFuture.supplyAsync(
                                () -> {
                                    Identifier identifier2 = FINDER.toResourceId(path);

                                    try (Reader reader = resource.getReader()) {
                                        ItemModel.Unbaked unbaked = ItemAsset.CODEC
                                            .parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                                            .ifError(
                                                message -> LOGGER.error(
                                                    "Couldn't parse item model '{}' from pack '{}': {}", identifier2, resource.getPackId(), message.message()
                                                )
                                            )
                                            .result()
                                            .map(ItemAsset::model)
                                            .orElse(null);
                                        return new ItemAssetsLoader.Definition(identifier2, unbaked);
                                    } catch (Exception exception) {
                                        LOGGER.error("Failed to open item model {} from pack '{}'", path, resource.getPackId(), exception);
                                        return new ItemAssetsLoader.Definition(identifier2, null);
                                    }
                                },
                                executor
                            )
                        )
                    );
                    return Util.combineSafe(list).thenApply(definitions -> {
                        Map<Identifier, ItemModel.Unbaked> map = new HashMap<>();

                        for (ItemAssetsLoader.Definition definition : definitions) {
                            if (definition.model != null) {
                                map.put(definition.id, definition.model);
                            }
                        }

                        return new ItemAssetsLoader.Result(map);
                    });
                }
            );
    }

    @Environment(EnvType.CLIENT)
    record Definition(Identifier id, @Nullable ItemModel.Unbaked model) {
    }

    @Environment(EnvType.CLIENT)
    public record Result(Map<Identifier, ItemModel.Unbaked> models) {
    }
}

