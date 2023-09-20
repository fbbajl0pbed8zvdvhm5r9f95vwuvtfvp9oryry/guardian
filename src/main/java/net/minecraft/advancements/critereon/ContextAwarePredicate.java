package net.minecraft.advancements.critereon;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;

public class ContextAwarePredicate {
    private final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositePredicates;

    ContextAwarePredicate(List<LootItemCondition> conditions) {
        if (conditions.isEmpty()) {
            throw new IllegalArgumentException("ContextAwarePredicate must have at least one condition");
        }

        this.conditions = conditions;
        this.compositePredicates = LootItemConditions.andConditions(conditions);
    }

    public static ContextAwarePredicate create(LootItemCondition... conditions) {
        return new ContextAwarePredicate(List.of(conditions));
    }

    public static Optional<Optional<ContextAwarePredicate>> fromElement(
        String string, DeserializationContext context, @Nullable JsonElement json, LootContextParamSet lootContextParams
    ) {
        if (json != null && json.isJsonArray()) {
            List<LootItemCondition> list = context.deserializeConditions(json.getAsJsonArray(), context.getAdvancementId() + "/" + string, lootContextParams);
            return list.isEmpty() ? Optional.of(Optional.empty()) : Optional.of(Optional.of(new ContextAwarePredicate(list)));
        } else {
            return Optional.empty();
        }
    }

    public boolean matches(LootContext context) {
        return this.compositePredicates.test(context);
    }

    public JsonElement toJson() {
        return Util.getOrThrow(LootItemConditions.CODEC.listOf().encodeStart(JsonOps.INSTANCE, this.conditions), IllegalStateException::new);
    }

    public static JsonElement toJson(List<ContextAwarePredicate> predicates) {
        if (predicates.isEmpty()) {
            return JsonNull.INSTANCE;
        }

        JsonArray jsonArray = new JsonArray();

        for (ContextAwarePredicate contextAwarePredicate : predicates) {
            jsonArray.add(contextAwarePredicate.toJson());
        }

        return jsonArray;
    }
}

