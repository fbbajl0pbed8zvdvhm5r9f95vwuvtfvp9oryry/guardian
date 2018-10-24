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
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.LAST_DAMAGE_PLAYER);
    }

    public boolean test(LootContext lootContext) {
        return lootContext.m_6939901(LootContextParameters.LAST_DAMAGE_PLAYER);
    }

    public static LootEntityProperty.C_4630898 m_4184087() {
        return () -> inverse;
    }

    public static class Serializer extends LootEntityProperty.C_8711434<KilledByPlayerCondition> {
        protected Serializer() {
            super(new Identifier("killed_by_player"), KilledByPlayerCondition.class);
        }

        public void m_7088413(JsonObject jsonObject, KilledByPlayerCondition killedByPlayerCondition, JsonSerializationContext jsonSerializationContext) {
        }

        public KilledByPlayerCondition m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return KilledByPlayerCondition.inverse;
        }
    }
}

