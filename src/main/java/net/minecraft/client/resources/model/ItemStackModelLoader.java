package net.minecraft.client.resources.model;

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
import net.minecraft.Util;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ItemStackModelLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final FileToIdConverter ITEM_MODEL_LISTER = FileToIdConverter.json("items");

    public static CompletableFuture<ItemStackModelLoader.LoadedModels> loadItemStackModels(ResourceManager resourceManager, Executor executor) {
        return CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(() -> ITEM_MODEL_LISTER.listMatchingResources(resourceManager), executor)
            .thenCompose(
                map -> {
                    List<CompletableFuture<ItemStackModelLoader.PendingLoad>> list = new ArrayList<>(map.size());
                    map.forEach(
                        (resourceLocation, resource) -> list.add(
                            CompletableFuture.supplyAsync(
                                () -> {
                                    ResourceLocation resourceLocation2 = ITEM_MODEL_LISTER.fileToId(resourceLocation);

                                    try (Reader reader = resource.openAsReader()) {
                                        ItemModel.Unbaked unbaked = ClientItem.CODEC
                                            .parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                                            .ifError(
                                                error -> LOGGER.error(
                                                    "Couldn't parse item model '{}' from pack '{}': {}",
                                                    resourceLocation2,
                                                    resource.sourcePackId(),
                                                    error.message()
                                                )
                                            )
                                            .result()
                                            .map(ClientItem::model)
                                            .orElse(null);
                                        return new ItemStackModelLoader.PendingLoad(resourceLocation2, unbaked);
                                    } catch (Exception exception) {
                                        LOGGER.error("Failed to open item model {} from pack '{}'", resourceLocation, resource.sourcePackId(), exception);
                                        return new ItemStackModelLoader.PendingLoad(resourceLocation2, null);
                                    }
                                },
                                executor
                            )
                        )
                    );
                    return Util.sequence(list).thenApply(listx -> {
                        Map<ResourceLocation, ItemModel.Unbaked> mapx = new HashMap<>();

                        for (ItemStackModelLoader.PendingLoad pendingLoad : listx) {
                            if (pendingLoad.model != null) {
                                mapx.put(pendingLoad.id, pendingLoad.model);
                            }
                        }

                        return new ItemStackModelLoader.LoadedModels(mapx);
                    });
                }
            );
    }

    @Environment(EnvType.CLIENT)
    public record LoadedModels(Map<ResourceLocation, ItemModel.Unbaked> models) {
    }

    @Environment(EnvType.CLIENT)
    record PendingLoad(ResourceLocation id, @Nullable ItemModel.Unbaked model) {
    }
}

