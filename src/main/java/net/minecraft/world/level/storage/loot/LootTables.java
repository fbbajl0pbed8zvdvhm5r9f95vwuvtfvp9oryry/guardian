package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = (new GsonBuilder()).registerTypeAdapter(RandomValueBounds.class, new RandomValueBounds.Serializer()).registerTypeAdapter(BinomialDistributionGenerator.class, new BinomialDistributionGenerator.Serializer()).registerTypeAdapter(ConstantIntValue.class, new ConstantIntValue.Serializer()).registerTypeAdapter(IntLimiter.class, new IntLimiter.Serializer()).registerTypeAdapter(LootPool.class, new LootPool.Serializer()).registerTypeAdapter(LootTable.class, new LootTable.Serializer()).registerTypeHierarchyAdapter(LootPoolEntryContainer.class, new LootPoolEntries.Serializer()).registerTypeHierarchyAdapter(LootItemFunction.class, new LootItemFunctions.Serializer()).registerTypeHierarchyAdapter(LootItemCondition.class, new LootItemConditions.Serializer()).registerTypeHierarchyAdapter(LootContext.EntityTarget.class, new LootContext.EntityTarget.Serializer()).create();
    private Map<ResourceLocation, LootTable> tables = ImmutableMap.of();
    private final PredicateManager predicateManager;

    public LootTables(PredicateManager predicateManager) {
        super(GSON, "loot_tables");
        this.predicateManager = predicateManager;
    }

    public LootTable get(ResourceLocation resourceLocation) {
        return (LootTable)this.tables.getOrDefault(resourceLocation, LootTable.EMPTY);
    }

    protected void apply(Map<ResourceLocation, JsonObject> map, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        ImmutableMap.Builder<ResourceLocation, LootTable> builder = ImmutableMap.builder();
        JsonObject jsonObject = (JsonObject)map.remove(BuiltInLootTables.EMPTY);
        if (jsonObject != null) {
            LOGGER.warn((String)"Datapack tried to redefine {} loot table, ignoring", (Object)BuiltInLootTables.EMPTY);
        }

        map.forEach((resourceLocation, jsonObjectx) -> {
            try {
                LootTable lootTable = (LootTable)GSON.fromJson((JsonElement)jsonObjectx, (Class)LootTable.class);
                builder.put(resourceLocation, lootTable);
            } catch (Exception var4) {
                LOGGER.error((String)"Couldn't parse loot table {}", (Object)resourceLocation, (Object)var4);
            }

        });
        builder.put(BuiltInLootTables.EMPTY, LootTable.EMPTY);
        ImmutableMap<ResourceLocation, LootTable> immutableMap = builder.build();
        LootContextParamSet var10002 = LootContextParamSets.ALL_PARAMS;
        Function var10003 = this.predicateManager::get;
        immutableMap.getClass();
        ValidationContext validationContext = new ValidationContext(var10002, var10003, immutableMap::get);
        immutableMap.forEach((resourceLocation, lootTable) -> {
            validate(validationContext, resourceLocation, lootTable);
        });
        validationContext.getProblems().forEach((string, string2) -> {
            LOGGER.warn("Found validation problem in " + string + ": " + string2);
        });
        this.tables = immutableMap;
    }

    public static void validate(ValidationContext validationContext, ResourceLocation resourceLocation, LootTable lootTable) {
        lootTable.validate(validationContext.setParams(lootTable.getParamSet()).enterTable("{" + resourceLocation + "}", resourceLocation));
    }

    public static JsonElement serialize(LootTable lootTable) {
        return GSON.toJsonTree(lootTable);
    }

    public Set<ResourceLocation> getIds() {
        return this.tables.keySet();
    }
}

