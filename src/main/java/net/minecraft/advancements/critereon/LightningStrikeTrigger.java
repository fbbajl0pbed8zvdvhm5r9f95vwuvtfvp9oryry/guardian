package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.storage.loot.LootContext;

public class LightningStrikeTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("lightning_strike");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate contextAwarePredicate, DeserializationContext deserializationContext) {
        ContextAwarePredicate contextAwarePredicate2 = EntityPredicate.fromJson(jsonObject, "lightning", deserializationContext);
        ContextAwarePredicate contextAwarePredicate3 = EntityPredicate.fromJson(jsonObject, "bystander", deserializationContext);
        return new TriggerInstance(contextAwarePredicate, contextAwarePredicate2, contextAwarePredicate3);
    }

    public void trigger(ServerPlayer serverPlayer, LightningBolt lightningBolt, List<Entity> list) {
        List<LootContext> list2 = (List)list.stream().map((entity) -> {
            return EntityPredicate.createContext(serverPlayer, entity);
        }).collect(Collectors.toList());
        LootContext lootContext = EntityPredicate.createContext(serverPlayer, lightningBolt);
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(lootContext, list2);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate lightning;
        private final ContextAwarePredicate bystander;

        public TriggerInstance(ContextAwarePredicate contextAwarePredicate, ContextAwarePredicate contextAwarePredicate2, ContextAwarePredicate contextAwarePredicate3) {
            super(LightningStrikeTrigger.ID, contextAwarePredicate);
            this.lightning = contextAwarePredicate2;
            this.bystander = contextAwarePredicate3;
        }

        public static TriggerInstance lighthingStrike(EntityPredicate entityPredicate, EntityPredicate entityPredicate2) {
            return new TriggerInstance(ContextAwarePredicate.ANY, EntityPredicate.wrap(entityPredicate), EntityPredicate.wrap(entityPredicate2));
        }

        public boolean matches(LootContext lootContext, List<LootContext> list) {
            if (!this.lightning.matches(lootContext)) {
                return false;
            } else {
                if (this.bystander != ContextAwarePredicate.ANY) {
                    Stream var10000 = list.stream();
                    ContextAwarePredicate var10001 = this.bystander;
                    Objects.requireNonNull(var10001);
                    if (var10000.noneMatch(var10001::matches)) {
                        return false;
                    }
                }

                return true;
            }
        }

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            JsonObject jsonObject = super.serializeToJson(serializationContext);
            jsonObject.add("lightning", this.lightning.toJson(serializationContext));
            jsonObject.add("bystander", this.bystander.toJson(serializationContext));
            return jsonObject;
        }
    }
}

