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
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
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

    private LootPool(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions, LootItemFunction[] lootItemFunctions, RandomIntGenerator randomIntGenerator, RandomValueBounds randomValueBounds) {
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
        LootPoolEntryContainer[] var6 = this.entries;
        int j = var6.length;

        for(int var8 = 0; var8 < j; ++var8) {
            LootPoolEntryContainer lootPoolEntryContainer = var6[var8];
            lootPoolEntryContainer.expand(lootContext, (lootPoolEntryx) -> {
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
                ((LootPoolEntry)list.get(0)).createItemStack(consumer, lootContext);
            } else {
                j = random.nextInt(mutableInt.intValue());
                Iterator var11 = list.iterator();

                LootPoolEntry lootPoolEntry;
                do {
                    if (!var11.hasNext()) {
                        return;
                    }

                    lootPoolEntry = (LootPoolEntry)var11.next();
                    j -= lootPoolEntry.getWeight(lootContext.getLuck());
                } while(j >= 0);

                lootPoolEntry.createItemStack(consumer, lootContext);
            }
        }
    }

    public void addRandomItems(Consumer<ItemStack> consumer, LootContext lootContext) {
        if (this.compositeCondition.test(lootContext)) {
            Consumer<ItemStack> consumer2 = LootItemFunction.decorate(this.compositeFunction, consumer, lootContext);
            Random random = lootContext.getRandom();
            int i = this.rolls.getInt(random) + Mth.floor(this.bonusRolls.getFloat(random) * lootContext.getLuck());

            for(int j = 0; j < i; ++j) {
                this.addRandomItem(consumer2, lootContext);
            }

        }
    }

    public void validate(LootTableProblemCollector lootTableProblemCollector, Function<ResourceLocation, LootTable> function, Set<ResourceLocation> set, LootContextParamSet lootContextParamSet) {
        int k;
        for(k = 0; k < this.conditions.length; ++k) {
            this.conditions[k].validate(lootTableProblemCollector.forChild(".condition[" + k + "]"), function, set, lootContextParamSet);
        }

        for(k = 0; k < this.functions.length; ++k) {
            this.functions[k].validate(lootTableProblemCollector.forChild(".functions[" + k + "]"), function, set, lootContextParamSet);
        }

        for(k = 0; k < this.entries.length; ++k) {
            this.entries[k].validate(lootTableProblemCollector.forChild(".entries[" + k + "]"), function, set, lootContextParamSet);
        }

    }

    public static Builder lootPool() {
        return new Builder();
    }

    public static class Serializer implements JsonDeserializer<LootPool>, JsonSerializer<LootPool> {
        public LootPool deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "loot pool");
            LootPoolEntryContainer[] lootPoolEntryContainers = (LootPoolEntryContainer[])GsonHelper.getAsObject(jsonObject, "entries", jsonDeserializationContext, LootPoolEntryContainer[].class);
            LootItemCondition[] lootItemConditions = (LootItemCondition[])GsonHelper.getAsObject(jsonObject, "conditions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class);
            LootItemFunction[] lootItemFunctions = (LootItemFunction[])GsonHelper.getAsObject(jsonObject, "functions", new LootItemFunction[0], jsonDeserializationContext, LootItemFunction[].class);
            RandomIntGenerator randomIntGenerator = RandomIntGenerators.deserialize(jsonObject.get("rolls"), jsonDeserializationContext);
            RandomValueBounds randomValueBounds = (RandomValueBounds)GsonHelper.getAsObject(jsonObject, "bonus_rolls", new RandomValueBounds(0.0F, 0.0F), jsonDeserializationContext, RandomValueBounds.class);
            return new LootPool(lootPoolEntryContainers, lootItemConditions, lootItemFunctions, randomIntGenerator, randomValueBounds);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("rolls", RandomIntGenerators.serialize(lootPool.rolls, jsonSerializationContext));
            jsonObject.add("entries", jsonSerializationContext.serialize(lootPool.entries));
            if (lootPool.bonusRolls.getMin() != 0.0F && lootPool.bonusRolls.getMax() != 0.0F) {
                jsonObject.add("bonus_rolls", jsonSerializationContext.serialize(lootPool.bonusRolls));
            }

            if (!ArrayUtils.isEmpty((Object[])lootPool.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            if (!ArrayUtils.isEmpty((Object[])lootPool.functions)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootPool.functions));
            }

            return jsonObject;
        }
    }

    public static class Builder implements FunctionUserBuilder<Builder>, ConditionUserBuilder<Builder> {
        private final List<LootPoolEntryContainer> entries = Lists.newArrayList();
        private final List<LootItemCondition> conditions = Lists.newArrayList();
        private final List<LootItemFunction> functions = Lists.newArrayList();
        private RandomIntGenerator rolls = new RandomValueBounds(1.0F);
        private RandomValueBounds bonusRolls = new RandomValueBounds(0.0F, 0.0F);

        public Builder setRolls(RandomIntGenerator randomIntGenerator) {
            this.rolls = randomIntGenerator;
            return this;
        }

        public Builder unwrap() {
            return this;
        }

        public Builder add(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add(builder.build());
            return this;
        }

        public Builder when(LootItemCondition.Builder builder) {
            this.conditions.add(builder.build());
            return this;
        }

        public Builder apply(LootItemFunction.Builder builder) {
            this.functions.add(builder.build());
            return this;
        }

        public LootPool build() {
            if (this.rolls == null) {
                throw new IllegalArgumentException("Rolls not set");
            } else {
                return new LootPool((LootPoolEntryContainer[])this.entries.toArray(new LootPoolEntryContainer[0]), (LootItemCondition[])this.conditions.toArray(new LootItemCondition[0]), (LootItemFunction[])this.functions.toArray(new LootItemFunction[0]), this.rolls, this.bonusRolls);
            }
        }
    }
}

