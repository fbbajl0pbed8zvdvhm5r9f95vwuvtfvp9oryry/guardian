package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class PlayerInteractTrigger extends SimpleCriterionTrigger<PlayerInteractTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("player_interacted_with_entity");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    protected PlayerInteractTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "entity", conditionsParser);
        return new PlayerInteractTrigger.TriggerInstance(entityPredicate, itemPredicate, composite);
    }

    public void trigger(ServerPlayer player, ItemStack item, Entity entity) {
        LootContext lootContext = EntityPredicate.createContext(player, entity);
        this.trigger(player, instance -> instance.matches(item, lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final EntityPredicate.Composite entity;

        public TriggerInstance(EntityPredicate.Composite player, ItemPredicate item, EntityPredicate.Composite entity) {
            super(PlayerInteractTrigger.ID, player);
            this.item = item;
            this.entity = entity;
        }

        public static PlayerInteractTrigger.TriggerInstance itemUsedOnEntity(
            EntityPredicate.Composite player, ItemPredicate.Builder item, EntityPredicate.Composite entity
        ) {
            return new PlayerInteractTrigger.TriggerInstance(player, item.build(), entity);
        }

        public static PlayerInteractTrigger.TriggerInstance itemUsedOnEntity(ItemPredicate.Builder builder, EntityPredicate.Composite composite) {
            return itemUsedOnEntity(EntityPredicate.Composite.ANY, builder, composite);
        }

        public boolean matches(ItemStack item, LootContext lootContext) {
            return !this.item.matches(item) ? false : this.entity.matches(lootContext);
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

