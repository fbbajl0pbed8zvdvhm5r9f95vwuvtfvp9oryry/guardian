package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.advancement.criterion.DamageSourcePredicate;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_68137319 implements LootEntityProperty {
    private final DamageSourcePredicate f_94650638;

    private C_68137319(DamageSourcePredicate damageSourcePredicate) {
        this.f_94650638 = damageSourcePredicate;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.POSITION, LootContextParameters.DAMAGE_SOURCE);
    }

    public boolean test(LootContext lootContext) {
        DamageSource damageSource = lootContext.m_16290666(LootContextParameters.DAMAGE_SOURCE);
        BlockPos blockPos = lootContext.m_16290666(LootContextParameters.POSITION);
        return blockPos != null && damageSource != null && this.f_94650638.m_23326386(lootContext.getWorld(), new Vec3d(blockPos), damageSource);
    }

    public static LootEntityProperty.C_99902508 m_26686643(DamageSourcePredicate.Instance instance) {
        return () -> new C_68137319(instance.build());
    }

    public static class C_40185333 extends LootEntityProperty.C_76358819<C_68137319> {
        protected C_40185333() {
            super(new Identifier("damage_source_properties"), C_68137319.class);
        }

        public void m_77653945(JsonObject jsonObject, C_68137319 c_68137319, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", c_68137319.f_94650638.toJson());
        }

        public C_68137319 m_03600782(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            DamageSourcePredicate damageSourcePredicate = DamageSourcePredicate.fromJson(jsonObject.get("predicate"));
            return new C_68137319(damageSourcePredicate);
        }
    }
}

