package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class TradeTrigger extends SimpleCriterionTrigger<TradeTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("villager_trade");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public TradeTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser) {
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "villager", conditionsParser);
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        return new TradeTrigger.TriggerInstance(entityPredicate, composite, itemPredicate);
    }

    public void trigger(ServerPlayer player, AbstractVillager villager, ItemStack stack) {
        LootContext lootContext = EntityPredicate.createContext(player, villager);
        this.trigger(player, instance -> instance.matches(lootContext, stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite villager;
        private final ItemPredicate item;

        public TriggerInstance(EntityPredicate.Composite player, EntityPredicate.Composite villager, ItemPredicate item) {
            super(TradeTrigger.ID, player);
            this.villager = villager;
            this.item = item;
        }

        public static TradeTrigger.TriggerInstance tradedWithVillager() {
            return new TradeTrigger.TriggerInstance(EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, ItemPredicate.ANY);
        }

        public static TradeTrigger.TriggerInstance tradedWithVillager(EntityPredicate.Builder villager) {
            return new TradeTrigger.TriggerInstance(EntityPredicate.Composite.wrap(villager.build()), EntityPredicate.Composite.ANY, ItemPredicate.ANY);
        }

        public boolean matches(LootContext context, ItemStack stack) {
            return !this.villager.matches(context) ? false : this.item.matches(stack);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("item", this.item.serializeToJson());
            jsonObject.add("villager", this.villager.toJson(conditions));
            return jsonObject;
        }
    }
}

