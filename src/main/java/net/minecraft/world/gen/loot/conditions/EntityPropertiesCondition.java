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
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.POSITION, this.target.m_5118136());
    }

    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.m_9437712(this.target.m_5118136());
        BlockPos blockPos = lootContext.m_9437712(LootContextParameters.POSITION);
        return blockPos != null && this.predicates.m_6864107(lootContext.getWorld(), new Vec3d(blockPos), entity);
    }

    public static LootEntityProperty.C_4630898 m_4219400(LootContext.EntityTarget entityTarget) {
        return m_0258642(entityTarget, EntityPredicate.Builder.create());
    }

    public static LootEntityProperty.C_4630898 m_0258642(LootContext.EntityTarget entityTarget, EntityPredicate.Builder builder) {
        return () -> new EntityPropertiesCondition(builder.build(), entityTarget);
    }

    public static class Serializer extends LootEntityProperty.C_8711434<EntityPropertiesCondition> {
        protected Serializer() {
            super(new Identifier("entity_properties"), EntityPropertiesCondition.class);
        }

        public void m_7088413(JsonObject jsonObject, EntityPropertiesCondition entityPropertiesCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", entityPropertiesCondition.predicates.toJson());
            jsonObject.add("entity", jsonSerializationContext.serialize(entityPropertiesCondition.target));
        }

        public EntityPropertiesCondition m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("predicate"));
            return new EntityPropertiesCondition(
                entityPredicate, JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class)
            );
        }
    }
}

