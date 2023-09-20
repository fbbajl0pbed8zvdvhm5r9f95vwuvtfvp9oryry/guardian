package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.ValidationContext;
import org.slf4j.Logger;

/**
 * A LootItemCondition that refers to another LootItemCondition by its ID.
 */
public record ConditionReference(ResourceLocation name) implements LootItemCondition {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<ConditionReference> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(ResourceLocation.CODEC.fieldOf("name").forGetter(ConditionReference::name)).apply(instance, ConditionReference::new)
    );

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
                    lootItemCondition -> lootItemCondition.validate(context.enterElement(".{" + this.name + "}", lootDataId)),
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
}

