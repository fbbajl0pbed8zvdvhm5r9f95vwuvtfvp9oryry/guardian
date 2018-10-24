package net.minecraft.world.gen.loot.entries;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_36232424;
import net.minecraft.unmapped.C_54245947;
import net.minecraft.unmapped.C_90560885;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public abstract class LootPoolEntry implements C_90560885 {
    protected final LootEntityProperty[] f_44727441;
    private final Predicate<LootContext> f_04767549;

    protected LootPoolEntry(LootEntityProperty[] lootEntityPropertys) {
        this.f_44727441 = lootEntityPropertys;
        this.f_04767549 = LootItemConditions.m_69722313(lootEntityPropertys);
    }

    public void m_45896906(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        for (int i = 0; i < this.f_44727441.length; i++) {
            this.f_44727441[i].m_97027421(c_16997094.m_45572165(".condition[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected final boolean m_04068947(LootContext lootContext) {
        return this.f_04767549.test(lootContext);
    }

    public abstract static class C_09689338<T extends LootPoolEntry.C_09689338<T>> implements C_54245947<T> {
        private final List<LootEntityProperty> f_02753951 = Lists.newArrayList();

        protected abstract T m_69591385();

        public T m_38904160(LootEntityProperty.C_99902508 c_99902508) {
            this.f_02753951.add(c_99902508.m_77536444());
            return this.m_69591385();
        }

        public final T m_12758129() {
            return this.m_69591385();
        }

        protected LootEntityProperty[] m_38227923() {
            return this.f_02753951.toArray(new LootEntityProperty[0]);
        }

        public C_36232424.C_15234881 m_54230100(LootPoolEntry.C_09689338<?> c_09689338) {
            return new C_36232424.C_15234881(this, c_09689338);
        }

        public abstract LootPoolEntry m_28485357();
    }

    public abstract static class Serializer<T extends LootPoolEntry> {
        private final Identifier f_46217975;
        private final Class<T> f_86459121;

        protected Serializer(Identifier identifier, Class<T> class_) {
            this.f_46217975 = identifier;
            this.f_86459121 = class_;
        }

        public Identifier m_03340777() {
            return this.f_46217975;
        }

        public Class<T> m_82594026() {
            return this.f_86459121;
        }

        public abstract void m_14362560(JsonObject jsonObject, T lootPoolEntry, JsonSerializationContext jsonSerializationContext);

        public abstract T m_97949166(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys);
    }
}

