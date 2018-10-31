package net.minecraft.world.gen.loot.conditions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EntityPropertiesCondition implements LootEntityProperty {
    private final EntityPredicate predicates;
    private final LootContext.EntityTarget target;

    private EntityPropertiesCondition(EntityPredicate entityPredicate, LootContext.EntityTarget entityTarget) {
        this.predicates = entityPredicate;
        this.target = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.POSITION, this.target.m_08857173());
    }

    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.m_16290666(this.target.m_08857173());
        BlockPos blockPos = lootContext.m_16290666(LootContextParameters.POSITION);
        return blockPos != null && this.predicates.m_68359231(lootContext.getWorld(), new Vec3d(blockPos), entity);
    }

    public static LootEntityProperty.C_99902508 m_18502299(LootContext.EntityTarget entityTarget) {
        return m_14054718(entityTarget, EntityPredicate.Builder.create());
    }

    public static LootEntityProperty.C_99902508 m_14054718(LootContext.EntityTarget entityTarget, EntityPredicate.Builder builder) {
        return () -> new EntityPropertiesCondition(builder.build(), entityTarget);
    }

    public static class Serializer extends LootEntityProperty.C_76358819<EntityPropertiesCondition> {
        protected Serializer() {
            super(new Identifier("entity_properties"), EntityPropertiesCondition.class);
        }

        public void m_92065627(JsonObject jsonObject, EntityPropertiesCondition entityPropertiesCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", entityPropertiesCondition.predicates.toJson());
            jsonObject.add("entity", jsonSerializationContext.serialize(entityPropertiesCondition.target));
        }

        public EntityPropertiesCondition m_25767153(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("predicate"));
            return new EntityPropertiesCondition(
                entityPredicate, JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class)
            );
        }
    }
}

