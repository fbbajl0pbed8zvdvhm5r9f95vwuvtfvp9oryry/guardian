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
    private static final ResourceLocation ID = new ResourceLocation("channeled_lightning");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public ChanneledLightningTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        EntityPredicate.Composite[] composites = EntityPredicate.Composite.fromJsonArray(json, "victims", conditionsParser);
        return new ChanneledLightningTrigger.TriggerInstance(entityPredicate, composites);
    }

    public void trigger(ServerPlayer player, Collection<? extends Entity> entityTriggered) {
        List<LootContext> list = entityTriggered.stream().map(entity -> EntityPredicate.createContext(player, entity)).collect(Collectors.toList());
        this.trigger(player, triggerInstance -> triggerInstance.matches(list));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite[] victims;

        public TriggerInstance(EntityPredicate.Composite composite, EntityPredicate.Composite[] composites) {
            super(ChanneledLightningTrigger.ID, composite);
            this.victims = composites;
        }

        public static ChanneledLightningTrigger.TriggerInstance channeledLightning(EntityPredicate... victims) {
            return new ChanneledLightningTrigger.TriggerInstance(
                EntityPredicate.Composite.ANY, Stream.of(victims).map(EntityPredicate.Composite::wrap).toArray(EntityPredicate.Composite[]::new)
            );
        }

        public boolean matches(Collection<? extends LootContext> victims) {
            for (EntityPredicate.Composite composite : this.victims) {
                boolean bl = false;

                for (LootContext lootContext : victims) {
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

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("victims", EntityPredicate.Composite.toJson(this.victims, conditions));
            return jsonObject;
        }
    }
}

