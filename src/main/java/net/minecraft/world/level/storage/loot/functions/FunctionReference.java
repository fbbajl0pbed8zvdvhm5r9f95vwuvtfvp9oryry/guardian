package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class FunctionReference extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    final ResourceLocation name;

    FunctionReference(LootItemCondition[] predicates, ResourceLocation name) {
        super(predicates);
        this.name = name;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.REFERENCE;
    }

    /**
     * Validate that this object is used correctly according to the given ValidationContext.
     */
    @Override
    public void validate(ValidationContext context) {
        LootDataId<LootItemFunction> lootDataId = new LootDataId<>(LootDataType.MODIFIER, this.name);
        if (context.hasVisitedElement(lootDataId)) {
            context.reportProblem("Function " + this.name + " is recursively called");
        } else {
            super.validate(context);
            context.resolver()
                .getElementOptional(lootDataId)
                .ifPresentOrElse(
                    modifier -> modifier.validate(context.enterElement(".{" + this.name + "}", lootDataId)),
                    () -> context.reportProblem("Unknown function table called " + this.name)
                );
        }
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        LootItemFunction lootItemFunction = context.getResolver().getElement(LootDataType.MODIFIER, this.name);
        if (lootItemFunction == null) {
            LOGGER.warn("Unknown function: {}", this.name);
            return stack;
        }

        LootContext.VisitedEntry<?> visitedEntry = LootContext.createVisitedEntry(lootItemFunction);
        if (context.pushVisitedElement(visitedEntry)) {
            try {
                return lootItemFunction.apply(stack, context);
            } finally {
                context.popVisitedElement(visitedEntry);
            }
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
            return stack;
        }
    }

    public static LootItemConditionalFunction.Builder<?> functionReference(ResourceLocation name) {
        return simpleBuilder(conditions -> new FunctionReference(conditions, name));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<FunctionReference> {
        public void serialize(JsonObject jsonObject, FunctionReference functionReference, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("name", functionReference.name.toString());
        }

        public FunctionReference deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "name"));
            return new FunctionReference(lootItemConditions, resourceLocation);
        }
    }
}

