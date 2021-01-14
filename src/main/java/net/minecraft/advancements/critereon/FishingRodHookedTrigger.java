package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Collection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class FishingRodHookedTrigger extends SimpleCriterionTrigger<FishingRodHookedTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("fishing_rod_hooked");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public FishingRodHookedTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("rod"));
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "entity", conditionsParser);
        ItemPredicate itemPredicate2 = ItemPredicate.fromJson(json.get("item"));
        return new FishingRodHookedTrigger.TriggerInstance(entityPredicate, itemPredicate, composite, itemPredicate2);
    }

    public void trigger(ServerPlayer player, ItemStack rod, FishingHook entity, Collection<ItemStack> items) {
        LootContext lootContext = EntityPredicate.createContext(player, entity.getHookedIn() != null ? entity.getHookedIn() : entity);
        this.trigger(player, triggerInstance -> triggerInstance.matches(rod, lootContext, items));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate rod;
        private final EntityPredicate.Composite entity;
        private final ItemPredicate item;

        public TriggerInstance(
            EntityPredicate.Composite composite, ItemPredicate itemPredicate, EntityPredicate.Composite composite2, ItemPredicate itemPredicate2
        ) {
            super(FishingRodHookedTrigger.ID, composite);
            this.rod = itemPredicate;
            this.entity = composite2;
            this.item = itemPredicate2;
        }

        public static FishingRodHookedTrigger.TriggerInstance fishedItem(ItemPredicate rod, EntityPredicate bobber, ItemPredicate item) {
            return new FishingRodHookedTrigger.TriggerInstance(EntityPredicate.Composite.ANY, rod, EntityPredicate.Composite.wrap(bobber), item);
        }

        public boolean matches(ItemStack rod, LootContext context, Collection<ItemStack> items) {
            if (!this.rod.matches(rod)) {
                return false;
            }

            if (!this.entity.matches(context)) {
                return false;
            }

            if (this.item != ItemPredicate.ANY) {
                boolean bl = false;
                Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
                if (entity instanceof ItemEntity) {
                    ItemEntity itemEntity = (ItemEntity)entity;
                    if (this.item.matches(itemEntity.getItem())) {
                        bl = true;
                    }
                }

                for (ItemStack itemStack : items) {
                    if (this.item.matches(itemStack)) {
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    return false;
                }
            }

            return true;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("rod", this.rod.serializeToJson());
            jsonObject.add("entity", this.entity.toJson(conditions));
            jsonObject.add("item", this.item.serializeToJson());
            return jsonObject;
        }
    }
}

