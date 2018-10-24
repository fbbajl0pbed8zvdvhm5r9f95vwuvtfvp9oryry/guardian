package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_37488498 implements LootEntityProperty {
    private final LootEntityProperty f_24659434;

    private C_37488498(LootEntityProperty lootEntityProperty) {
        this.f_24659434 = lootEntityProperty;
    }

    public final boolean test(LootContext lootContext) {
        return !this.f_24659434.test(lootContext);
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return this.f_24659434.m_82123560();
    }

    @Override
    public void m_97027421(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        LootEntityProperty.super.m_97027421(c_16997094, function, set, lootContextParameterSet);
        this.f_24659434.m_97027421(c_16997094, function, set, lootContextParameterSet);
    }

    public static LootEntityProperty.C_99902508 m_84983728(LootEntityProperty.C_99902508 c_99902508) {
        C_37488498 c_37488498 = new C_37488498(c_99902508.m_77536444());
        return () -> c_37488498;
    }

    public static class C_64098146 extends LootEntityProperty.C_76358819<C_37488498> {
        public C_64098146() {
            super(new Identifier("inverted"), C_37488498.class);
        }

        public void m_49723767(JsonObject jsonObject, C_37488498 c_37488498, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("term", jsonSerializationContext.serialize(c_37488498.f_24659434));
        }

        public C_37488498 m_54405909(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LootEntityProperty lootEntityProperty = JsonUtils.deserialize(jsonObject, "term", jsonDeserializationContext, LootEntityProperty.class);
            return new C_37488498(lootEntityProperty);
        }
    }
}

