package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

public class LootTableTrigger extends SimpleCriterionTrigger<LootTableTrigger.TriggerInstance> {
    protected LootTableTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "loot_table"));
        return new LootTableTrigger.TriggerInstance(player, resourceLocation);
    }

    public void trigger(ServerPlayer player, ResourceLocation lootTable) {
        this.trigger(player, instance -> instance.matches(lootTable));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation lootTable;

        public TriggerInstance(Optional<ContextAwarePredicate> player, ResourceLocation lootTable) {
            super(player);
            this.lootTable = lootTable;
        }

        public static Criterion<LootTableTrigger.TriggerInstance> lootTableUsed(ResourceLocation lootTable) {
            return CriteriaTriggers.GENERATE_LOOT.createCriterion(new LootTableTrigger.TriggerInstance(Optional.empty(), lootTable));
        }

        public boolean matches(ResourceLocation lootTable) {
            return this.lootTable.equals(lootTable);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.addProperty("loot_table", this.lootTable.toString());
            return jsonObject;
        }
    }
}

