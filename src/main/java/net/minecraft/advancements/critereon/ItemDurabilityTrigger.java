package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ItemDurabilityTrigger extends SimpleCriterionTrigger<ItemDurabilityTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("item_durability_changed");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public ItemDurabilityTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("durability"));
        MinMaxBounds.Ints ints2 = MinMaxBounds.Ints.fromJson(json.get("delta"));
        return new ItemDurabilityTrigger.TriggerInstance(entityPredicate, itemPredicate, ints, ints2);
    }

    public void trigger(ServerPlayer player, ItemStack item, int newDurability) {
        this.trigger(player, instance -> instance.matches(item, newDurability));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final MinMaxBounds.Ints durability;
        private final MinMaxBounds.Ints delta;

        public TriggerInstance(EntityPredicate.Composite player, ItemPredicate item, MinMaxBounds.Ints durability, MinMaxBounds.Ints delta) {
            super(ItemDurabilityTrigger.ID, player);
            this.item = item;
            this.durability = durability;
            this.delta = delta;
        }

        public static ItemDurabilityTrigger.TriggerInstance changedDurability(ItemPredicate item, MinMaxBounds.Ints durability) {
            return changedDurability(EntityPredicate.Composite.ANY, item, durability);
        }

        public static ItemDurabilityTrigger.TriggerInstance changedDurability(
            EntityPredicate.Composite player, ItemPredicate item, MinMaxBounds.Ints durability
        ) {
            return new ItemDurabilityTrigger.TriggerInstance(player, item, durability, MinMaxBounds.Ints.ANY);
        }

        public boolean matches(ItemStack item, int durability) {
            if (!this.item.matches(item)) {
                return false;
            } else {
                return !this.durability.matches(item.getMaxDamage() - durability) ? false : this.delta.matches(item.getDamageValue() - durability);
            }
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("item", this.item.serializeToJson());
            jsonObject.add("durability", this.durability.serializeToJson());
            jsonObject.add("delta", this.delta.serializeToJson());
            return jsonObject;
        }
    }
}

