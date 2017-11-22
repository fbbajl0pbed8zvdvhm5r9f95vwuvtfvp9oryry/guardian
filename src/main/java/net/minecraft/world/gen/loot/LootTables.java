package net.minecraft.world.gen.loot;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(RandomNumberBounds.class, new RandomNumberBounds.Serializer())
        .registerTypeAdapter(LootPool.class, new LootPool.Serializer())
        .registerTypeAdapter(LootTable.class, new LootTable.Serializer())
        .registerTypeHierarchyAdapter(LootPoolEntry.class, new LootPoolEntry.Serializer())
        .registerTypeHierarchyAdapter(LootItemFunction.class, new LootItemFunctions.Serializer())
        .registerTypeHierarchyAdapter(LootItemCondition.class, new LootItemConditions.Serializer())
        .registerTypeHierarchyAdapter(LootContext.EntityTarget.class, new LootContext.EntityTarget.Serializer())
        .create();
    private final Map<Identifier, LootTable> tables = Maps.newHashMap();
    public static final int RESOURCE_PATH = "loot_tables/".length();
    public static final int EXTENSION = ".json".length();

    public LootTables(ReloadableResourceManager reloadableResourceManager) {
        reloadableResourceManager.addListener(this);
    }

    public LootTable get(Identifier identifier) {
        return this.tables.getOrDefault(identifier, LootTable.EMPTY);
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.tables.clear();

        for (Identifier identifier : resourceManager.listResources("loot_tables", stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(RESOURCE_PATH, string.length() - EXTENSION));

            try (Resource resource = resourceManager.getResource(identifier)) {
                LootTable lootTable = JsonUtils.fromJson(GSON, IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8), LootTable.class);
                if (lootTable != null) {
                    this.tables.put(identifier2, lootTable);
                }
            } catch (Throwable throwable) {
                LOGGER.error("Couldn't read loot table " + identifier2 + " from " + identifier, throwable);
            }
        }
    }
}

