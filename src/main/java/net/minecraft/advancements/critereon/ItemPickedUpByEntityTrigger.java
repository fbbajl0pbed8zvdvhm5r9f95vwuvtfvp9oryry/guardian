package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class ItemPickedUpByEntityTrigger extends SimpleCriterionTrigger<ItemPickedUpByEntityTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("thrown_item_picked_up_by_entity");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    protected ItemPickedUpByEntityTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "entity", conditionsParser);
        return new ItemPickedUpByEntityTrigger.TriggerInstance(entityPredicate, itemPredicate, composite);
    }

    public void trigger(ServerPlayer player, ItemStack stack, Entity entity) {
        LootContext lootContext = EntityPredicate.createContext(player, entity);
        this.trigger(player, triggerInstance -> triggerInstance.matches(player, stack, lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final EntityPredicate.Composite entity;

        public TriggerInstance(EntityPredicate.Composite composite, ItemPredicate itemPredicate, EntityPredicate.Composite composite2) {
            super(ItemPickedUpByEntityTrigger.ID, composite);
            this.item = itemPredicate;
            this.entity = composite2;
        }

        public static ItemPickedUpByEntityTrigger.TriggerInstance itemPickedUpByEntity(
            EntityPredicate.Composite player, ItemPredicate.Builder stack, EntityPredicate.Composite entity
        ) {
            return new ItemPickedUpByEntityTrigger.TriggerInstance(player, stack.build(), entity);
        }

        public boolean matches(ServerPlayer player, ItemStack stack, LootContext context) {
            return !this.item.matches(stack) ? false : this.entity.matches(context);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("item", this.item.serializeToJson());
            jsonObject.add("entity", this.entity.toJson(conditions));
            return jsonObject;
        }
    }
}

