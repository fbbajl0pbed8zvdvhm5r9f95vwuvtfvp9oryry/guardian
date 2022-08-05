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

    public KilledTrigger(ResourceLocation id) {
        this.id = id;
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
        this.trigger(player, instance -> instance.matches(player, lootContext, source));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite entityPredicate;
        private final DamageSourcePredicate killingBlow;

        public TriggerInstance(
            ResourceLocation criterion, EntityPredicate.Composite player, EntityPredicate.Composite entityPredicate, DamageSourcePredicate killingBlow
        ) {
            super(criterion, player);
            this.entityPredicate = entityPredicate;
            this.killingBlow = killingBlow;
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate entityPredicate) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicate),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate.Builder entityPredicateBuilder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicateBuilder.build()),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity() {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate entityPredicate, DamageSourcePredicate killingBlow) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityPredicate), killingBlow
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate.Builder entityPredicateBuilder, DamageSourcePredicate killingBlow) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicateBuilder.build()),
                killingBlow
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(EntityPredicate entityPredicate, DamageSourcePredicate.Builder killingBlowBuilder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicate),
                killingBlowBuilder.build()
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntity(
            EntityPredicate.Builder entityPredicateBuilder, DamageSourcePredicate.Builder killingBlowBuilder
        ) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.PLAYER_KILLED_ENTITY.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicateBuilder.build()),
                killingBlowBuilder.build()
            );
        }

        public static KilledTrigger.TriggerInstance playerKilledEntityNearSculkCatalyst() {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, DamageSourcePredicate.ANY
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

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate.Builder entityPredicateBuilder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicateBuilder.build()),
                DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer() {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, DamageSourcePredicate.ANY
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate entityPredicate, DamageSourcePredicate killingBlow) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityPredicate), killingBlow
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate.Builder entityPredicateBuilder, DamageSourcePredicate killingBlow) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicateBuilder.build()),
                killingBlow
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(EntityPredicate entityPredicate, DamageSourcePredicate.Builder killingBlowBuilder) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicate),
                killingBlowBuilder.build()
            );
        }

        public static KilledTrigger.TriggerInstance entityKilledPlayer(
            EntityPredicate.Builder entityPredicateBuilder, DamageSourcePredicate.Builder killingBlowBuilder
        ) {
            return new KilledTrigger.TriggerInstance(
                CriteriaTriggers.ENTITY_KILLED_PLAYER.id,
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(entityPredicateBuilder.build()),
                killingBlowBuilder.build()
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

