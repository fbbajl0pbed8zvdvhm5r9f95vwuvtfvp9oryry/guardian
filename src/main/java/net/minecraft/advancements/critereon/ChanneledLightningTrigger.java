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
    private static final ResourceLocation ID = new ResourceLocation("channeled_lightning");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, EntityPredicate.Composite composite, DeserializationContext deserializationContext) {
        EntityPredicate.Composite[] composites = EntityPredicate.Composite.fromJsonArray(jsonObject, "victims", deserializationContext);
        return new TriggerInstance(composite, composites);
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
        private final EntityPredicate.Composite[] victims;

        public TriggerInstance(EntityPredicate.Composite composite, EntityPredicate.Composite[] composites) {
            super(ChanneledLightningTrigger.ID, composite);
            this.victims = composites;
        }

        public static TriggerInstance channeledLightning(EntityPredicate... entityPredicates) {
            return new TriggerInstance(EntityPredicate.Composite.ANY, (EntityPredicate.Composite[])Stream.of(entityPredicates).map(EntityPredicate.Composite::wrap).toArray((i) -> {
                return new EntityPredicate.Composite[i];
            }));
        }

        public boolean matches(Collection<? extends LootContext> collection) {
            EntityPredicate.Composite[] var2 = this.victims;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                EntityPredicate.Composite composite = var2[var4];
                boolean bl = false;
                Iterator var7 = collection.iterator();

                while(var7.hasNext()) {
                    LootContext lootContext = (LootContext)var7.next();
                    if (composite.matches(lootContext)) {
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
            jsonObject.add("victims", EntityPredicate.Composite.toJson(this.victims, serializationContext));
            return jsonObject;
        }
    }
}

