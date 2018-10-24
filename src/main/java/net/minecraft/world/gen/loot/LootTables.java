package net.minecraft.world.gen.loot;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_41147915;
import net.minecraft.unmapped.C_47931295;
import net.minecraft.unmapped.C_76037924;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import net.minecraft.world.gen.loot.properties.LootEntityProperties;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(RandomNumberBounds.class, new RandomNumberBounds.Serializer())
        .registerTypeAdapter(C_76037924.class, new C_76037924.C_69027753())
        .registerTypeAdapter(C_47931295.class, new C_47931295.C_16230877())
        .registerTypeAdapter(C_41147915.class, new C_41147915.C_72390847())
        .registerTypeAdapter(LootPool.class, new LootPool.Serializer())
        .registerTypeAdapter(LootTable.class, new LootTable.Serializer())
        .registerTypeHierarchyAdapter(LootPoolEntry.class, new LootEntityProperties.C_58476121())
        .registerTypeHierarchyAdapter(LootItemCondition.class, new LootItemFunctions.Serializer())
        .registerTypeHierarchyAdapter(LootEntityProperty.class, new LootItemConditions.Serializer())
        .registerTypeHierarchyAdapter(LootContext.EntityTarget.class, new LootContext.EntityTarget.Serializer())
        .create();
    private final Map<Identifier, LootTable> tables = Maps.newHashMap();
    private final Set<Identifier> f_57593554 = Collections.unmodifiableSet(this.tables.keySet());
    public static final int RESOURCE_PATH = "loot_tables/".length();
    public static final int EXTENSION = ".json".length();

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
                LOGGER.error("Couldn't read loot table {} from {}", identifier2, identifier, throwable);
            }
        }

        this.tables.put(BuiltInLootTables.EMPTY, LootTable.EMPTY);
        C_16997094 c_16997094 = new C_16997094();
        this.tables.forEach((identifierx, lootTablex) -> m_78452510(c_16997094, identifierx, lootTablex, this.tables::get));
        c_16997094.m_35872246().forEach((stringx, string2) -> LOGGER.warn("Found validation problem in " + stringx + ": " + string2));
    }

    public static void m_78452510(C_16997094 c_16997094, Identifier identifier, LootTable lootTable, Function<Identifier, LootTable> function) {
        Set<Identifier> set = ImmutableSet.of(identifier);
        lootTable.m_77994323(c_16997094.m_45572165("{" + identifier.toString() + "}"), function, set, lootTable.m_83782031());
    }

    public static JsonElement m_19064268(LootTable lootTable) {
        return GSON.toJsonTree(lootTable);
    }

    public Set<Identifier> m_96091622() {
        return this.f_57593554;
    }
}

