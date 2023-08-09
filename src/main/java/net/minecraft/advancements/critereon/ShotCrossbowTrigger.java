package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ShotCrossbowTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("shot_crossbow");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        Optional<ItemPredicate> optional2 = ItemPredicate.fromJson(jsonObject.get("item"));
        return new TriggerInstance(optional, optional2);
    }

    public void trigger(ServerPlayer serverPlayer, ItemStack itemStack) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(itemStack);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ItemPredicate> item;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, Optional<ItemPredicate> optional2) {
            super(ShotCrossbowTrigger.ID, optional);
            this.item = optional2;
        }

        public static TriggerInstance shotCrossbow(Optional<ItemPredicate> optional) {
            return new TriggerInstance(Optional.empty(), optional);
        }

        public static TriggerInstance shotCrossbow(ItemLike itemLike) {
            return new TriggerInstance(Optional.empty(), ItemPredicate.Builder.item().of(itemLike).build());
        }

        public boolean matches(ItemStack itemStack) {
            return this.item.isEmpty() || ((ItemPredicate)this.item.get()).matches(itemStack);
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.item.ifPresent((itemPredicate) -> {
                jsonObject.add("item", itemPredicate.serializeToJson());
            });
            return jsonObject;
        }
    }
}

