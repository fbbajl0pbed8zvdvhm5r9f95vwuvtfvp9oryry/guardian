package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class TradeTrigger extends SimpleCriterionTrigger<TradeTrigger.TriggerInstance> {
    public TradeTrigger.TriggerInstance createInstance(JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext) {
        Optional<ContextAwarePredicate> optional = EntityPredicate.fromJson(json, "villager", deserializationContext);
        Optional<ItemPredicate> optional2 = ItemPredicate.fromJson(json.get("item"));
        return new TradeTrigger.TriggerInstance(player, optional, optional2);
    }

    public void trigger(ServerPlayer player, AbstractVillager villager, ItemStack stack) {
        LootContext lootContext = EntityPredicate.createContext(player, villager);
        this.trigger(player, instance -> instance.matches(lootContext, stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> villager;
        private final Optional<ItemPredicate> item;

        public TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> villager, Optional<ItemPredicate> item) {
            super(player);
            this.villager = villager;
            this.item = item;
        }

        public static Criterion<TradeTrigger.TriggerInstance> tradedWithVillager() {
            return CriteriaTriggers.TRADE.createCriterion(new TradeTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty()));
        }

        public static Criterion<TradeTrigger.TriggerInstance> tradedWithVillager(EntityPredicate.Builder villager) {
            return CriteriaTriggers.TRADE
                .createCriterion(new TradeTrigger.TriggerInstance(Optional.of(EntityPredicate.wrap(villager)), Optional.empty(), Optional.empty()));
        }

        public boolean matches(LootContext context, ItemStack stack) {
            return this.villager.isPresent() && !this.villager.get().matches(context) ? false : !this.item.isPresent() || this.item.get().matches(stack);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.item.ifPresent(itemPredicate -> jsonObject.add("item", itemPredicate.serializeToJson()));
            this.villager.ifPresent(contextAwarePredicate -> jsonObject.add("villager", contextAwarePredicate.toJson()));
            return jsonObject;
        }
    }
}

