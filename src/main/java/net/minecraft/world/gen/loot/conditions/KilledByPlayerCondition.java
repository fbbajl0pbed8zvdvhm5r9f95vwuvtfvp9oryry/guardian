package net.minecraft.world.gen.loot.conditions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class KilledByPlayerCondition implements LootEntityProperty {
    private static final KilledByPlayerCondition inverse = new KilledByPlayerCondition();

    private KilledByPlayerCondition() {
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.LAST_DAMAGE_PLAYER);
    }

    public boolean test(LootContext lootContext) {
        return lootContext.m_90953964(LootContextParameters.LAST_DAMAGE_PLAYER);
    }

    public static LootEntityProperty.C_99902508 m_86173303() {
        return () -> inverse;
    }

    public static class Serializer extends LootEntityProperty.C_76358819<KilledByPlayerCondition> {
        protected Serializer() {
            super(new Identifier("killed_by_player"), KilledByPlayerCondition.class);
        }

        public void m_50628040(JsonObject jsonObject, KilledByPlayerCondition killedByPlayerCondition, JsonSerializationContext jsonSerializationContext) {
        }

        public KilledByPlayerCondition m_42496900(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return KilledByPlayerCondition.inverse;
        }
    }
}

