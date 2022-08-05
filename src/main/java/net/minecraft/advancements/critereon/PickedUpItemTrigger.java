package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class PickedUpItemTrigger extends SimpleCriterionTrigger<PickedUpItemTrigger.TriggerInstance> {
    private final ResourceLocation id;

    public PickedUpItemTrigger(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    protected PickedUpItemTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "entity", context);
        return new PickedUpItemTrigger.TriggerInstance(this.id, player, itemPredicate, composite);
    }

    public void trigger(ServerPlayer player, ItemStack stack, @Nullable Entity entity) {
        LootContext lootContext = EntityPredicate.createContext(player, entity);
        this.trigger(player, instance -> instance.matches(player, stack, lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final EntityPredicate.Composite entity;

        public TriggerInstance(ResourceLocation criterion, EntityPredicate.Composite player, ItemPredicate item, EntityPredicate.Composite entity) {
            super(criterion, player);
            this.item = item;
            this.entity = entity;
        }

        public static PickedUpItemTrigger.TriggerInstance thrownItemPickedUpByEntity(
            EntityPredicate.Composite player, ItemPredicate item, EntityPredicate.Composite entity
        ) {
            return new PickedUpItemTrigger.TriggerInstance(CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_ENTITY.getId(), player, item, entity);
        }

        public static PickedUpItemTrigger.TriggerInstance thrownItemPickedUpByPlayer(
            EntityPredicate.Composite player, ItemPredicate item, EntityPredicate.Composite entity
        ) {
            return new PickedUpItemTrigger.TriggerInstance(CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_PLAYER.getId(), player, item, entity);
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

