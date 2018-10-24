package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_5626112 implements LootEntityProperty {
    private final LootContext.EntityTarget f_0055675;

    private C_5626112(LootContext.EntityTarget entityTarget) {
        this.f_0055675 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(this.f_0055675.m_5118136());
    }

    public boolean test(LootContext lootContext) {
        return lootContext.m_6939901(this.f_0055675.m_5118136());
    }

    public static LootEntityProperty.C_4630898 m_1134523(LootContext.EntityTarget entityTarget) {
        return () -> new C_5626112(entityTarget);
    }

    public static class C_9825281 extends LootEntityProperty.C_8711434<C_5626112> {
        protected C_9825281() {
            super(new Identifier("entity_present"), C_5626112.class);
        }

        public void m_7088413(JsonObject jsonObject, C_5626112 c_5626112, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("entity", jsonSerializationContext.serialize(c_5626112.f_0055675));
        }

        public C_5626112 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new C_5626112(JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class));
        }
    }
}

