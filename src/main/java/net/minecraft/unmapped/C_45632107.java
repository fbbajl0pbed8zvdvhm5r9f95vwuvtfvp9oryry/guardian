package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.commons.lang3.ArrayUtils;

public abstract class C_45632107 extends LootPoolEntry {
    protected final int f_73688763;
    protected final int f_67959597;
    protected final LootItemCondition[] f_98358671;
    private final BiFunction<ItemStack, LootContext, ItemStack> f_48809138;
    private final C_55419898 f_41629582 = new C_45632107.C_29063559() {
        @Override
        public void m_45755635(Consumer<ItemStack> consumer, LootContext lootContext) {
            C_45632107.this.m_68996349(LootItemCondition.m_85963548(C_45632107.this.f_48809138, consumer, lootContext), lootContext);
        }
    };

    protected C_45632107(int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(lootEntityPropertys);
        this.f_73688763 = i;
        this.f_67959597 = j;
        this.f_98358671 = lootItemConditions;
        this.f_48809138 = LootItemFunctions.m_56479855(lootItemConditions);
    }

    @Override
    public void m_45896906(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        super.m_45896906(c_16997094, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_98358671.length; i++) {
            this.f_98358671[i].m_97027421(c_16997094.m_45572165(".functions[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected abstract void m_68996349(Consumer<ItemStack> consumer, LootContext lootContext);

    @Override
    public boolean m_25495678(LootContext lootContext, Consumer<C_55419898> consumer) {
        if (this.m_04068947(lootContext)) {
            consumer.accept(this.f_41629582);
            return true;
        } else {
            return false;
        }
    }

    public static C_45632107.C_52270626<?> m_74389053(C_45632107.C_16789148 c_16789148) {
        return new C_45632107.C_82181292(c_16789148);
    }

    @FunctionalInterface
    public interface C_16789148 {
        C_45632107 m_37541925(int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions);
    }

    public abstract class C_29063559 implements C_55419898 {
        protected C_29063559() {
        }

        @Override
        public int m_41608681(float f) {
            return Math.max(MathHelper.floor(C_45632107.this.f_73688763 + C_45632107.this.f_67959597 * f), 0);
        }
    }

    public abstract static class C_52270626<T extends C_45632107.C_52270626<T>> extends LootPoolEntry.C_09689338<T> implements C_53726905<T> {
        protected int f_13712375 = 1;
        protected int f_94426434 = 0;
        private final List<LootItemCondition> f_43177827 = Lists.newArrayList();

        public T m_09421508(LootItemCondition.C_08154023 c_08154023) {
            this.f_43177827.add(c_08154023.m_85566975());
            return this.m_69591385();
        }

        protected LootItemCondition[] m_01120531() {
            return this.f_43177827.toArray(new LootItemCondition[0]);
        }

        public T m_38569130(int i) {
            this.f_13712375 = i;
            return this.m_69591385();
        }

        public T m_69994088(int i) {
            this.f_94426434 = i;
            return this.m_69591385();
        }
    }

    public abstract static class C_63459144<T extends C_45632107> extends LootPoolEntry.Serializer<T> {
        public C_63459144(Identifier identifier, Class<T> class_) {
            super(identifier, class_);
        }

        public void m_84310135(JsonObject jsonObject, T c_45632107, JsonSerializationContext jsonSerializationContext) {
            if (c_45632107.f_73688763 != 1) {
                jsonObject.addProperty("weight", c_45632107.f_73688763);
            }

            if (c_45632107.f_67959597 != 0) {
                jsonObject.addProperty("quality", c_45632107.f_67959597);
            }

            if (!ArrayUtils.isEmpty(c_45632107.f_98358671)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(c_45632107.f_98358671));
            }
        }

        public final T m_62088107(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "weight", 1);
            int j = JsonUtils.getIntegerOrDefault(jsonObject, "quality", 0);
            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "functions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            return this.m_59527009(jsonObject, jsonDeserializationContext, i, j, lootEntityPropertys, lootItemConditions);
        }

        protected abstract T m_59527009(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        );
    }

    static class C_82181292 extends C_45632107.C_52270626<C_45632107.C_82181292> {
        private final C_45632107.C_16789148 f_70434494;

        public C_82181292(C_45632107.C_16789148 c_16789148) {
            this.f_70434494 = c_16789148;
        }

        protected C_45632107.C_82181292 m_94117378() {
            return this;
        }

        @Override
        public LootPoolEntry m_28485357() {
            return this.f_70434494.m_37541925(this.f_13712375, this.f_94426434, this.m_38227923(), this.m_01120531());
        }
    }
}

