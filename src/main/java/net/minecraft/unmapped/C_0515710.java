package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import java.util.Set;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_0515710 implements LootEntityProperty {
    private static final C_0515710 f_0173544 = new C_0515710();

    private C_0515710() {
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.EXPLOSION_RADIUS);
    }

    public boolean test(LootContext lootContext) {
        Float float_ = lootContext.m_9437712(LootContextParameters.EXPLOSION_RADIUS);
        if (float_ != null) {
            Random random = lootContext.getRandom();
            float f = 1.0F / float_;
            return random.nextFloat() <= f;
        } else {
            return true;
        }
    }

    public static LootEntityProperty.C_4630898 m_0726878() {
        return () -> f_0173544;
    }

    public static class C_6811138 extends LootEntityProperty.C_8711434<C_0515710> {
        protected C_6811138() {
            super(new Identifier("survives_explosion"), C_0515710.class);
        }

        public void m_7088413(JsonObject jsonObject, C_0515710 c_0515710, JsonSerializationContext jsonSerializationContext) {
        }

        public C_0515710 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return C_0515710.f_0173544;
        }
    }
}

