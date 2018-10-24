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

public class C_1019343 implements LootEntityProperty {
    private final LootEntityProperty f_9089624;

    private C_1019343(LootEntityProperty lootEntityProperty) {
        this.f_9089624 = lootEntityProperty;
    }

    public final boolean test(LootContext lootContext) {
        return !this.f_9089624.test(lootContext);
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return this.f_9089624.m_1947393();
    }

    @Override
    public void m_9901852(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        LootEntityProperty.super.m_9901852(c_1059317, function, set, lootContextParameterSet);
        this.f_9089624.m_9901852(c_1059317, function, set, lootContextParameterSet);
    }

    public static LootEntityProperty.C_4630898 m_8939612(LootEntityProperty.C_4630898 c_4630898) {
        C_1019343 c_1019343 = new C_1019343(c_4630898.build());
        return () -> c_1019343;
    }

    public static class C_0314589 extends LootEntityProperty.C_8711434<C_1019343> {
        public C_0314589() {
            super(new Identifier("inverted"), C_1019343.class);
        }

        public void m_7088413(JsonObject jsonObject, C_1019343 c_1019343, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("term", jsonSerializationContext.serialize(c_1019343.f_9089624));
        }

        public C_1019343 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LootEntityProperty lootEntityProperty = JsonUtils.deserialize(jsonObject, "term", jsonDeserializationContext, LootEntityProperty.class);
            return new C_1019343(lootEntityProperty);
        }
    }
}

