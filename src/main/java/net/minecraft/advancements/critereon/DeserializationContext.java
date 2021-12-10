package net.minecraft.advancements.critereon;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.PredicateManager;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DeserializationContext {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ResourceLocation id;
    private final PredicateManager predicateManager;
    private final Gson predicateGson = Deserializers.createConditionSerializer().create();

    public DeserializationContext(ResourceLocation id, PredicateManager predicateManager) {
        this.id = id;
        this.predicateManager = predicateManager;
    }

    public final LootItemCondition[] deserializeConditions(JsonArray json, String id, LootContextParamSet parameterSet) {
        LootItemCondition[] lootItemConditions = this.predicateGson.fromJson(json, LootItemCondition[].class);
        ValidationContext validationContext = new ValidationContext(parameterSet, this.predicateManager::get, tableId -> null);

        for (LootItemCondition lootItemCondition : lootItemConditions) {
            lootItemCondition.validate(validationContext);
            validationContext.getProblems().forEach((err, msg) -> LOGGER.warn("Found validation problem in advancement trigger {}/{}: {}", id, err, msg));
        }

        return lootItemConditions;
    }

    public ResourceLocation getAdvancementId() {
        return this.id;
    }
}

