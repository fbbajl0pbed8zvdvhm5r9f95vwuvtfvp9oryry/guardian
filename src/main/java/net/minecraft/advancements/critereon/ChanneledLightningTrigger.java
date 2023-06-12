package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class ChanneledLightningTrigger extends SimpleCriterionTrigger<ChanneledLightningTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("channeled_lightning");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public ChanneledLightningTrigger.TriggerInstance createInstance(
        JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext
    ) {
        ContextAwarePredicate[] contextAwarePredicates = EntityPredicate.fromJsonArray(json, "victims", deserializationContext);
        return new ChanneledLightningTrigger.TriggerInstance(predicate, contextAwarePredicates);
    }

    public void trigger(ServerPlayer player, Collection<? extends Entity> entityTriggered) {
        List<LootContext> list = entityTriggered.stream().map(entity -> EntityPredicate.createContext(player, entity)).collect(Collectors.toList());
        this.trigger(player, instance -> instance.matches(list));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate[] victims;

        public TriggerInstance(ContextAwarePredicate player, ContextAwarePredicate[] victims) {
            super(ChanneledLightningTrigger.ID, player);
            this.victims = victims;
        }

        public static ChanneledLightningTrigger.TriggerInstance channeledLightning(EntityPredicate... victims) {
            return new ChanneledLightningTrigger.TriggerInstance(
                ContextAwarePredicate.ANY, Stream.of(victims).map(EntityPredicate::wrap).toArray(ContextAwarePredicate[]::new)
            );
        }

        public boolean matches(Collection<? extends LootContext> victims) {
            for (ContextAwarePredicate contextAwarePredicate : this.victims) {
                boolean bl = false;

                for (LootContext lootContext : victims) {
                    if (contextAwarePredicate.matches(lootContext)) {
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    return false;
                }
            }

            return true;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("victims", ContextAwarePredicate.toJson(this.victims, conditions));
            return jsonObject;
        }
    }
}

