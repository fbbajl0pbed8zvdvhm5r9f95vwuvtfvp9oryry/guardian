package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        Optional<ContextAwarePredicate> optional2 = EntityPredicate.fromJson(jsonObject, "lightning", deserializationContext);
        Optional<ContextAwarePredicate> optional3 = EntityPredicate.fromJson(jsonObject, "bystander", deserializationContext);
        return new TriggerInstance(optional, optional2, optional3);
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
        private final Optional<ContextAwarePredicate> lightning;
        private final Optional<ContextAwarePredicate> bystander;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, Optional<ContextAwarePredicate> optional2, Optional<ContextAwarePredicate> optional3) {
            super(LightningStrikeTrigger.ID, optional);
            this.lightning = optional2;
            this.bystander = optional3;
        }

        public static TriggerInstance lighthingStrike(Optional<EntityPredicate> optional, Optional<EntityPredicate> optional2) {
            return new TriggerInstance(Optional.empty(), EntityPredicate.wrap(optional), EntityPredicate.wrap(optional2));
        }

        public boolean matches(LootContext lootContext, List<LootContext> list) {
            if (this.lightning.isPresent() && !((ContextAwarePredicate)this.lightning.get()).matches(lootContext)) {
                return false;
            } else {
                if (this.bystander.isPresent()) {
                    Stream var10000 = list.stream();
                    ContextAwarePredicate var10001 = (ContextAwarePredicate)this.bystander.get();
                    Objects.requireNonNull(var10001);
                    if (var10000.noneMatch(var10001::matches)) {
                        return false;
                    }
                }

                return true;
            }
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.lightning.ifPresent((contextAwarePredicate) -> {
                jsonObject.add("lightning", contextAwarePredicate.toJson());
            });
            this.bystander.ifPresent((contextAwarePredicate) -> {
                jsonObject.add("bystander", contextAwarePredicate.toJson());
            });
            return jsonObject;
        }
    }
}

