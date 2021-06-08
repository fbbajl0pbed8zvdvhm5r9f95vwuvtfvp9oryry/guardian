package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class UsedEnderEyeTrigger extends SimpleCriterionTrigger<UsedEnderEyeTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("used_ender_eye");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public UsedEnderEyeTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        MinMaxBounds.Doubles doubles = MinMaxBounds.Doubles.fromJson(json.get("distance"));
        return new UsedEnderEyeTrigger.TriggerInstance(entityPredicate, doubles);
    }

    public void trigger(ServerPlayer player, BlockPos pos) {
        double d = player.getX() - pos.getX();
        double e = player.getZ() - pos.getZ();
        double f = d * d + e * e;
        this.trigger(player, triggerInstance -> triggerInstance.matches(f));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Doubles level;

        public TriggerInstance(EntityPredicate.Composite composite, MinMaxBounds.Doubles doubles) {
            super(UsedEnderEyeTrigger.ID, composite);
            this.level = doubles;
        }

        public boolean matches(double distanceSq) {
            return this.level.matchesSqr(distanceSq);
        }
    }
}

