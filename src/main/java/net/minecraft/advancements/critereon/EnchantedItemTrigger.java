package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class EnchantedItemTrigger extends SimpleCriterionTrigger<EnchantedItemTrigger.TriggerInstance> {
    public EnchantedItemTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Optional<ItemPredicate> optional = ItemPredicate.fromJson(json.get("item"));
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("levels"));
        return new EnchantedItemTrigger.TriggerInstance(player, optional, ints);
    }

    public void trigger(ServerPlayer player, ItemStack item, int levelsSpent) {
        this.trigger(player, instance -> instance.matches(item, levelsSpent));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ItemPredicate> item;
        private final MinMaxBounds.Ints levels;

        public TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> item, MinMaxBounds.Ints levels) {
            super(player);
            this.item = item;
            this.levels = levels;
        }

        public static Criterion<EnchantedItemTrigger.TriggerInstance> enchantedItem() {
            return CriteriaTriggers.ENCHANTED_ITEM
                .createCriterion(new EnchantedItemTrigger.TriggerInstance(Optional.empty(), Optional.empty(), MinMaxBounds.Ints.ANY));
        }

        public boolean matches(ItemStack item, int levels) {
            return this.item.isPresent() && !this.item.get().matches(item) ? false : this.levels.matches(levels);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.item.ifPresent(itemPredicate -> jsonObject.add("item", itemPredicate.serializeToJson()));
            jsonObject.add("levels", this.levels.serializeToJson());
            return jsonObject;
        }
    }
}

