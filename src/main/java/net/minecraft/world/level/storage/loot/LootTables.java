package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = Deserializers.createLootTableSerializer().create();
    private Map<ResourceLocation, LootTable> tables = ImmutableMap.of();
    private final PredicateManager predicateManager;

    public LootTables(PredicateManager predicateManager) {
        super(GSON, "loot_tables");
        this.predicateManager = predicateManager;
    }

    public LootTable get(ResourceLocation resourceLocation) {
        return (LootTable)this.tables.getOrDefault(resourceLocation, LootTable.EMPTY);
    }

    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        ImmutableMap.Builder<ResourceLocation, LootTable> builder = ImmutableMap.builder();
        JsonElement jsonElement = (JsonElement)map.remove(BuiltInLootTables.EMPTY);
        if (jsonElement != null) {
            LOGGER.warn((String)"Datapack tried to redefine {} loot table, ignoring", (Object)BuiltInLootTables.EMPTY);
        }

        map.forEach((resourceLocation, jsonElementx) -> {
            try {
                LootTable lootTable = (LootTable)GSON.fromJson(jsonElementx, LootTable.class);
                builder.put(resourceLocation, lootTable);
            } catch (Exception var4) {
                LOGGER.error((String)"Couldn't parse loot table {}", (Object)resourceLocation, (Object)var4);
            }

        });
        builder.put(BuiltInLootTables.EMPTY, LootTable.EMPTY);
        ImmutableMap<ResourceLocation, LootTable> immutableMap = builder.build();
        LootContextParamSet var10002 = LootContextParamSets.ALL_PARAMS;
        PredicateManager var10003 = this.predicateManager;
        Objects.requireNonNull(var10003);
        Function var8 = var10003::get;
        Objects.requireNonNull(immutableMap);
        ValidationContext validationContext = new ValidationContext(var10002, var8, immutableMap::get);
        immutableMap.forEach((resourceLocation, lootTable) -> {
            validate(validationContext, resourceLocation, lootTable);
        });
        validationContext.getProblems().forEach((string, string2) -> {
            LOGGER.warn((String)"Found validation problem in {}: {}", (Object)string, (Object)string2);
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

