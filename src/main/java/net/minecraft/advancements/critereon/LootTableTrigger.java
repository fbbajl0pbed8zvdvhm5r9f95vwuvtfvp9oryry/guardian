package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

public class LootTableTrigger extends SimpleCriterionTrigger<LootTableTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("player_generates_container_loot");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    protected LootTableTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "loot_table"));
        return new LootTableTrigger.TriggerInstance(entityPredicate, resourceLocation);
    }

    public void trigger(ServerPlayer player, ResourceLocation generatedLoot) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(generatedLoot));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation lootTable;

        public TriggerInstance(EntityPredicate.Composite composite, ResourceLocation resourceLocation) {
            super(LootTableTrigger.ID, composite);
            this.lootTable = resourceLocation;
        }

        public static LootTableTrigger.TriggerInstance lootTableUsed(ResourceLocation generatedLoot) {
            return new LootTableTrigger.TriggerInstance(EntityPredicate.Composite.ANY, generatedLoot);
        }

        public boolean matches(ResourceLocation generatedLoot) {
            return this.lootTable.equals(generatedLoot);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.addProperty("loot_table", this.lootTable.toString());
            return jsonObject;
        }
    }
}

