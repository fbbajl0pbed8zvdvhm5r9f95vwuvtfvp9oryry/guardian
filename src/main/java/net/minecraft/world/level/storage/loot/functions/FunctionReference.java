package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.App;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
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
    public static final Codec<FunctionReference> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and((App)ResourceLocation.CODEC.fieldOf("name").forGetter((functionReference) -> {
            return functionReference.name;
        })).apply(instance, (BiFunction)(FunctionReference::new));
    });
    private final ResourceLocation name;

    private FunctionReference(List<LootItemCondition> list, ResourceLocation resourceLocation) {
        super(list);
        this.name = resourceLocation;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.REFERENCE;
    }

    public void validate(ValidationContext validationContext) {
        LootDataId<LootItemFunction> lootDataId = new LootDataId(LootDataType.MODIFIER, this.name);
        if (validationContext.hasVisitedElement(lootDataId)) {
            validationContext.reportProblem("Function " + this.name + " is recursively called");
        } else {
            super.validate(validationContext);
            validationContext.resolver().getElementOptional(lootDataId).ifPresentOrElse((lootItemFunction) -> {
                lootItemFunction.validate(validationContext.enterElement(".{" + this.name + "}", lootDataId));
            }, () -> {
                validationContext.reportProblem("Unknown function table called " + this.name);
            });
        }
    }

    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        LootItemFunction lootItemFunction = (LootItemFunction)lootContext.getResolver().getElement(LootDataType.MODIFIER, this.name);
        if (lootItemFunction == null) {
            LOGGER.warn((String)"Unknown function: {}", (Object)this.name);
            return itemStack;
        } else {
            LootContext.VisitedEntry<?> visitedEntry = LootContext.createVisitedEntry(lootItemFunction);
            if (lootContext.pushVisitedElement(visitedEntry)) {
                ItemStack var5;
                try {
                    var5 = (ItemStack)lootItemFunction.apply(itemStack, lootContext);
                } finally {
                    lootContext.popVisitedElement(visitedEntry);
                }

                return var5;
            } else {
                LOGGER.warn("Detected infinite loop in loot tables");
                return itemStack;
            }
        }
    }

    public static LootItemConditionalFunction.Builder<?> functionReference(ResourceLocation resourceLocation) {
        return simpleBuilder((list) -> {
            return new FunctionReference(list, resourceLocation);
        });
    }
}

