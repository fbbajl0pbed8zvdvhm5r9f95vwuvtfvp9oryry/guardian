package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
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
    public static final Codec<LootTableReference> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(ResourceLocation.CODEC.fieldOf("name").forGetter(lootTableReference -> lootTableReference.name))
            .and(singletonFields(instance))
            .apply(instance, LootTableReference::new)
    );
    private final ResourceLocation name;

    private LootTableReference(ResourceLocation name, int weight, int quality, List<LootItemCondition> conditions, List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.name = name;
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
        return simpleBuilder((i, j, list, list2) -> new LootTableReference(table, i, j, list, list2));
    }
}

