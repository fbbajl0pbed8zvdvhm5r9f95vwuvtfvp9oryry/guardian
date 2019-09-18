package net.minecraft.advancements.critereon;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class ChanneledLightningTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("channeled_lightning");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate[] entityPredicates = EntityPredicate.fromJsonArray(jsonObject.get("victims"));
        return new TriggerInstance(entityPredicates);
    }

    public void trigger(ServerPlayer serverPlayer, Collection<? extends Entity> collection) {
        this.trigger(serverPlayer.getAdvancements(), (triggerInstance) -> {
            return triggerInstance.matches(serverPlayer, collection);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] victims;

        public TriggerInstance(EntityPredicate[] entityPredicates) {
            super(ChanneledLightningTrigger.ID);
            this.victims = entityPredicates;
        }

        public static TriggerInstance channeledLightning(EntityPredicate... entityPredicates) {
            return new TriggerInstance(entityPredicates);
        }

        public boolean matches(ServerPlayer serverPlayer, Collection<? extends Entity> collection) {
            EntityPredicate[] var3 = this.victims;
            int var4 = var3.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                EntityPredicate entityPredicate = var3[var5];
                boolean bl = false;
                Iterator var8 = collection.iterator();

                while(var8.hasNext()) {
                    Entity entity = (Entity)var8.next();
                    if (entityPredicate.matches(serverPlayer, entity)) {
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

        public JsonElement serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("victims", EntityPredicate.serializeArrayToJson(this.victims));
            return jsonObject;
        }
    }
}

