package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

public class LootTableTrigger extends SimpleCriterionTrigger<LootTableTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("player_generates_container_loot");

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

    public void trigger(ServerPlayer player, ResourceLocation lootTable) {
        this.trigger(player, instance -> instance.matches(lootTable));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation lootTable;

        public TriggerInstance(EntityPredicate.Composite player, ResourceLocation lootTable) {
            super(LootTableTrigger.ID, player);
            this.lootTable = lootTable;
        }

        public static LootTableTrigger.TriggerInstance lootTableUsed(ResourceLocation lootTable) {
            return new LootTableTrigger.TriggerInstance(EntityPredicate.Composite.ANY, lootTable);
        }

        public boolean matches(ResourceLocation lootTable) {
            return this.lootTable.equals(lootTable);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.addProperty("loot_table", this.lootTable.toString());
            return jsonObject;
        }
    }
}

