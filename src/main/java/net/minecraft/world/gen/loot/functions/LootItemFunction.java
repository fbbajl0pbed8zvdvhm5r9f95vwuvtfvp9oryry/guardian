package net.minecraft.world.gen.loot.functions;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_54245947;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.commons.lang3.ArrayUtils;

public abstract class LootItemFunction implements LootItemCondition {
    protected final LootEntityProperty[] conditions;
    private final Predicate<LootContext> predicate;

    protected LootItemFunction(LootEntityProperty[] lootEntityPropertys) {
        this.conditions = lootEntityPropertys;
        this.predicate = LootItemConditions.m_69722313(lootEntityPropertys);
    }

    public final ItemStack apply(ItemStack itemStack, LootContext lootContext) {
        return this.predicate.test(lootContext) ? this.run(itemStack, lootContext) : itemStack;
    }

    protected abstract ItemStack run(ItemStack itemStack, LootContext lootContext);

    @Override
    public void m_97027421(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        LootItemCondition.super.m_97027421(c_16997094, function, set, lootContextParameterSet);

        for (int i = 0; i < this.conditions.length; i++) {
            this.conditions[i].m_97027421(c_16997094.m_45572165(".conditions[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected static LootItemFunction.C_16118229<?> m_79190698(Function<LootEntityProperty[], LootItemCondition> function) {
        return new LootItemFunction.Serializer(function);
    }

    public abstract static class C_16118229<T extends LootItemFunction.C_16118229<T>> implements LootItemCondition.C_08154023, C_54245947<T> {
        private final List<LootEntityProperty> f_79920795 = Lists.newArrayList();

        public T m_40608284(LootEntityProperty.C_99902508 c_99902508) {
            this.f_79920795.add(c_99902508.m_77536444());
            return this.m_83686808();
        }

        public final T m_49831621() {
            return this.m_83686808();
        }

        protected abstract T m_83686808();

        protected LootEntityProperty[] m_16731334() {
            return this.f_79920795.toArray(new LootEntityProperty[0]);
        }
    }

    public abstract static class C_95443618<T extends LootItemFunction> extends LootItemCondition.C_14810642<T> {
        public C_95443618(Identifier identifier, Class<T> class_) {
            super(identifier, class_);
        }

        public void m_11586994(JsonObject jsonObject, T lootItemFunction, JsonSerializationContext jsonSerializationContext) {
            if (!ArrayUtils.isEmpty(lootItemFunction.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootItemFunction.conditions));
            }
        }

        public final T m_75007860(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LootEntityProperty[] lootEntityPropertys = JsonUtils.deserializeOrDefault(
                jsonObject, "conditions", new LootEntityProperty[0], jsonDeserializationContext, LootEntityProperty[].class
            );
            return this.m_79166630(jsonObject, jsonDeserializationContext, lootEntityPropertys);
        }

        public abstract T m_79166630(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys);
    }

    static final class Serializer extends LootItemFunction.C_16118229<LootItemFunction.Serializer> {
        private final Function<LootEntityProperty[], LootItemCondition> f_43385938;

        public Serializer(Function<LootEntityProperty[], LootItemCondition> function) {
            this.f_43385938 = function;
        }

        protected LootItemFunction.Serializer m_97359410() {
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return this.f_43385938.apply(this.m_16731334());
        }
    }
}

