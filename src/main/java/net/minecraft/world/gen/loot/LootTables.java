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
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_1214231;
import net.minecraft.unmapped.C_2393756;
import net.minecraft.unmapped.C_2840221;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_8416772;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import net.minecraft.world.gen.loot.properties.LootEntityProperties;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables extends C_2393756 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(RandomNumberBounds.class, new RandomNumberBounds.Serializer())
        .registerTypeAdapter(C_2840221.class, new C_2840221.C_2285969())
        .registerTypeAdapter(C_8416772.class, new C_8416772.C_0023812())
        .registerTypeAdapter(C_1214231.class, new C_1214231.C_3505959())
        .registerTypeAdapter(LootPool.class, new LootPool.Serializer())
        .registerTypeAdapter(LootTable.class, new LootTable.Serializer())
        .registerTypeHierarchyAdapter(LootPoolEntry.class, new LootEntityProperties.C_5583757())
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

    protected void m_0692734(Map<Identifier, JsonObject> map, ResourceManager resourceManager, C_5142493 c_5142493) {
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
        C_1059317 c_1059317 = new C_1059317();
        immutableMap.forEach((identifier, lootTable) -> m_2999234(c_1059317, identifier, lootTable, immutableMap::get));
        c_1059317.m_2133341().forEach((string, string2) -> LOGGER.warn("Found validation problem in " + string + ": " + string2));
        this.tables = immutableMap;
    }

    public static void m_2999234(C_1059317 c_1059317, Identifier identifier, LootTable lootTable, Function<Identifier, LootTable> function) {
        Set<Identifier> set = ImmutableSet.of(identifier);
        lootTable.m_3291328(c_1059317.m_8655495("{" + identifier.toString() + "}"), function, set, lootTable.m_5153971());
    }

    public static JsonElement m_5582025(LootTable lootTable) {
        return GSON.toJsonTree(lootTable);
    }

    public Set<Identifier> m_2674658() {
        return this.tables.keySet();
    }
}

