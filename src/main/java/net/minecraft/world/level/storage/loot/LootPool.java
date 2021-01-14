package net.minecraft.world.level.storage.loot;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.mutable.MutableInt;

public class LootPool {
    private final LootPoolEntryContainer[] entries;
    private final LootItemCondition[] conditions;
    private final Predicate<LootContext> compositeCondition;
    private final LootItemFunction[] functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    private final RandomIntGenerator rolls;
    private final RandomValueBounds bonusRolls;

    private LootPool(
        LootPoolEntryContainer[] lootPoolEntryContainers,
        LootItemCondition[] lootItemConditions,
        LootItemFunction[] lootItemFunctions,
        RandomIntGenerator randomIntGenerator,
        RandomValueBounds randomValueBounds
    ) {
        this.entries = lootPoolEntryContainers;
        this.conditions = lootItemConditions;
        this.compositeCondition = LootItemConditions.andConditions(lootItemConditions);
        this.functions = lootItemFunctions;
        this.compositeFunction = LootItemFunctions.compose(lootItemFunctions);
        this.rolls = randomIntGenerator;
        this.bonusRolls = randomValueBounds;
    }

    private void addRandomItem(Consumer<ItemStack> consumer, LootContext lootContext) {
        Random random = lootContext.getRandom();
        List<LootPoolEntry> list = Lists.newArrayList();
        MutableInt mutableInt = new MutableInt();

        for (LootPoolEntryContainer lootPoolEntryContainer : this.entries) {
            lootPoolEntryContainer.expand(lootContext, lootPoolEntryx -> {
                int i = lootPoolEntryx.getWeight(lootContext.getLuck());
                if (i > 0) {
                    list.add(lootPoolEntryx);
                    mutableInt.add(i);
                }
            });
        }

        int i = list.size();
        if (mutableInt.intValue() != 0 && i != 0) {
            if (i == 1) {
                list.get(0).createItemStack(consumer, lootContext);
            } else {
                int j = random.nextInt(mutableInt.intValue());

                for (LootPoolEntry lootPoolEntry : list) {
                    j -= lootPoolEntry.getWeight(lootContext.getLuck());
                    if (j < 0) {
                        lootPoolEntry.createItemStack(consumer, lootContext);
                        return;
                    }
                }
            }
        }
    }

    /**
     * Generate the random items from this LootPool to the given {@code stackConsumer}.
     * This first checks this pool's conditions, generating nothing if they do not match.
     * Then the random items are generated based on the {@link LootPoolEntry LootPoolEntries} in this pool according to the rolls and bonusRools, applying any loot functions.
     */
    public void addRandomItems(Consumer<ItemStack> stackConsumer, LootContext lootContext) {
        if (this.compositeCondition.test(lootContext)) {
            Consumer<ItemStack> consumer = LootItemFunction.decorate(this.compositeFunction, stackConsumer, lootContext);
            Random random = lootContext.getRandom();
            int i = this.rolls.getInt(random) + Mth.floor(this.bonusRolls.getFloat(random) * lootContext.getLuck());

            for (int j = 0; j < i; j++) {
                this.addRandomItem(consumer, lootContext);
            }
        }
    }

    /**
     * Validate this LootPool according to the given context.
     */
    public void validate(ValidationContext context) {
        for (int i = 0; i < this.conditions.length; i++) {
            this.conditions[i].validate(context.forChild(".condition[" + i + "]"));
        }

        for (int j = 0; j < this.functions.length; j++) {
            this.functions[j].validate(context.forChild(".functions[" + j + "]"));
        }

        for (int k = 0; k < this.entries.length; k++) {
            this.entries[k].validate(context.forChild(".entries[" + k + "]"));
        }
    }

    public static LootPool.Builder lootPool() {
        return new LootPool.Builder();
    }

    public static class Builder implements FunctionUserBuilder<LootPool.Builder>, ConditionUserBuilder<LootPool.Builder> {
        private final List<LootPoolEntryContainer> entries = Lists.newArrayList();
        private final List<LootItemCondition> conditions = Lists.newArrayList();
        private final List<LootItemFunction> functions = Lists.newArrayList();
        private RandomIntGenerator rolls = new RandomValueBounds(1.0F);
        private RandomValueBounds bonusRolls = new RandomValueBounds(0.0F, 0.0F);

        public LootPool.Builder setRolls(RandomIntGenerator randomIntGenerator) {
            this.rolls = randomIntGenerator;
            return this;
        }

        public LootPool.Builder unwrap() {
            return this;
        }

        public LootPool.Builder add(LootPoolEntryContainer.Builder<?> entriesBuilder) {
            this.entries.add(entriesBuilder.build());
            return this;
        }

        public LootPool.Builder when(LootItemCondition.Builder conditionBuilder) {
            this.conditions.add(conditionBuilder.build());
            return this;
        }

        public LootPool.Builder apply(LootItemFunction.Builder functionBuilder) {
            this.functions.add(functionBuilder.build());
            return this;
        }

        public LootPool build() {
            if (this.rolls == null) {
                throw new IllegalArgumentException("Rolls not set");
            } else {
                return new LootPool(
                    this.entries.toArray(new LootPoolEntryContainer[0]),
                    this.conditions.toArray(new LootItemCondition[0]),
                    this.functions.toArray(new LootItemFunction[0]),
                    this.rolls,
                    this.bonusRolls
                );
            }
        }
    }

    public static class Serializer implements JsonDeserializer<LootPool>, JsonSerializer<LootPool> {
        public LootPool deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "loot pool");
            LootPoolEntryContainer[] lootPoolEntryContainers = GsonHelper.getAsObject(
                jsonObject, "entries", jsonDeserializationContext, LootPoolEntryContainer[].class
            );
            LootItemCondition[] lootItemConditions = GsonHelper.getAsObject(
                jsonObject, "conditions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            LootItemFunction[] lootItemFunctions = GsonHelper.getAsObject(
                jsonObject, "functions", new LootItemFunction[0], jsonDeserializationContext, LootItemFunction[].class
            );
            RandomIntGenerator randomIntGenerator = RandomIntGenerators.deserialize(jsonObject.get("rolls"), jsonDeserializationContext);
            RandomValueBounds randomValueBounds = GsonHelper.getAsObject(
                jsonObject, "bonus_rolls", new RandomValueBounds(0.0F, 0.0F), jsonDeserializationContext, RandomValueBounds.class
            );
            return new LootPool(lootPoolEntryContainers, lootItemConditions, lootItemFunctions, randomIntGenerator, randomValueBounds);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("rolls", RandomIntGenerators.serialize(lootPool.rolls, jsonSerializationContext));
            jsonObject.add("entries", jsonSerializationContext.serialize(lootPool.entries));
            if (lootPool.bonusRolls.getMin() != 0.0F && lootPool.bonusRolls.getMax() != 0.0F) {
                jsonObject.add("bonus_rolls", jsonSerializationContext.serialize(lootPool.bonusRolls));
            }

            if (!ArrayUtils.isEmpty(lootPool.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            if (!ArrayUtils.isEmpty(lootPool.functions)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootPool.functions));
            }

            return jsonObject;
        }
    }
}

