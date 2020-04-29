package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class UsedEnderEyeTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("used_ender_eye");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, EntityPredicate.Composite composite, DeserializationContext deserializationContext) {
        MinMaxBounds.Floats floats = MinMaxBounds.Floats.fromJson(jsonObject.get("distance"));
        return new TriggerInstance(composite, floats);
    }

    public void trigger(ServerPlayer serverPlayer, BlockPos blockPos) {
        double d = serverPlayer.getX() - (double)blockPos.getX();
        double e = serverPlayer.getZ() - (double)blockPos.getZ();
        double f = d * d + e * e;
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(f);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Floats level;

        public TriggerInstance(EntityPredicate.Composite composite, MinMaxBounds.Floats floats) {
            super(UsedEnderEyeTrigger.ID, composite);
            this.level = floats;
        }

        public boolean matches(double d) {
            return this.level.matchesSqr(d);
        }
    }
}

