package net.minecraft.world.level.storage.loot.predicates;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.ValidationContext;
import org.slf4j.Logger;

/**
 * A LootItemCondition that refers to another LootItemCondition by its ID.
 */
public class ConditionReference implements LootItemCondition {
    private static final Logger LOGGER = LogUtils.getLogger();
    final ResourceLocation name;

    ConditionReference(ResourceLocation name) {
        this.name = name;
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.REFERENCE;
    }

    /**
     * Validate that this object is used correctly according to the given ValidationContext.
     */
    @Override
    public void validate(ValidationContext context) {
        LootDataId<LootItemCondition> lootDataId = new LootDataId<>(LootDataType.PREDICATE, this.name);
        if (context.hasVisitedElement(lootDataId)) {
            context.reportProblem("Condition " + this.name + " is recursively called");
        } else {
            LootItemCondition.super.validate(context);
            context.resolver()
                .getElementOptional(lootDataId)
                .ifPresentOrElse(
                    condition -> condition.validate(context.enterElement(".{" + this.name + "}", lootDataId)),
                    () -> context.reportProblem("Unknown condition table called " + this.name)
                );
        }
    }

    public boolean test(LootContext context) {
        LootItemCondition lootItemCondition = context.getResolver().getElement(LootDataType.PREDICATE, this.name);
        if (lootItemCondition == null) {
            LOGGER.warn("Tried using unknown condition table called {}", this.name);
            return false;
        }

        LootContext.VisitedEntry<?> visitedEntry = LootContext.createVisitedEntry(lootItemCondition);
        if (context.pushVisitedElement(visitedEntry)) {
            try {
                return lootItemCondition.test(context);
            } finally {
                context.popVisitedElement(visitedEntry);
            }
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
            return false;
        }
    }

    public static LootItemCondition.Builder conditionReference(ResourceLocation referencedCondition) {
        return () -> new ConditionReference(referencedCondition);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<ConditionReference> {
        public void serialize(JsonObject jsonObject, ConditionReference conditionReference, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("name", conditionReference.name.toString());
        }

        public ConditionReference deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "name"));
            return new ConditionReference(resourceLocation);
        }
    }
}

