package net.minecraft.world.gen.loot;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_41147915;
import net.minecraft.unmapped.C_47931295;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_76037924;
import net.minecraft.unmapped.C_79338360;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import net.minecraft.world.gen.loot.properties.LootEntityProperties;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables extends C_79338360 {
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
    private Map<Identifier, LootTable> tables = ImmutableMap.of();

    public LootTables() {
        super(GSON, "loot_tables");
    }

    public LootTable get(Identifier identifier) {
        return this.tables.getOrDefault(identifier, LootTable.EMPTY);
    }

    protected void m_27269377(Map<Identifier, JsonObject> map, ResourceManager resourceManager, C_74621486 c_74621486) {
        Builder<Identifier, LootTable> builder = ImmutableMap.builder();
        JsonObject jsonObject = map.remove(BuiltInLootTables.EMPTY);
        if (jsonObject != null) {
            LOGGER.warn("Datapack tried to redefine {} loot table, ignoring", BuiltInLootTables.EMPTY);
        }

        map.forEach((identifier, jsonObjectx) -> {
            try {
                LootTable lootTable = GSON.fromJson(jsonObjectx, LootTable.class);
                builder.put(identifier, lootTable);
            } catch (Exception exception) {
                LOGGER.error("Couldn't parse loot table {}", identifier, exception);
            }
        });
        builder.put(BuiltInLootTables.EMPTY, LootTable.EMPTY);
        ImmutableMap<Identifier, LootTable> immutableMap = builder.build();
        C_16997094 c_16997094 = new C_16997094();
        immutableMap.forEach((identifier, lootTable) -> m_78452510(c_16997094, identifier, lootTable, immutableMap::get));
        c_16997094.m_35872246().forEach((string, string2) -> LOGGER.warn("Found validation problem in " + string + ": " + string2));
        this.tables = immutableMap;
    }

    public static void m_78452510(C_16997094 c_16997094, Identifier identifier, LootTable lootTable, Function<Identifier, LootTable> function) {
        Set<Identifier> set = ImmutableSet.of(identifier);
        lootTable.m_77994323(c_16997094.m_45572165("{" + identifier.toString() + "}"), function, set, lootTable.m_83782031());
    }

    public static JsonElement m_19064268(LootTable lootTable) {
        return GSON.toJsonTree(lootTable);
    }

    public Set<Identifier> m_96091622() {
        return this.tables.keySet();
    }
}

