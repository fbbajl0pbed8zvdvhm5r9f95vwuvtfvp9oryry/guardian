package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class ConstructBeaconTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("construct_beacon");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("level"));
        return new TriggerInstance(optional, ints);
    }

    public void trigger(ServerPlayer serverPlayer, int i) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(i);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Ints level;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, MinMaxBounds.Ints ints) {
            super(ConstructBeaconTrigger.ID, optional);
            this.level = ints;
        }

        public static TriggerInstance constructedBeacon() {
            return new TriggerInstance(Optional.empty(), MinMaxBounds.Ints.ANY);
        }

        public static TriggerInstance constructedBeacon(MinMaxBounds.Ints ints) {
            return new TriggerInstance(Optional.empty(), ints);
        }

        public boolean matches(int i) {
            return this.level.matches(i);
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.add("level", this.level.serializeToJson());
            return jsonObject;
        }
    }
}

