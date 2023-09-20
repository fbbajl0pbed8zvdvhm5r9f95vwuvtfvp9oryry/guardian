package net.minecraft.advancements.critereon;

import com.google.gson.JsonArray;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.slf4j.Logger;

public class DeserializationContext {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ResourceLocation id;
    private final LootDataManager lootData;

    public DeserializationContext(ResourceLocation id, LootDataManager lootData) {
        this.id = id;
        this.lootData = lootData;
    }

    public final List<LootItemCondition> deserializeConditions(JsonArray json, String location, LootContextParamSet lootContextParams) {
        List<LootItemCondition> list = Util.getOrThrow(LootItemConditions.CODEC.listOf().parse(JsonOps.INSTANCE, json), JsonParseException::new);
        ValidationContext validationContext = new ValidationContext(lootContextParams, this.lootData);

        for (LootItemCondition lootItemCondition : list) {
            lootItemCondition.validate(validationContext);
            validationContext.getProblems()
                .forEach((string2, string3) -> LOGGER.warn("Found validation problem in advancement trigger {}/{}: {}", location, string2, string3));
        }

        return list;
    }

    public ResourceLocation getAdvancementId() {
        return this.id;
    }
}

