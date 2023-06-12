package net.minecraft.world.level.storage.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * A loot pool entry container that generates loot by referencing another loot table.
 */
public class LootTableReference extends LootPoolSingletonContainer {
    final ResourceLocation name;

    LootTableReference(ResourceLocation lootTableId, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.name = lootTableId;
    }

    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.REFERENCE;
    }

    /**
     * Generate the loot stacks of this entry.
     * Contrary to the method name this method does not always generate one stack, it can also generate zero or multiple stacks.
     */
    @Override
    public void createItemStack(Consumer<ItemStack> stackConsumer, LootContext lootContext) {
        LootTable lootTable = lootContext.getResolver().getLootTable(this.name);
        lootTable.getRandomItemsRaw(lootContext, stackConsumer);
    }

    @Override
    public void validate(ValidationContext validationContext) {
        LootDataId<LootTable> lootDataId = new LootDataId<>(LootDataType.TABLE, this.name);
        if (validationContext.hasVisitedElement(lootDataId)) {
            validationContext.reportProblem("Table " + this.name + " is recursively called");
        } else {
            super.validate(validationContext);
            validationContext.resolver()
                .getElementOptional(lootDataId)
                .ifPresentOrElse(
                    lootTable -> lootTable.validate(validationContext.enterElement("->{" + this.name + "}", lootDataId)),
                    () -> validationContext.reportProblem("Unknown loot table called " + this.name)
                );
        }
    }

    public static LootPoolSingletonContainer.Builder<?> lootTableReference(ResourceLocation table) {
        return simpleBuilder((i, j, lootItemConditions, lootItemFunctions) -> new LootTableReference(table, i, j, lootItemConditions, lootItemFunctions));
    }

    public static class Serializer extends LootPoolSingletonContainer.Serializer<LootTableReference> {
        public void serializeCustom(JsonObject object, LootTableReference context, JsonSerializationContext conditions) {
            super.serializeCustom(object, context, conditions);
            object.addProperty("name", context.name.toString());
        }

        protected LootTableReference deserialize(
            JsonObject object, JsonDeserializationContext context, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions
        ) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "name"));
            return new LootTableReference(resourceLocation, weight, quality, conditions, functions);
        }
    }
}

