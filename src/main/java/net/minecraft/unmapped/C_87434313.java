package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public abstract class C_87434313 extends LootPoolEntry {
    protected final LootPoolEntry[] f_09358362;
    private final C_90560885 f_60210773;

    protected C_87434313(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootEntityPropertys);
        this.f_09358362 = lootPoolEntrys;
        this.f_60210773 = this.m_40883450(lootPoolEntrys);
    }

    @Override
    public void m_45896906(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        super.m_45896906(c_16997094, function, set, lootContextParameterSet);
        if (this.f_09358362.length == 0) {
            c_16997094.m_42554070("Empty children list");
        }

        for (int i = 0; i < this.f_09358362.length; i++) {
            this.f_09358362[i].m_45896906(c_16997094.m_45572165(".entry[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected abstract C_90560885 m_40883450(C_90560885[] c_90560885s);

    @Override
    public final boolean m_25495678(LootContext lootContext, Consumer<C_55419898> consumer) {
        return !this.m_04068947(lootContext) ? false : this.f_60210773.m_25495678(lootContext, consumer);
    }

    public static <T extends C_87434313> C_87434313.C_32772121<T> m_32917894(Identifier identifier, Class<T> class_, final C_87434313.C_02437563<T> c_02437563) {
        return new C_87434313.C_32772121<T>(identifier, class_) {
            @Override
            protected T m_44560551(
                JsonObject jsonObject,
                JsonDeserializationContext jsonDeserializationContext,
                LootPoolEntry[] lootPoolEntrys,
                LootEntityProperty[] lootEntityPropertys
            ) {
                return c_02437563.m_90663368(lootPoolEntrys, lootEntityPropertys);
            }
        };
    }

    @FunctionalInterface
    public interface C_02437563<T extends C_87434313> {
        T m_90663368(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys);
    }

    public abstract static class C_32772121<T extends C_87434313> extends LootPoolEntry.Serializer<T> {
        public C_32772121(Identifier identifier, Class<T> class_) {
            super(identifier, class_);
        }

        public void m_59556672(JsonObject jsonObject, T c_87434313, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("children", jsonSerializationContext.serialize(c_87434313.f_09358362));
        }

        public final T m_56613649(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "children", jsonDeserializationContext, LootPoolEntry[].class);
            return this.m_44560551(jsonObject, jsonDeserializationContext, lootPoolEntrys, lootEntityPropertys);
        }

        protected abstract T m_44560551(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            LootPoolEntry[] lootPoolEntrys,
            LootEntityProperty[] lootEntityPropertys
        );
    }
}

