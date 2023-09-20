package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class FishingRodHookedTrigger extends SimpleCriterionTrigger<FishingRodHookedTrigger.TriggerInstance> {
    public FishingRodHookedTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Optional<ItemPredicate> optional = ItemPredicate.fromJson(json.get("rod"));
        Optional<ContextAwarePredicate> optional2 = EntityPredicate.fromJson(json, "entity", deserializationContext);
        Optional<ItemPredicate> optional3 = ItemPredicate.fromJson(json.get("item"));
        return new FishingRodHookedTrigger.TriggerInstance(player, optional, optional2, optional3);
    }

    public void trigger(ServerPlayer player, ItemStack rod, FishingHook entity, Collection<ItemStack> stacks) {
        LootContext lootContext = EntityPredicate.createContext(player, entity.getHookedIn() != null ? entity.getHookedIn() : entity);
        this.trigger(player, instance -> instance.matches(rod, lootContext, stacks));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ItemPredicate> rod;
        private final Optional<ContextAwarePredicate> entity;
        private final Optional<ItemPredicate> item;

        public TriggerInstance(
            Optional<ContextAwarePredicate> player, Optional<ItemPredicate> rod, Optional<ContextAwarePredicate> entity, Optional<ItemPredicate> item
        ) {
            super(player);
            this.rod = rod;
            this.entity = entity;
            this.item = item;
        }

        public static Criterion<FishingRodHookedTrigger.TriggerInstance> fishedItem(
            Optional<ItemPredicate> rod, Optional<EntityPredicate> entity, Optional<ItemPredicate> item
        ) {
            return CriteriaTriggers.FISHING_ROD_HOOKED
                .createCriterion(new FishingRodHookedTrigger.TriggerInstance(Optional.empty(), rod, EntityPredicate.wrap(entity), item));
        }

        public boolean matches(ItemStack rod, LootContext context, Collection<ItemStack> stacks) {
            if (this.rod.isPresent() && !this.rod.get().matches(rod)) {
                return false;
            }

            if (this.entity.isPresent() && !this.entity.get().matches(context)) {
                return false;
            }

            if (this.item.isPresent()) {
                boolean bl = false;
                Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
                if (entity instanceof ItemEntity itemEntity && this.item.get().matches(itemEntity.getItem())) {
                    bl = true;
                }

                for (ItemStack itemStack : stacks) {
                    if (this.item.get().matches(itemStack)) {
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
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.rod.ifPresent(itemPredicate -> jsonObject.add("rod", itemPredicate.serializeToJson()));
            this.entity.ifPresent(contextAwarePredicate -> jsonObject.add("entity", contextAwarePredicate.toJson()));
            this.item.ifPresent(itemPredicate -> jsonObject.add("item", itemPredicate.serializeToJson()));
            return jsonObject;
        }
    }
}

