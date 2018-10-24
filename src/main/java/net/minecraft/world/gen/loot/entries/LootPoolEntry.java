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
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_1248227;
import net.minecraft.unmapped.C_1565121;
import net.minecraft.unmapped.C_4108241;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public abstract class LootPoolEntry implements C_4108241 {
    protected final LootEntityProperty[] f_8061209;
    private final Predicate<LootContext> f_2627715;

    protected LootPoolEntry(LootEntityProperty[] lootEntityPropertys) {
        this.f_8061209 = lootEntityPropertys;
        this.f_2627715 = LootItemConditions.m_0912966(lootEntityPropertys);
    }

    public void m_3932842(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        for (int i = 0; i < this.f_8061209.length; i++) {
            this.f_8061209[i].m_9901852(c_1059317.m_8655495(".condition[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected final boolean m_3873381(LootContext lootContext) {
        return this.f_2627715.test(lootContext);
    }

    public abstract static class C_6897528<T extends LootPoolEntry.C_6897528<T>> implements C_1248227<T> {
        private final List<LootEntityProperty> f_0768340 = Lists.newArrayList();

        protected abstract T m_3803876();

        public T m_3259801(LootEntityProperty.C_4630898 c_4630898) {
            this.f_0768340.add(c_4630898.build());
            return this.m_3803876();
        }

        public final T m_8253250() {
            return this.m_3803876();
        }

        protected LootEntityProperty[] m_6452808() {
            return this.f_0768340.toArray(new LootEntityProperty[0]);
        }

        public C_1565121.C_1411505 m_9377052(LootPoolEntry.C_6897528<?> c_6897528) {
            return new C_1565121.C_1411505(this, c_6897528);
        }

        public abstract LootPoolEntry m_7349783();
    }

    public abstract static class Serializer<T extends LootPoolEntry> {
        private final Identifier f_4587765;
        private final Class<T> f_2792452;

        protected Serializer(Identifier identifier, Class<T> class_) {
            this.f_4587765 = identifier;
            this.f_2792452 = class_;
        }

        public Identifier m_1988199() {
            return this.f_4587765;
        }

        public Class<T> m_4997354() {
            return this.f_2792452;
        }

        public abstract void m_7975295(JsonObject jsonObject, T lootPoolEntry, JsonSerializationContext jsonSerializationContext);

        public abstract T m_3740473(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys);
    }
}

