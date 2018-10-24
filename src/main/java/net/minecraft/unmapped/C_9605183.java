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

public class C_9605183 implements LootEntityProperty {
    private final DamageSourcePredicate f_5582438;

    private C_9605183(DamageSourcePredicate damageSourcePredicate) {
        this.f_5582438 = damageSourcePredicate;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.POSITION, LootContextParameters.DAMAGE_SOURCE);
    }

    public boolean test(LootContext lootContext) {
        DamageSource damageSource = lootContext.m_9437712(LootContextParameters.DAMAGE_SOURCE);
        BlockPos blockPos = lootContext.m_9437712(LootContextParameters.POSITION);
        return blockPos != null && damageSource != null && this.f_5582438.m_2225683(lootContext.getWorld(), new Vec3d(blockPos), damageSource);
    }

    public static LootEntityProperty.C_4630898 m_3367276(DamageSourcePredicate.Instance instance) {
        return () -> new C_9605183(instance.build());
    }

    public static class C_3330294 extends LootEntityProperty.C_8711434<C_9605183> {
        protected C_3330294() {
            super(new Identifier("damage_source_properties"), C_9605183.class);
        }

        public void m_7088413(JsonObject jsonObject, C_9605183 c_9605183, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", c_9605183.f_5582438.toJson());
        }

        public C_9605183 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            DamageSourcePredicate damageSourcePredicate = DamageSourcePredicate.fromJson(jsonObject.get("predicate"));
            return new C_9605183(damageSourcePredicate);
        }
    }
}

