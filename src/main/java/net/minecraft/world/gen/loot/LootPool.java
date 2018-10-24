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
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_31499326;
import net.minecraft.unmapped.C_53726905;
import net.minecraft.unmapped.C_54245947;
import net.minecraft.unmapped.C_55419898;
import net.minecraft.unmapped.C_85645591;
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
    private final LootEntityProperty[] f_94102493;
    private final Predicate<LootContext> f_60223695;
    private final LootItemCondition[] conditions;
    private final BiFunction<ItemStack, LootContext, ItemStack> f_21894232;
    private final C_31499326 rools;
    private final RandomNumberBounds bonusRolls;

    private LootPool(
        LootPoolEntry[] lootPoolEntrys,
        LootEntityProperty[] lootEntityPropertys,
        LootItemCondition[] lootItemConditions,
        C_31499326 c_31499326,
        RandomNumberBounds randomNumberBounds
    ) {
        this.entryContainers = lootPoolEntrys;
        this.f_94102493 = lootEntityPropertys;
        this.f_60223695 = LootItemConditions.m_69722313(lootEntityPropertys);
        this.conditions = lootItemConditions;
        this.f_21894232 = LootItemFunctions.m_56479855(lootItemConditions);
        this.rools = c_31499326;
        this.bonusRolls = randomNumberBounds;
    }

    private void addRandomItem(Consumer<ItemStack> consumer, LootContext lootContext) {
        Random random = lootContext.getRandom();
        List<C_55419898> list = Lists.newArrayList();
        MutableInt mutableInt = new MutableInt();

        for (LootPoolEntry lootPoolEntry : this.entryContainers) {
            lootPoolEntry.m_25495678(lootContext, c_55419898x -> {
                int i = c_55419898x.m_41608681(lootContext.getLuck());
                if (i > 0) {
                    list.add(c_55419898x);
                    mutableInt.add(i);
                }
            });
        }

        int i = list.size();
        if (mutableInt.intValue() != 0 && i != 0) {
            if (i == 1) {
                list.get(0).m_45755635(consumer, lootContext);
            } else {
                int j = random.nextInt(mutableInt.intValue());

                for (C_55419898 c_55419898 : list) {
                    j -= c_55419898.m_41608681(lootContext.getLuck());
                    if (j < 0) {
                        c_55419898.m_45755635(consumer, lootContext);
                        return;
                    }
                }
            }
        }
    }

    public void addRandomItems(Consumer<ItemStack> consumer, LootContext lootContext) {
        if (this.f_60223695.test(lootContext)) {
            Consumer<ItemStack> consumer2 = LootItemCondition.m_85963548(this.f_21894232, consumer, lootContext);
            Random random = lootContext.getRandom();
            int i = this.rools.getInt(random) + MathHelper.floor(this.bonusRolls.getFloat(random) * lootContext.getLuck());

            for (int j = 0; j < i; j++) {
                this.addRandomItem(consumer2, lootContext);
            }
        }
    }

    public void m_02278512(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        for (int i = 0; i < this.f_94102493.length; i++) {
            this.f_94102493[i].m_97027421(c_16997094.m_45572165(".condition[" + i + "]"), function, set, lootContextParameterSet);
        }

        for (int j = 0; j < this.conditions.length; j++) {
            this.conditions[j].m_97027421(c_16997094.m_45572165(".functions[" + j + "]"), function, set, lootContextParameterSet);
        }

        for (int k = 0; k < this.entryContainers.length; k++) {
            this.entryContainers[k].m_45896906(c_16997094.m_45572165(".entries[" + k + "]"), function, set, lootContextParameterSet);
        }
    }

    public static LootPool.C_54232789 m_03575317() {
        return new LootPool.C_54232789();
    }

    public static class C_54232789 implements C_53726905<LootPool.C_54232789>, C_54245947<LootPool.C_54232789> {
        private final List<LootPoolEntry> f_55216816 = Lists.newArrayList();
        private final List<LootEntityProperty> f_68527494 = Lists.newArrayList();
        private final List<LootItemCondition> f_87487505 = Lists.newArrayList();
        private C_31499326 f_13425582 = new RandomNumberBounds(1.0F);
        private RandomNumberBounds f_19482214 = new RandomNumberBounds(0.0F, 0.0F);

        public LootPool.C_54232789 m_57867773(C_31499326 c_31499326) {
            this.f_13425582 = c_31499326;
            return this;
        }

        public LootPool.C_54232789 m_02512903() {
            return this;
        }

        public LootPool.C_54232789 m_37024736(LootPoolEntry.C_09689338<?> c_09689338) {
            this.f_55216816.add(c_09689338.m_28485357());
            return this;
        }

        public LootPool.C_54232789 m_23307571(LootEntityProperty.C_99902508 c_99902508) {
            this.f_68527494.add(c_99902508.m_77536444());
            return this;
        }

        public LootPool.C_54232789 m_90047213(LootItemCondition.C_08154023 c_08154023) {
            this.f_87487505.add(c_08154023.m_85566975());
            return this;
        }

        public LootPool m_02279211() {
            if (this.f_13425582 == null) {
                throw new IllegalArgumentException("Rolls not set");
            } else {
                return new LootPool(
                    this.f_55216816.toArray(new LootPoolEntry[0]),
                    this.f_68527494.toArray(new LootEntityProperty[0]),
                    this.f_87487505.toArray(new LootItemCondition[0]),
                    this.f_13425582,
                    this.f_19482214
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
            C_31499326 c_31499326 = C_85645591.m_14066402(jsonObject.get("rolls"), jsonDeserializationContext);
            RandomNumberBounds randomNumberBounds = JsonUtils.deserializeOrDefault(
                jsonObject, "bonus_rolls", new RandomNumberBounds(0.0F, 0.0F), jsonDeserializationContext, RandomNumberBounds.class
            );
            return new LootPool(lootPoolEntrys, lootEntityPropertys, lootItemConditions, c_31499326, randomNumberBounds);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("rolls", C_85645591.m_04300368(lootPool.rools, jsonSerializationContext));
            jsonObject.add("entries", jsonSerializationContext.serialize(lootPool.entryContainers));
            if (lootPool.bonusRolls.getMin() != 0.0F && lootPool.bonusRolls.getMax() != 0.0F) {
                jsonObject.add("bonus_rolls", jsonSerializationContext.serialize(lootPool.bonusRolls));
            }

            if (!ArrayUtils.isEmpty(lootPool.f_94102493)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.f_94102493));
            }

            if (!ArrayUtils.isEmpty(lootPool.conditions)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            return jsonObject;
        }
    }
}

