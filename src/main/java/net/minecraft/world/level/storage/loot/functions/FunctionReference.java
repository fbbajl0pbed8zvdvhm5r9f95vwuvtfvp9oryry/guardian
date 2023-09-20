package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class FunctionReference extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<FunctionReference> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(ResourceLocation.CODEC.fieldOf("name").forGetter(functionReference -> functionReference.name))
            .apply(instance, FunctionReference::new)
    );
    private final ResourceLocation name;

    private FunctionReference(List<LootItemCondition> conditions, ResourceLocation name) {
        super(conditions);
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
                    lootItemFunction -> lootItemFunction.validate(context.enterElement(".{" + this.name + "}", lootDataId)),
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
        return simpleBuilder(list -> new FunctionReference(list, name));
    }
}

