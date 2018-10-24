package net.minecraft.world.gen.loot;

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
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1018704;
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_1248227;
import net.minecraft.unmapped.C_1372895;
import net.minecraft.unmapped.C_2686562;
import net.minecraft.unmapped.C_5539692;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.mutable.MutableInt;

public class LootPool {
    private final LootPoolEntry[] entryContainers;
    private final LootEntityProperty[] f_5337820;
    private final Predicate<LootContext> f_3610803;
    private final LootItemCondition[] conditions;
    private final BiFunction<ItemStack, LootContext, ItemStack> f_6197231;
    private final C_1018704 rools;
    private final RandomNumberBounds bonusRolls;

    private LootPool(
        LootPoolEntry[] lootPoolEntrys,
        LootEntityProperty[] lootEntityPropertys,
        LootItemCondition[] lootItemConditions,
        C_1018704 c_1018704,
        RandomNumberBounds randomNumberBounds
    ) {
        this.entryContainers = lootPoolEntrys;
        this.f_5337820 = lootEntityPropertys;
        this.f_3610803 = LootItemConditions.m_0912966(lootEntityPropertys);
        this.conditions = lootItemConditions;
        this.f_6197231 = LootItemFunctions.m_7446558(lootItemConditions);
        this.rools = c_1018704;
        this.bonusRolls = randomNumberBounds;
    }

    private void addRandomItem(Consumer<ItemStack> consumer, LootContext lootContext) {
        Random random = lootContext.getRandom();
        List<C_2686562> list = Lists.newArrayList();
        MutableInt mutableInt = new MutableInt();

        for (LootPoolEntry lootPoolEntry : this.entryContainers) {
            lootPoolEntry.expand(lootContext, c_2686562x -> {
                int i = c_2686562x.m_1372282(lootContext.getLuck());
                if (i > 0) {
                    list.add(c_2686562x);
                    mutableInt.add(i);
                }
            });
        }

        int i = list.size();
        if (mutableInt.intValue() != 0 && i != 0) {
            if (i == 1) {
                list.get(0).m_9680062(consumer, lootContext);
            } else {
                int j = random.nextInt(mutableInt.intValue());

                for (C_2686562 c_2686562 : list) {
                    j -= c_2686562.m_1372282(lootContext.getLuck());
                    if (j < 0) {
                        c_2686562.m_9680062(consumer, lootContext);
                        return;
                    }
                }
            }
        }
    }

    public void addRandomItems(Consumer<ItemStack> consumer, LootContext lootContext) {
        if (this.f_3610803.test(lootContext)) {
            Consumer<ItemStack> consumer2 = LootItemCondition.m_4611274(this.f_6197231, consumer, lootContext);
            Random random = lootContext.getRandom();
            int i = this.rools.getInt(random) + MathHelper.floor(this.bonusRolls.getFloat(random) * lootContext.getLuck());

            for (int j = 0; j < i; j++) {
                this.addRandomItem(consumer2, lootContext);
            }
        }
    }

    public void m_7105003(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        for (int i = 0; i < this.f_5337820.length; i++) {
            this.f_5337820[i].m_9901852(c_1059317.m_8655495(".condition[" + i + "]"), function, set, lootContextParameterSet);
        }

        for (int j = 0; j < this.conditions.length; j++) {
            this.conditions[j].m_9901852(c_1059317.m_8655495(".functions[" + j + "]"), function, set, lootContextParameterSet);
        }

        for (int k = 0; k < this.entryContainers.length; k++) {
            this.entryContainers[k].m_3932842(c_1059317.m_8655495(".entries[" + k + "]"), function, set, lootContextParameterSet);
        }
    }

    public static LootPool.C_4154009 m_1751991() {
        return new LootPool.C_4154009();
    }

    public static class C_4154009 implements C_1372895<LootPool.C_4154009>, C_1248227<LootPool.C_4154009> {
        private final List<LootPoolEntry> f_5156902 = Lists.newArrayList();
        private final List<LootEntityProperty> f_6788425 = Lists.newArrayList();
        private final List<LootItemCondition> f_5338229 = Lists.newArrayList();
        private C_1018704 f_1590914 = new RandomNumberBounds(1.0F);
        private RandomNumberBounds f_4852935 = new RandomNumberBounds(0.0F, 0.0F);

        public LootPool.C_4154009 m_1978498(C_1018704 c_1018704) {
            this.f_1590914 = c_1018704;
            return this;
        }

        public LootPool.C_4154009 m_8253250() {
            return this;
        }

        public LootPool.C_4154009 m_1067004(LootPoolEntry.C_6897528<?> c_6897528) {
            this.f_5156902.add(c_6897528.m_7349783());
            return this;
        }

        public LootPool.C_4154009 m_3259801(LootEntityProperty.C_4630898 c_4630898) {
            this.f_6788425.add(c_4630898.build());
            return this;
        }

        public LootPool.C_4154009 m_3536775(LootItemCondition.C_8596756 c_8596756) {
            this.f_5338229.add(c_8596756.m_4840689());
            return this;
        }

        public LootPool m_8410020() {
            if (this.f_1590914 == null) {
                throw new IllegalArgumentException("Rolls not set");
            } else {
                return new LootPool(
                    this.f_5156902.toArray(new LootPoolEntry[0]),
                    this.f_6788425.toArray(new LootEntityProperty[0]),
                    this.f_5338229.toArray(new LootItemCondition[0]),
                    this.f_1590914,
                    this.f_4852935
                );
            }
        }
    }

    public static class Serializer implements JsonDeserializer<LootPool>, JsonSerializer<LootPool> {
        public LootPool deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot pool");
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "entries", jsonDeserializationContext, LootPoolEntry[].class);
            LootEntityProperty[] lootEntityPropertys = JsonUtils.deserializeOrDefault(
                jsonObject, "conditions", new LootEntityProperty[0], jsonDeserializationContext, LootEntityProperty[].class
            );
            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "functions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            C_1018704 c_1018704 = C_5539692.m_3257235(jsonObject.get("rolls"), jsonDeserializationContext);
            RandomNumberBounds randomNumberBounds = JsonUtils.deserializeOrDefault(
                jsonObject, "bonus_rolls", new RandomNumberBounds(0.0F, 0.0F), jsonDeserializationContext, RandomNumberBounds.class
            );
            return new LootPool(lootPoolEntrys, lootEntityPropertys, lootItemConditions, c_1018704, randomNumberBounds);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("rolls", C_5539692.m_2278500(lootPool.rools, jsonSerializationContext));
            jsonObject.add("entries", jsonSerializationContext.serialize(lootPool.entryContainers));
            if (lootPool.bonusRolls.getMin() != 0.0F && lootPool.bonusRolls.getMax() != 0.0F) {
                jsonObject.add("bonus_rolls", jsonSerializationContext.serialize(lootPool.bonusRolls));
            }

            if (!ArrayUtils.isEmpty(lootPool.f_5337820)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.f_5337820));
            }

            if (!ArrayUtils.isEmpty(lootPool.conditions)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            return jsonObject;
        }
    }
}

