package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class SummonedEntityTrigger extends SimpleCriterionTrigger<SummonedEntityTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("summoned_entity");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public SummonedEntityTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "entity", conditionsParser);
        return new SummonedEntityTrigger.TriggerInstance(entityPredicate, composite);
    }

    public void trigger(ServerPlayer player, Entity entity) {
        LootContext lootContext = EntityPredicate.createContext(player, entity);
        this.trigger(player, triggerInstance -> triggerInstance.matches(lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite entity;

        public TriggerInstance(EntityPredicate.Composite composite, EntityPredicate.Composite composite2) {
            super(SummonedEntityTrigger.ID, composite);
            this.entity = composite2;
        }

        public static SummonedEntityTrigger.TriggerInstance summonedEntity(EntityPredicate.Builder entityBuilder) {
            return new SummonedEntityTrigger.TriggerInstance(EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(entityBuilder.build()));
        }

        public boolean matches(LootContext lootContext) {
            return this.entity.matches(lootContext);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("entity", this.entity.toJson(conditions));
            return jsonObject;
        }
    }
}

