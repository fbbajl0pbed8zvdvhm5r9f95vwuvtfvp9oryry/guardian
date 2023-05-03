package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class ChanneledLightningTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("channeled_lightning");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate contextAwarePredicate, DeserializationContext deserializationContext) {
        ContextAwarePredicate[] contextAwarePredicates = EntityPredicate.fromJsonArray(jsonObject, "victims", deserializationContext);
        return new TriggerInstance(contextAwarePredicate, contextAwarePredicates);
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
        private final ContextAwarePredicate[] victims;

        public TriggerInstance(ContextAwarePredicate contextAwarePredicate, ContextAwarePredicate[] contextAwarePredicates) {
            super(ChanneledLightningTrigger.ID, contextAwarePredicate);
            this.victims = contextAwarePredicates;
        }

        public static TriggerInstance channeledLightning(EntityPredicate... entityPredicates) {
            return new TriggerInstance(ContextAwarePredicate.ANY, (ContextAwarePredicate[])Stream.of(entityPredicates).map(EntityPredicate::wrap).toArray((i) -> {
                return new ContextAwarePredicate[i];
            }));
        }

        public boolean matches(Collection<? extends LootContext> collection) {
            ContextAwarePredicate[] var2 = this.victims;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                ContextAwarePredicate contextAwarePredicate = var2[var4];
                boolean bl = false;
                Iterator var7 = collection.iterator();

                while(var7.hasNext()) {
                    LootContext lootContext = (LootContext)var7.next();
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

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            JsonObject jsonObject = super.serializeToJson(serializationContext);
            jsonObject.add("victims", ContextAwarePredicate.toJson(this.victims, serializationContext));
            return jsonObject;
        }
    }
}

