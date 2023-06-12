package net.minecraft.advancements.critereon;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class DeserializationContext {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ResourceLocation id;
    private final LootDataManager lootData;
    private final Gson predicateGson = Deserializers.createConditionSerializer().create();

    public DeserializationContext(ResourceLocation id, LootDataManager lootData) {
        this.id = id;
        this.lootData = lootData;
    }

    public final LootItemCondition[] deserializeConditions(JsonArray json, String id, LootContextParamSet parameterSet) {
        LootItemCondition[] lootItemConditions = this.predicateGson.fromJson(json, LootItemCondition[].class);
        ValidationContext validationContext = new ValidationContext(parameterSet, this.lootData);

        for (LootItemCondition lootItemCondition : lootItemConditions) {
            lootItemCondition.validate(validationContext);
            validationContext.getProblems()
                .forEach((string2, string3) -> LOGGER.warn("Found validation problem in advancement trigger {}/{}: {}", id, string2, string3));
        }

        return lootItemConditions;
    }

    public ResourceLocation getAdvancementId() {
        return this.id;
    }
}

