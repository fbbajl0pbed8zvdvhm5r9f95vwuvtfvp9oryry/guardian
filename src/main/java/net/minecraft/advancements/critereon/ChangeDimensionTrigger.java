package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;

public class ChangeDimensionTrigger extends SimpleCriterionTrigger<ChangeDimensionTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("changed_dimension");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public ChangeDimensionTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ResourceKey<Level> resourceKey = json.has("from")
            ? ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation(GsonHelper.getAsString(json, "from")))
            : null;
        ResourceKey<Level> resourceKey2 = json.has("to")
            ? ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation(GsonHelper.getAsString(json, "to")))
            : null;
        return new ChangeDimensionTrigger.TriggerInstance(entityPredicate, resourceKey, resourceKey2);
    }

    public void trigger(ServerPlayer player, ResourceKey<Level> fromLevel, ResourceKey<Level> toLevel) {
        this.trigger(player, instance -> instance.matches(fromLevel, toLevel));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final ResourceKey<Level> from;
        @Nullable
        private final ResourceKey<Level> to;

        public TriggerInstance(EntityPredicate.Composite player, @Nullable ResourceKey<Level> from, @Nullable ResourceKey<Level> to) {
            super(ChangeDimensionTrigger.ID, player);
            this.from = from;
            this.to = to;
        }

        public static ChangeDimensionTrigger.TriggerInstance changedDimension() {
            return new ChangeDimensionTrigger.TriggerInstance(EntityPredicate.Composite.ANY, null, null);
        }

        public static ChangeDimensionTrigger.TriggerInstance changedDimension(ResourceKey<Level> from, ResourceKey<Level> to) {
            return new ChangeDimensionTrigger.TriggerInstance(EntityPredicate.Composite.ANY, from, to);
        }

        public static ChangeDimensionTrigger.TriggerInstance changedDimensionTo(ResourceKey<Level> to) {
            return new ChangeDimensionTrigger.TriggerInstance(EntityPredicate.Composite.ANY, null, to);
        }

        public static ChangeDimensionTrigger.TriggerInstance changedDimensionFrom(ResourceKey<Level> from) {
            return new ChangeDimensionTrigger.TriggerInstance(EntityPredicate.Composite.ANY, from, null);
        }

        public boolean matches(ResourceKey<Level> fromLevel, ResourceKey<Level> toLevel) {
            return this.from != null && this.from != fromLevel ? false : this.to == null || this.to == toLevel;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            if (this.from != null) {
                jsonObject.addProperty("from", this.from.location().toString());
            }

            if (this.to != null) {
                jsonObject.addProperty("to", this.to.location().toString());
            }

            return jsonObject;
        }
    }
}

