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

public class C_54551586 implements LootEntityProperty {
    private static final C_54551586 f_89611296 = new C_54551586();

    private C_54551586() {
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.EXPLOSION_RADIUS);
    }

    public boolean test(LootContext lootContext) {
        Float float_ = lootContext.m_16290666(LootContextParameters.EXPLOSION_RADIUS);
        if (float_ != null) {
            Random random = lootContext.getRandom();
            float f = 1.0F / float_;
            return random.nextFloat() <= f;
        } else {
            return true;
        }
    }

    public static LootEntityProperty.C_99902508 m_49659609() {
        return () -> f_89611296;
    }

    public static class C_90323668 extends LootEntityProperty.C_76358819<C_54551586> {
        protected C_90323668() {
            super(new Identifier("survives_explosion"), C_54551586.class);
        }

        public void m_79144743(JsonObject jsonObject, C_54551586 c_54551586, JsonSerializationContext jsonSerializationContext) {
        }

        public C_54551586 m_80283671(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return C_54551586.f_89611296;
        }
    }
}

