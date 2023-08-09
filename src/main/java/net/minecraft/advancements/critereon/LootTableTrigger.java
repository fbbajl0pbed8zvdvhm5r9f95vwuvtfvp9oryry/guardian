package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

public class LootTableTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("player_generates_container_loot");

    public ResourceLocation getId() {
        return ID;
    }

    protected TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "loot_table"));
        return new TriggerInstance(optional, resourceLocation);
    }

    public void trigger(ServerPlayer serverPlayer, ResourceLocation resourceLocation) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(resourceLocation);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation lootTable;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, ResourceLocation resourceLocation) {
            super(LootTableTrigger.ID, optional);
            this.lootTable = resourceLocation;
        }

        public static TriggerInstance lootTableUsed(ResourceLocation resourceLocation) {
            return new TriggerInstance(Optional.empty(), resourceLocation);
        }

        public boolean matches(ResourceLocation resourceLocation) {
            return this.lootTable.equals(resourceLocation);
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.addProperty("loot_table", this.lootTable.toString());
            return jsonObject;
        }
    }
}

