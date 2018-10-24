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

public class C_42477952 implements LootEntityProperty {
    private final LootContext.EntityTarget f_29222068;

    private C_42477952(LootContext.EntityTarget entityTarget) {
        this.f_29222068 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(this.f_29222068.m_08857173());
    }

    public boolean test(LootContext lootContext) {
        return lootContext.m_90953964(this.f_29222068.m_08857173());
    }

    public static LootEntityProperty.C_99902508 m_57116086(LootContext.EntityTarget entityTarget) {
        return () -> new C_42477952(entityTarget);
    }

    public static class C_20314695 extends LootEntityProperty.C_76358819<C_42477952> {
        protected C_20314695() {
            super(new Identifier("entity_present"), C_42477952.class);
        }

        public void m_43071609(JsonObject jsonObject, C_42477952 c_42477952, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("entity", jsonSerializationContext.serialize(c_42477952.f_29222068));
        }

        public C_42477952 m_77842411(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new C_42477952(JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class));
        }
    }
}

