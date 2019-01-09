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

public abstract class C_1033325 extends LootPoolEntry {
    protected final LootPoolEntry[] f_1308199;
    private final C_4108241 f_8350907;

    protected C_1033325(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootEntityPropertys);
        this.f_1308199 = lootPoolEntrys;
        this.f_8350907 = this.m_1011385(lootPoolEntrys);
    }

    @Override
    public void m_3932842(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        super.m_3932842(c_1059317, function, set, lootContextParameterSet);
        if (this.f_1308199.length == 0) {
            c_1059317.m_8785516("Empty children list");
        }

        for (int i = 0; i < this.f_1308199.length; i++) {
            this.f_1308199[i].m_3932842(c_1059317.m_8655495(".entry[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected abstract C_4108241 m_1011385(C_4108241[] c_4108241s);

    @Override
    public final boolean expand(LootContext lootContext, Consumer<C_2686562> consumer) {
        return !this.m_3873381(lootContext) ? false : this.f_8350907.expand(lootContext, consumer);
    }

    public static <T extends C_1033325> C_1033325.C_8206749<T> m_0859645(Identifier identifier, Class<T> class_, final C_1033325.C_6446256<T> c_6446256) {
        return new C_1033325.C_8206749<T>(identifier, class_) {
            @Override
            protected T m_9390352(
                JsonObject jsonObject,
                JsonDeserializationContext jsonDeserializationContext,
                LootPoolEntry[] lootPoolEntrys,
                LootEntityProperty[] lootEntityPropertys
            ) {
                return c_6446256.create(lootPoolEntrys, lootEntityPropertys);
            }
        };
    }

    @FunctionalInterface
    public interface C_6446256<T extends C_1033325> {
        T create(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys);
    }

    public abstract static class C_8206749<T extends C_1033325> extends LootPoolEntry.Serializer<T> {
        public C_8206749(Identifier identifier, Class<T> class_) {
            super(identifier, class_);
        }

        public void m_7975295(JsonObject jsonObject, T c_1033325, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("children", jsonSerializationContext.serialize(c_1033325.f_1308199));
        }

        public final T m_3740473(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "children", jsonDeserializationContext, LootPoolEntry[].class);
            return this.m_9390352(jsonObject, jsonDeserializationContext, lootPoolEntrys, lootEntityPropertys);
        }

        protected abstract T m_9390352(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            LootPoolEntry[] lootPoolEntrys,
            LootEntityProperty[] lootEntityPropertys
        );
    }
}

