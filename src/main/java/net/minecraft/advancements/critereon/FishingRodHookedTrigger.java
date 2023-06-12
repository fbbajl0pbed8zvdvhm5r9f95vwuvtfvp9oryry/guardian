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
    static final ResourceLocation ID = new ResourceLocation("fishing_rod_hooked");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public FishingRodHookedTrigger.TriggerInstance createInstance(
        JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("rod"));
        ContextAwarePredicate contextAwarePredicate = EntityPredicate.fromJson(json, "entity", deserializationContext);
        ItemPredicate itemPredicate2 = ItemPredicate.fromJson(json.get("item"));
        return new FishingRodHookedTrigger.TriggerInstance(predicate, itemPredicate, contextAwarePredicate, itemPredicate2);
    }

    public void trigger(ServerPlayer player, ItemStack rod, FishingHook entity, Collection<ItemStack> stacks) {
        LootContext lootContext = EntityPredicate.createContext(player, entity.getHookedIn() != null ? entity.getHookedIn() : entity);
        this.trigger(player, instance -> instance.matches(rod, lootContext, stacks));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate rod;
        private final ContextAwarePredicate entity;
        private final ItemPredicate item;

        public TriggerInstance(ContextAwarePredicate player, ItemPredicate rod, ContextAwarePredicate entity, ItemPredicate item) {
            super(FishingRodHookedTrigger.ID, player);
            this.rod = rod;
            this.entity = entity;
            this.item = item;
        }

        public static FishingRodHookedTrigger.TriggerInstance fishedItem(ItemPredicate rod, EntityPredicate bobber, ItemPredicate item) {
            return new FishingRodHookedTrigger.TriggerInstance(ContextAwarePredicate.ANY, rod, EntityPredicate.wrap(bobber), item);
        }

        public boolean matches(ItemStack rod, LootContext context, Collection<ItemStack> stacks) {
            if (!this.rod.matches(rod)) {
                return false;
            }

            if (!this.entity.matches(context)) {
                return false;
            }

            if (this.item != ItemPredicate.ANY) {
                boolean bl = false;
                Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
                if (entity instanceof ItemEntity itemEntity && this.item.matches(itemEntity.getItem())) {
                    bl = true;
                }

                for (ItemStack itemStack : stacks) {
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

