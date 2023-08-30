package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class ChanneledLightningTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        List<ContextAwarePredicate> list = EntityPredicate.fromJsonArray(jsonObject, "victims", deserializationContext);
        return new TriggerInstance(optional, list);
    }

    public void trigger(ServerPlayer serverPlayer, Collection<? extends Entity> collection) {
        List<LootContext> list = (List)collection.stream().map((entity) -> {
            return EntityPredicate.createContext(serverPlayer, entity);
        }).collect(Collectors.toList());
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(list);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final List<ContextAwarePredicate> victims;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, List<ContextAwarePredicate> list) {
            super(optional);
            this.victims = list;
        }

        public static Criterion<TriggerInstance> channeledLightning(EntityPredicate.Builder... builders) {
            return CriteriaTriggers.CHANNELED_LIGHTNING.createCriterion(new TriggerInstance(Optional.empty(), EntityPredicate.wrap(builders)));
        }

        public boolean matches(Collection<? extends LootContext> collection) {
            Iterator var2 = this.victims.iterator();

            boolean bl;
            do {
                if (!var2.hasNext()) {
                    return true;
                }

                ContextAwarePredicate contextAwarePredicate = (ContextAwarePredicate)var2.next();
                bl = false;
                Iterator var5 = collection.iterator();

                while(var5.hasNext()) {
                    LootContext lootContext = (LootContext)var5.next();
                    if (contextAwarePredicate.matches(lootContext)) {
                        bl = true;
                        break;
                    }
                }
            } while(bl);

            return false;
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.add("victims", ContextAwarePredicate.toJson(this.victims));
            return jsonObject;
        }
    }
}

