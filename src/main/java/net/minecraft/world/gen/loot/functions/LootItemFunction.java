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
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_1248227;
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
        this.predicate = LootItemConditions.m_0912966(lootEntityPropertys);
    }

    public final ItemStack apply(ItemStack itemStack, LootContext lootContext) {
        return this.predicate.test(lootContext) ? this.run(itemStack, lootContext) : itemStack;
    }

    protected abstract ItemStack run(ItemStack itemStack, LootContext lootContext);

    @Override
    public void m_9901852(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        LootItemCondition.super.m_9901852(c_1059317, function, set, lootContextParameterSet);

        for (int i = 0; i < this.conditions.length; i++) {
            this.conditions[i].m_9901852(c_1059317.m_8655495(".conditions[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected static LootItemFunction.C_0997128<?> m_8166050(Function<LootEntityProperty[], LootItemCondition> function) {
        return new LootItemFunction.Serializer(function);
    }

    public abstract static class C_0997128<T extends LootItemFunction.C_0997128<T>> implements LootItemCondition.C_8596756, C_1248227<T> {
        private final List<LootEntityProperty> f_9400154 = Lists.newArrayList();

        public T m_3259801(LootEntityProperty.C_4630898 c_4630898) {
            this.f_9400154.add(c_4630898.build());
            return this.m_4423247();
        }

        public final T m_8253250() {
            return this.m_4423247();
        }

        protected abstract T m_4423247();

        protected LootEntityProperty[] m_2146175() {
            return this.f_9400154.toArray(new LootEntityProperty[0]);
        }
    }

    public abstract static class C_2184782<T extends LootItemFunction> extends LootItemCondition.C_2492545<T> {
        public C_2184782(Identifier identifier, Class<T> class_) {
            super(identifier, class_);
        }

        public void m_3867471(JsonObject jsonObject, T lootItemFunction, JsonSerializationContext jsonSerializationContext) {
            if (!ArrayUtils.isEmpty(lootItemFunction.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootItemFunction.conditions));
            }
        }

        public final T m_1604062(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LootEntityProperty[] lootEntityPropertys = JsonUtils.deserializeOrDefault(
                jsonObject, "conditions", new LootEntityProperty[0], jsonDeserializationContext, LootEntityProperty[].class
            );
            return this.m_2226714(jsonObject, jsonDeserializationContext, lootEntityPropertys);
        }

        public abstract T m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys);
    }

    static final class Serializer extends LootItemFunction.C_0997128<LootItemFunction.Serializer> {
        private final Function<LootEntityProperty[], LootItemCondition> f_8222429;

        public Serializer(Function<LootEntityProperty[], LootItemCondition> function) {
            this.f_8222429 = function;
        }

        protected LootItemFunction.Serializer m_4423247() {
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return this.f_8222429.apply(this.m_2146175());
        }
    }
}

