package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class KilledTrigger extends SimpleCriterionTrigger<KilledTrigger.TriggerInstance> {
    final ResourceLocation id;

    public KilledTrigger(ResourceLocation resourceLocation) {
        this.id = resourceLocation;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public KilledTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser) {
        return new KilledTrigger.TriggerInstance(
            this.id,
            entityPredicate,
            EntityPredicate.Composite.fromJson(json, "entity", conditionsParser),
            DamageSourcePredicate.fromJson(json.get("killing_blow"))
        );
    }

    public void trigger(ServerPlayer player, Entity entity, DamageSource source) {
        LootContext lootContext = EntityPredicate.createContext(player, entity);
        this.trigger(player, triggerInstance -> triggerInstance.matches(player, lootContext, source));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite entityPredicate;
        private final DamageSourcePredicate killingBlow;

        public TriggerInstance(
            ResourceLocation resourceLocation,
            EntityPredicate.Composite composite,
            EntityPredicate.Composite composite2,
            DamageSourcePredicate damageSourcePredicate
        ) {
            super(resourceLocation, composite);
            this.entityPredicate = composite2;
            this.killingBlow = damageSourcePredicate;
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate entityPredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicate),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate.Builder builder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(builder.build()),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity() {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate entityPredicate, DamageSourcePredicate damageSourcePredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityPredicate), damageSourcePredicate
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate.Builder builder, DamageSourcePredicate damageSourcePredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(builder.build()), damageSourcePredicate
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate entityPredicate, DamageSourcePredicate.Builder builder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityPredicate), builder.build()
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate.Builder entityBuilder, DamageSourcePredicate.Builder sourceBuilder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityBuilder.build()),
                sourceBuilder.build()
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate entityPredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicate),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate.Builder builder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(builder.build()),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer() {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate entityPredicate, DamageSourcePredicate damageSourcePredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityPredicate), damageSourcePredicate
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate.Builder builder, DamageSourcePredicate damageSourcePredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(builder.build()), damageSourcePredicate
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate entityPredicate, DamageSourcePredicate.Builder builder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityPredicate), builder.build()
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate.Builder builder, DamageSourcePredicate.Builder builder2) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(builder.build()), builder2.build()
            );
        }

        public boolean matches(ServerPlayer player, LootContext context, DamageSource source) {
            return !this.killingBlow.matches(player, source) ? false : this.entityPredicate.matches(context);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("entity", this.entityPredicate.toJson(conditions));
            jsonObject.add("killing_blow", this.killingBlow.serializeToJson());
            return jsonObject;
        }
    }
}

