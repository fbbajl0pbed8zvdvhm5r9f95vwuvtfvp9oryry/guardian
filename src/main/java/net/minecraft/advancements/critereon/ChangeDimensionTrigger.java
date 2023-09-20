package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;

public class ChangeDimensionTrigger extends SimpleCriterionTrigger<ChangeDimensionTrigger.TriggerInstance> {
    public ChangeDimensionTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        ResourceKey<Level> resourceKey = json.has("from")
            ? ResourceKey.create(Registries.DIMENSION, new ResourceLocation(GsonHelper.getAsString(json, "from")))
            : null;
        ResourceKey<Level> resourceKey2 = json.has("to")
            ? ResourceKey.create(Registries.DIMENSION, new ResourceLocation(GsonHelper.getAsString(json, "to")))
            : null;
        return new ChangeDimensionTrigger.TriggerInstance(player, resourceKey, resourceKey2);
    }

    public void trigger(ServerPlayer player, ResourceKey<Level> fromLevel, ResourceKey<Level> toLevel) {
        this.trigger(player, instance -> instance.matches(fromLevel, toLevel));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final ResourceKey<Level> from;
        @Nullable
        private final ResourceKey<Level> to;

        public TriggerInstance(Optional<ContextAwarePredicate> player, @Nullable ResourceKey<Level> from, @Nullable ResourceKey<Level> to) {
            super(player);
            this.from = from;
            this.to = to;
        }

        public static Criterion<ChangeDimensionTrigger.TriggerInstance> changedDimension() {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new ChangeDimensionTrigger.TriggerInstance(Optional.empty(), null, null));
        }

        public static Criterion<ChangeDimensionTrigger.TriggerInstance> changedDimension(ResourceKey<Level> from, ResourceKey<Level> to) {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new ChangeDimensionTrigger.TriggerInstance(Optional.empty(), from, to));
        }

        public static Criterion<ChangeDimensionTrigger.TriggerInstance> changedDimensionTo(ResourceKey<Level> to) {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new ChangeDimensionTrigger.TriggerInstance(Optional.empty(), null, to));
        }

        public static Criterion<ChangeDimensionTrigger.TriggerInstance> changedDimensionFrom(ResourceKey<Level> from) {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new ChangeDimensionTrigger.TriggerInstance(Optional.empty(), from, null));
        }

        public boolean matches(ResourceKey<Level> fromLevel, ResourceKey<Level> toLevel) {
            return this.from != null && this.from != fromLevel ? false : this.to == null || this.to == toLevel;
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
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

